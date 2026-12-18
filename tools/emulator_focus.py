"""Preflight for the disposable GitHub Actions API 35 emulator, before instrumentation."""
import os
import subprocess
import time
from pathlib import Path


def shell(*args):
    return subprocess.check_output(['adb', 'shell', *args], text=True, timeout=20).strip()


def await_launcher(bridge, archive, pause=time.sleep):
    if bridge('getprop', 'ro.build.version.sdk') != '35':
        return
    if '1' not in (bridge('getprop', 'ro.kernel.qemu'), bridge('getprop', 'ro.boot.qemu')):
        raise RuntimeError('Disposable emulator required')
    home = ('am', 'start', '-a', 'android.intent.action.MAIN', '-c', 'android.intent.category.HOME')
    recovered = False
    stable = 0
    for step in range(30):
        dump = bridge('dumpsys', 'window')
        focus = next((line.strip() for line in dump.splitlines() if 'mCurrentFocus=' in line), '')
        if 'Application Not Responding: com.android.launcher3}' in focus and not recovered:
            archive(focus)
            print('Quickstep ANR owns input before tests. Restarting only the disposable launcher.')
            bridge('am', 'force-stop', 'com.android.launcher3')
            bridge(*home)
            recovered = True
            stable = 0
        elif ' com.android.launcher3/' in focus:
            stable += 1
            if stable == 3:
                print('Launcher focus stable before instrumentation', focus)
                return
        else:
            stable = 0
            if step == 0 and ('mCurrentFocus=null' in focus or not focus):
                bridge(*home)
        pause(1)
    archive(focus)
    raise RuntimeError('Emulator lacks stable launcher focus before tests: ' + focus)


if __name__ == '__main__':
    if os.environ.get('GITHUB_ACTIONS') == 'true':
        def save(focus):
            path = Path('ui-proof/launcher-before-tests.txt')
            with path.open('a') as out:
                print(focus, file=out)
                for line in shell('logcat', '-d', '-s', 'ActivityManager:E').splitlines():
                    if 'ANR in com.android.launcher3' in line:
                        print(line, file=out)
        await_launcher(shell, save)
