import csv
import io
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
from zipfile import ZipFile

work=Path(sys.argv[1])
run=sys.argv[2]
receipt=json.loads((work / f'{run}-pair-witness.json').read_text())
engine=Path(os.environ['TRACE_PROCESSOR'])
with ZipFile(work / f'{run}-scheduler-pair.zip') as archive:
    report={}
    for label,arm in receipt['arms'].items():
        timing=','.join(f"({row['trial']},{row['foregroundNs']})" for row in arm['frames'])
        pid=arm['pids'][-1]
        sql=f'''
        WITH transitions(trial,foreground) AS (VALUES {timing}),
        app AS (SELECT upid FROM process WHERE pid={pid}),
        deadlines AS (SELECT upid,surface_frame_token,min(ts) AS expected
          FROM expected_frame_timeline_slice WHERE upid IN app GROUP BY upid,surface_frame_token),
        timeline AS MATERIALIZED (
          SELECT r.trial,r.foreground,a.upid,a.surface_frame_token token,a.ts,a.dur,e.expected,
                 max(a.dur,a.ts+a.dur-coalesce(e.expected,a.ts)) duration
          FROM actual_frame_timeline_slice a JOIN deadlines e USING(upid,surface_frame_token)
          JOIN transitions r ON e.expected BETWEEN r.foreground-50000000 AND r.foreground+1200000000
          WHERE a.dur>0 AND a.upid IN app AND a.layer_name GLOB '*MainActivity*'),
        worst AS MATERIALIZED (
          SELECT * FROM (SELECT *,row_number() OVER (PARTITION BY trial ORDER BY duration DESC) ord FROM timeline)
          WHERE ord<=2),
        timed AS MATERIALIZED (
          SELECT f.*,s.ts slice_start,s.dur slice_duration,t.utid,t.tid,t.name thread,
                 CASE WHEN t.tid={pid} THEN 'Main' ELSE 'Render' END phase
          FROM worst f JOIN slice s ON s.dur>0 AND s.ts >= f.expected-20000000 AND s.ts <= f.ts+f.dur
          JOIN thread_track l ON l.id=s.track_id JOIN thread t ON t.utid=l.utid AND t.upid=f.upid
          WHERE (t.tid={pid} AND s.name='Choreographer#doFrame '||f.token)
             OR (t.tid!={pid} AND s.name='DrawFrames '||f.token)),
        activity AS MATERIALIZED (
          SELECT t.trial,t.token,t.phase,t.utid,t.slice_start,t.slice_duration,
                 sum(min(t.slice_start+t.slice_duration,s.ts+s.dur)-max(t.slice_start,s.ts)) observed,
                 sum(CASE WHEN s.state='Running' THEN min(t.slice_start+t.slice_duration,s.ts+s.dur)-max(t.slice_start,s.ts) ELSE 0 END) running,
                 sum(CASE WHEN s.state IN ('R','R+') THEN min(t.slice_start+t.slice_duration,s.ts+s.dur)-max(t.slice_start,s.ts) ELSE 0 END) runnable
          FROM timed t JOIN thread_state s USING(utid) WHERE s.dur>0
            AND s.ts<t.slice_start+t.slice_duration AND s.ts+s.dur>t.slice_start
          GROUP BY t.trial,t.token,t.phase,t.utid,t.slice_start)
        SELECT w.trial,w.token,round(w.duration/1e6,3) frameMs,
               round((w.expected-w.foreground)/1e6,3) expectedAfterForegroundMs,
               round((w.ts-w.expected)/1e6,3) startsAfterDeadlineClockMs,
               t.phase,t.tid,t.thread,round(t.slice_duration/1e6,3) phaseWallMs,
               round(a.observed/1e6,3) phaseObservedMs,round(a.running/1e6,3) runningMs,
               round(a.runnable/1e6,3) runnableMs,round((a.observed-a.running-a.runnable)/1e6,3) blockedMs,
               (SELECT count(*) FROM sched) schedulingRows
        FROM worst w LEFT JOIN timed t USING(trial,token)
        LEFT JOIN activity a ON a.trial=t.trial AND a.token=t.token AND a.phase=t.phase AND a.utid=t.utid AND a.slice_start=t.slice_start
        ORDER BY w.trial,w.duration DESC,t.phase;
        '''
        with tempfile.TemporaryDirectory(prefix='return-scheduling-', dir=work) as temporary:
            tmp=Path(temporary)
            trace=tmp/'native.pftrace'
            entry=f'.scratch/device-evidence/api-37.0/spaces-scale-diagnostic/{label}/native-scale.pftrace'
            with archive.open(entry) as source,trace.open('wb') as dest:
                shutil.copyfileobj(source,dest,1024*1024)
            (tmp/'query.sql').write_text(sql)
            raw=subprocess.check_output([str(engine),'--quiet','--no-agent','--no-ftrace-raw','query',
                                         '-f',str(tmp/'query.sql'),str(trace)],text=True,timeout=140)
            report[label]=list(csv.DictReader(io.StringIO(raw)))
            assert all(int(x['schedulingRows'])>0 for x in report[label])
            print(label,len(report[label]), file=sys.stderr,flush=True)
    print(json.dumps(report,indent=2))
