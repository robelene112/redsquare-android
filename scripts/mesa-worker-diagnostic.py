"""Compare default and two Mesa workers on one disposable GitHub runner."""
import json
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory

evidence = Path('.scratch/device-evidence')
evidence.mkdir(parents=True, exist_ok=True)
with (evidence / 'mesa-worker-host.txt').open('w') as stream:
    subprocess.run(['lscpu'],stdout=stream,check=True)
order = [('default-first', None), ('two-first', '2'), ('two-second', '2'), ('default-second', None)]
(evidence / 'mesa-worker-order.json').write_text(json.dumps(order, indent=2) + '\n')
records = {}
for slot, workers in order:
    with TemporaryDirectory(prefix='mesa-diagnostic-') as home:
        environment = os.environ | {'MESA_DIAGNOSTIC_SLOT': slot, 'MESA_DIAGNOSTIC_HOME': home,
                                    'MESA_SHADER_CACHE_DIR': str(Path(home) / 'mesa-cache')}
        environment.pop('LP_NUM_THREADS', None)
        if workers is not None:
            environment['LP_NUM_THREADS'] = workers
        subprocess.run(['scripts/ci-android-device', '37.0'],env=environment,check=True,timeout=420)
        root = evidence / f'api-37.0-{slot}' / 'diagnostic'
        records[slot] = json.loads((root / 'diagnostic.json').read_text())
expected = next(iter(records.values()))
for record in records.values():
    for field in ('source', 'apkSha256', 'testApkSha256', 'device', 'runtime'):
        if field == 'runtime':
            assert {key: value for key, value in record['runtime'].items() if key != 'guestMemoryKiB'} == {
                key: value for key, value in expected['runtime'].items() if key != 'guestMemoryKiB'}
        else:
            assert record[field] == expected[field], field
    for field in ('databaseSha256', 'manifestSha256', 'authenticatedLocalRows'):
        assert record['seed'][field] == expected['seed'][field]
    assert not record['qualifiesForTimedRuns']
fields = ('coldMaximumFrameMsByLaunch', 'warmCompleted', 'warmObserved', 'warmMissed', 'warmMissUpperBound')
summary = {slot: {field: record['diagnostic'][field] for field in fields} for slot, record in records.items()}
(evidence / 'mesa-worker-results.json').write_text(json.dumps(summary, indent=2) + '\n')
print(json.dumps(summary, indent=2))
