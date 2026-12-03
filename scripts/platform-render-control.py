"""Capture stock Settings launches on the owned Spaces emulator as a control."""
import argparse
import json
import re
import subprocess
import time
from pathlib import Path

from spaces_scale_timing import FRAME_TIMELINE_TRACE, capture_trace, frame_statistics

PACKAGE = 'com.android.settings'
ACTION = 'android.settings.SETTINGS'


def adb(*parts, timeout=25):
    return subprocess.run(['adb', *parts], check=True, capture_output=True, timeout=timeout).stdout


def shell(*parts):
    return adb('shell', *parts).decode().replace('\r', '')


def observed_pid():
    result = subprocess.run(['adb', 'shell', 'pidof', PACKAGE], capture_output=True, text=True, timeout=10)
    if result.returncode == 1 and not result.stdout.strip():
        return None
    result.check_returncode()
    return int(result.stdout.strip())


def resumed_lines():
    return [line.strip() for line in shell('dumpsys', 'activity', 'activities').splitlines()
            if 'topResumedActivity=' in line or 'mResumedActivity:' in line]


def capture_launch(directory, component, index, expected_pid=None):
    start = shell('am', 'start', '-W', '-a', ACTION, '-n', component)
    (directory / f'{index}-launch.txt').write_text(start)
    state = re.search(r'^LaunchState:\s*(\w+)\s*$', start, re.M)
    if not re.search(r'^Status:\s*ok\s*$', start, re.M) or not state or state[1] not in {'COLD', 'WARM', 'HOT'}:
        raise RuntimeError('Settings did not report the requested launch state')
    time.sleep(2)
    pid = observed_pid()
    foreground = resumed_lines()
    (directory / f'{index}-resumed.txt').write_text('\n'.join(foreground) + '\n')
    if not pid or (expected_pid is not None and pid != expected_pid) or not any(
            f' {PACKAGE}/' in line for line in foreground):
        raise RuntimeError('Settings was not resumed in the expected process')
    raw = shell('dumpsys', 'gfxinfo', PACKAGE, 'framestats')
    if not re.search(r'^\s*Pipeline=Skia \(Vulkan\)\s*$', raw, re.M):
        raise RuntimeError('Stock Settings did not use the contracted Skia Vulkan pipeline')
    (directory / f'{index}-framestats.txt').write_text(raw)
    if f'[{PACKAGE}]' not in raw or not re.search(rf'\bpid\s+{pid}\b', raw):
        raise RuntimeError('The renderer report does not identify the Settings process')
    frames, unavailable, unobserved = frame_statistics(raw)
    return {'pid': pid, 'launchState': state[1], 'pidBeforeLaunch': expected_pid, 'resumed': foreground, 'frames': frames,
            'unavailableFrameworkRows': len(unavailable), 'unobservedFrameworkRows': unobserved,
            'maximumObservedMs': max(frame['durationMs'] for frame in frames)}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('output', type=Path)
    output = parser.parse_args().output
    serial = adb('get-serialno').decode().strip()
    if not serial.startswith('emulator-') or shell('getprop', 'ro.build.version.sdk').strip() != '37':
        raise RuntimeError('An isolated Android 17 emulator is required')
    output.mkdir(parents=True)
    # Package Manager's filter is a substring and also lists Settings Intelligence.
    system_packages = shell('pm', 'list', 'packages', '-f', '-s', PACKAGE).splitlines()
    (output / 'matching-system-packages.txt').write_text('\n'.join(system_packages) + '\n')
    if not any(line.startswith('package:/') and line.endswith(f'={PACKAGE}') for line in system_packages):
        raise RuntimeError('Settings must come from the system image')
    if shell('pm', 'list', 'packages', 'nl.davidengelen.redsquare').strip():
        raise RuntimeError('The control must run without a Red Square installation')
    for setting in ('window_animation_scale', 'transition_animation_scale', 'animator_duration_scale'):
        shell('settings', 'put', 'global', setting, '1')
    shell('wm', 'size', '824x1836')
    shell('wm', 'density', '320')
    shell('settings', 'put', 'system', 'font_scale', '1.0')
    shell('cmd', 'uimode', 'night', 'no')
    component = shell('cmd', 'package', 'resolve-activity', '--brief', '-a', ACTION, '-p', PACKAGE).splitlines()[-1]
    if not re.fullmatch(r'com\.android\.settings/[\w.$]+', component):
        raise RuntimeError('Unexpected Settings launcher')
    configuration = {name: shell('getprop', name).strip() for name in (
        'ro.build.fingerprint', 'ro.product.cpu.abi', 'ro.hardware.egl',
    )}
    configuration.update(serial=serial, component=component, size=shell('wm', 'size'),
                         density=shell('wm', 'density'), pageSize=shell('getconf', 'PAGE_SIZE'))
    (output / 'device.json').write_text(json.dumps(configuration, indent=2) + '\n')
    trace = FRAME_TIMELINE_TRACE.replace('nl.davidengelen.redsquare.performance', PACKAGE) + (
        'duration_ms: 150000\nwrite_into_file: true\nfile_write_period_ms: 5000\n'
    )
    for mode, count in [('cold', 5), ('home-return', 10)]:
        directory = output / mode
        directory.mkdir()
        samples = []
        with capture_trace(adb, directory, trace):
            for index in range(count):
                expected = None
                if mode == 'cold':
                    # Android may independently warm its system Settings process.
                    # Retain the reported launch state for every fixed attempt.
                    shell('am', 'force-stop', PACKAGE)
                    if observed_pid() is not None:
                        raise RuntimeError('Settings survived force-stop')
                else:
                    expected = observed_pid()
                    shell('input', 'keyevent', 'KEYCODE_HOME')
                    time.sleep(1)
                    background = resumed_lines()
                    (directory / f'{index}-home.txt').write_text('\n'.join(background) + '\n')
                    if not expected or not background or any(f' {PACKAGE}/' in line for line in background):
                        raise RuntimeError('HOME did not hide Settings before the return')
                    shell('dumpsys', 'gfxinfo', PACKAGE, 'reset')
                samples.append(capture_launch(directory, component, index, expected))
                (directory / 'samples.json').write_text(json.dumps(samples, indent=2) + '\n')
        print(mode, [round(sample['maximumObservedMs'], 3) for sample in samples])


if __name__ == '__main__':
    main()
