"""Capture real EnergyTracker emulator screenshots; restore display settings.

Run on the Windows host, where the normal ADB server can see the emulator.
No additional Python packages are needed.
"""
from pathlib import Path
import json
import os
import re
import subprocess
import time
import traceback
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'evidence'
SHOTS = OUT / 'screenshots'
SHOTS.mkdir(parents=True, exist_ok=True)
ADB = Path(os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT') or str(Path.home() / 'AppData/Local/Android/Sdk')) / 'platform-tools/adb.exe'
if not ADB.exists():
    ADB = Path(r'C:\Users\User\AppData\Local\Android\Sdk\platform-tools\adb.exe')
PKG = 'com.example.energytracker'
SERIAL = None
COMPLETED = []

def adb(*args, binary=False, timeout=40):
    cmd = [str(ADB)] + (['-s', SERIAL] if SERIAL else []) + list(args)
    p = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=timeout)
    if p.returncode:
        detail = p.stderr.decode('utf-8', 'replace').strip() or p.stdout.decode('utf-8', 'replace').strip()
        raise RuntimeError('ADB exit ' + str(p.returncode) + ': ' + ' '.join(args) + '\n' + (detail or '(no output)'))
    return p.stdout if binary else p.stdout.decode('utf-8', 'replace').strip()

def shell(*args):
    return adb('shell', *args)

def hierarchy():
    shell('uiautomator', 'dump', '--compressed', '/sdcard/gamebacklog_evidence.xml')
    data = adb('exec-out', 'cat', '/sdcard/gamebacklog_evidence.xml', binary=True)
    (OUT / 'latest-ui.xml').write_bytes(data)
    return ET.fromstring(data)

def nodes_with(text=None, description=None):
    return [n for n in hierarchy().iter('node')
            if (text is None or n.get('text') == text)
            and (description is None or n.get('content-desc') == description)]

def tap(text=None, description=None, occurrence=0):
    found = nodes_with(text, description)
    if len(found) <= occurrence:
        raise RuntimeError('Element not found: ' + str(text or description))
    coords = list(map(int, re.findall(r'\d+', found[occurrence].get('bounds', ''))))
    if len(coords) != 4:
        raise RuntimeError('Invalid element bounds')
    x1, y1, x2, y2 = coords
    shell('input', 'tap', str((x1+x2)//2), str((y1+y2)//2))
    time.sleep(0.5)

def wait_text(text, timeout=25):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        if nodes_with(text=text):
            return
        time.sleep(0.5)
    raise RuntimeError('Expected text not found: ' + text)

def capture(name):
    time.sleep(0.7)
    data = adb('exec-out', 'screencap', '-p', binary=True)
    signature = b'\x89PNG\r\n\x1a\n'
    start = data.find(signature)
    if start < 0:
        (OUT / 'screencap-response.bin').write_bytes(data)
        raise RuntimeError('ADB did not return a PNG: ' + str(len(data)) + ' bytes; prefix=' + repr(data[:180]))
    if start:
        # exec-out combines remote stderr and stdout. Automotive's multi-display
        # warning can precede the binary image; retain it separately, without
        # changing any pixels in the screenshot.
        with (OUT / 'screencap-notices.txt').open('ab') as notices:
            notices.write(data[:start] + b'\n')
        data = data[start:]
    (SHOTS / name).write_bytes(data)
    COMPLETED.append(name)
    print('SAVED ' + name, flush=True)

def launch(reset=False):
    if reset:
        shell('am', 'force-stop', PKG)
    shell('am', 'start', '--user', 'current', '-W', '-n', PKG + '/.MainActivity')
    wait_text('Мои энергетики')

def swipe_up():
    dims = re.findall(r'(\d+)x(\d+)', shell('wm', 'size'))[-1]
    w, h = map(int, dims)
    shell('input', 'swipe', str(w//2), str(int(h*.78)), str(w//2), str(int(h*.35)), '450')
    time.sleep(0.6)

def override_value(text, pattern):
    m = re.search(pattern, text)
    return m.group(1) if m else None

def main():
    global SERIAL
    rows = adb('devices').splitlines()[1:]
    devices = [line.split()[0] for line in rows if len(line.split()) >= 2 and line.split()[1] == 'device']
    emulators = [s for s in devices if s.startswith('emulator-')]
    if len(emulators) != 1:
        raise RuntimeError('Start exactly one emulator. Detected: ' + ', '.join(devices))
    SERIAL = emulators[0]
    print('DEVICE ' + SERIAL, flush=True)
    # Automotive uses a headless system user; the visible app belongs to the current user.
    if not shell('pm', 'path', '--user', 'current', PKG).startswith('package:'):
        raise RuntimeError('EnergyTracker is not installed. Run the app in Android Studio first.')
    size_before = shell('wm', 'size')
    density_before = shell('wm', 'density')
    rotation_before = shell('settings', 'get', 'system', 'user_rotation')
    auto_before = shell('settings', 'get', 'system', 'accelerometer_rotation')
    night_before = shell('cmd', 'uimode', 'night')
    original = dict(size=size_before, density=density_before,
                    rotation=rotation_before, autoRotation=auto_before, night=night_before)
    (OUT / 'emulator-settings-before.json').write_text(json.dumps(original, indent=2), encoding='utf-8')
    try:
        shell('wm', 'size', '1080x2400')
        shell('wm', 'density', '420')
        shell('settings', 'put', 'system', 'accelerometer_rotation', '0')
        shell('settings', 'put', 'system', 'user_rotation', '0')
        shell('cmd', 'uimode', 'night', 'no')
        launch(reset=True)
        wait_text('Red Bull Original')
        capture('01_drink_list.png')
        capture('05_light_theme.png')
        capture('11_home.png')
        capture('13_compact.png')

        for _ in range(6):
            if nodes_with(text='Burn Original'):
                swipe_up()
                break
            swipe_up()
        wait_text('Burn Original')
        capture('02_list_scrolled.png')

        launch(reset=True)
        for _ in range(5):
            tap(text='+ Запись')
        wait_text('Записи: 5')
        capture('09_counter_before.png')
        shell('settings', 'put', 'system', 'user_rotation', '1')
        time.sleep(1)
        wait_text('Записи: 5')
        capture('10_counter_after.png')
        shell('settings', 'put', 'system', 'user_rotation', '0')
        time.sleep(1)
        wait_text('Записи: 5')
        tap(description='Отметка пробы: Red Bull Original')
        wait_text('Пробовал: 2 из 3')
        capture('17_completed.png')
        tap(text='Подробнее', occurrence=0)
        wait_text('Red Bull Original')
        for _ in range(4):
            if nodes_with(text='Назад'):
                break
            swipe_up()
        capture('12_drink_details.png')
        tap(text='Назад')

        shell('cmd', 'uimode', 'night', 'yes')
        time.sleep(1)
        wait_text('Записи: 5')
        capture('06_dark_theme.png')
        shell('cmd', 'uimode', 'night', 'no')
        shell('wm', 'size', '1800x1200')
        shell('wm', 'density', '240')
        time.sleep(1)
        wait_text('Записи: 5')
        capture('14_expanded.png')
        shell('input', 'keyevent', 'KEYCODE_HOME')
        time.sleep(0.5)
        launch()
        logs = shell('logcat', '-d', '-v', 'time', '-s', 'EnergyLifecycle:D', '*:S')
        (OUT / 'lifecycle-log.txt').write_text(logs + '\n', encoding='utf-8')
        print('CAPTURE SUCCESS: ' + str(len(COMPLETED)) + ' real screenshots', flush=True)
    finally:
        actions = [
            ('wm', 'size', override_value(size_before, r'Override size:\s*(\d+x\d+)') or 'reset'),
            ('wm', 'density', override_value(density_before, r'Override density:\s*(\d+)') or 'reset'),
        ]
        for key, value in [('user_rotation', rotation_before), ('accelerometer_rotation', auto_before)]:
            actions.append(('settings', 'delete', 'system', key) if value == 'null'
                           else ('settings', 'put', 'system', key, value))
        mode = re.search(r'(?:Night mode:|mode:)\s*(auto|yes|no|custom)', night_before, re.I)
        if mode:
            actions.append(('cmd', 'uimode', 'night', mode.group(1).lower()))
        for args in actions:
            try:
                shell(*args)
            except Exception as e:
                print('RESTORE WARNING: ' + str(e), flush=True)
        (OUT / 'capture-manifest.json').write_text(json.dumps({'screenshots': COMPLETED}, indent=2), encoding='utf-8')

if __name__ == '__main__':
    try:
        main()
    except Exception as e:
        print('CAPTURE FAILED: ' + str(e), flush=True)
        (OUT / 'capture-error.txt').write_text(traceback.format_exc(), encoding='utf-8')
        print('Details: evidence/capture-error.txt', flush=True)
        raise SystemExit(1)
