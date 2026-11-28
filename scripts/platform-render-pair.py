"""Compare two stock emulator configurations on one hosted machine."""
import json
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory

device = Path('.scratch/device-evidence')
device.mkdir(parents=True, exist_ok=True)
order = [('reference', 'swiftshader_indirect'), ('current', 'swiftshader'),
         ('current-repeat', 'swiftshader'), ('reference-repeat', 'swiftshader_indirect')]
(device / 'platform-control-order.json').write_text(json.dumps(order) + '\n')
failed = []
for name, backend in order:
    with TemporaryDirectory(prefix=f'platform-{name}-') as home:
        values = {'PLATFORM_RENDER_HOME': home, 'PLATFORM_RENDER_SLOT': name, 'PLATFORM_RENDER_GPU': backend}
        try:
            outcome = subprocess.run(['scripts/ci-android-device', '37.0'], env=os.environ | values, timeout=420).returncode
        except subprocess.TimeoutExpired:
            outcome = 124
        (device / f'platform-{name}-exit.txt').write_text(f'{outcome}\n')
        if outcome:
            failed.append(name)
if failed:
    raise SystemExit(f'Platform diagnostic attempts failed: {failed}')
