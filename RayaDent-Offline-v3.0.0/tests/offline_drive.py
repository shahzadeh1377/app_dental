#!/usr/bin/env python3
"""offline_drive.py — درایو E2E کامل اپ RayaDent Offline روی VM (رابط واقعی + اسکرین‌شات)"""
import sys, time, re, socket, subprocess, os

sys.path.insert(0, "/home/z/my-project/scripts")
import vmrun as V

APK = "/home/z/my-project/download/RayaDent-Offline-v3.0.0.apk"
SHOTS = "/tmp/my-project/download/rayadent-vm-evidence/fix13-offline"
t0 = time.time()
os.makedirs(SHOTS, exist_ok=True)


def log(*args):
    print(f"[{time.time()-t0:5.0f}s] " + " ".join(str(a) for a in args), flush=True)


def adb(cmd, timeout=90):
    return V.adb(cmd, timeout=timeout)


def serial(cmd, wait=12):
    return V.serial(cmd, wait=wait)


def shot(name):
    p = V.screendump(name)
    try:
        import shutil
        if p and p.startswith("/tmp/shots/"):
            shutil.copy(p, f"{SHOTS}/{name}.png")
    except Exception as e:
        log("shot copy fail", e)
    log(f"shot: {name}")


def dump():
    serial("rm -f /data/local/tmp/ui.xml", 8)
    serial("uiautomator dump /data/local/tmp/ui.xml", 26)
    time.sleep(2)
    out = serial("cat /data/local/tmp/ui.xml", 20)
    return out


def centers_of(xml, cls):
    out = []
    for m in re.finditer(rf'<node[^>]*class="{cls}"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
        x1, y1, x2, y2 = map(int, m.groups())
        out.append(((x1 + x2) // 2, (y1 + y2) // 2))
    return out


def tap(x, y, wait=2.5):
    serial(f"input tap {x} {y}", wait + 2)


def tap_text(xml, needle, wait=3):
    for m in re.finditer(r'<node[^>]*text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
        if needle in m.group(1):
            x1, y1, x2, y2 = map(int, m.groups()[1:])
            tap((x1 + x2) // 2, (y1 + y2) // 2, wait)
            return True
    return False


def type_text(s):
    serial(f"input text '{s}'", 10)


def wait_for_boot():
    for i in range(60):
        o = adb("shell getprop sys.boot_completed 2>/dev/null")
        if o.strip() == "1":
            log("adb: boot completed")
            return True
        time.sleep(10)
    return False


def main():
    log("waiting for adb…")
    if not wait_for_boot():
        log("BOOT TIMEOUT"); sys.exit(1)
    adb("connect 127.0.0.1:15556")
    time.sleep(3)
    log("pkg before: " + adb("shell pm list packages | grep rayadent").strip())

    r = adb(f"install -r {APK}", 180)
    log("install: " + r.strip()[-120:])
    if "Success" not in r:
        log("INSTALL FAILED"); sys.exit(2)
    shot("01-install-success")

    V.clear_logcat()

    adb("shell am start -n com.rayadent.app/.MainActivity")
    time.sleep(8)
    xml = dump()
    shot("02-first-launch")
    log("focus:", V.current_focus().strip())

    if "دندانپزشک" in xml:
        log("setup screen OK")
        if not tap_text(xml, "دندانپزشک", 2):
            log("WARN: role card tap missed")
        time.sleep(1.5)
        xml = dump()
        ets = centers_of(xml, "android.widget.EditText")
        log("edittext count:", len(ets))
        if ets:
            tap(*ets[0]); time.sleep(1); type_text("DrAliRezaei"); time.sleep(1)
            adb("shell input keyevent 111"); time.sleep(1)
        xml2 = dump()
        ets2 = centers_of(xml2, "android.widget.EditText")
        if len(ets2) >= 2:
            tap(*ets2[1]); time.sleep(1); type_text("ClinicNoServer"); time.sleep(1)
            adb("shell input keyevent 111"); time.sleep(1)
        xml3 = dump()
        ets3 = centers_of(xml3, "android.widget.EditText")
        if len(ets3) >= 3:
            tap(*ets3[2]); time.sleep(1); type_text("09130000001"); time.sleep(1)
            adb("shell input keyevent 111"); time.sleep(1)
        shot("03-setup-filled")
        xml4 = dump()
        if not tap_text(xml4, "شروع می", 6):
            log("WARN: start button tap missed")
        time.sleep(3)
        shot("04-dashboard")
        xml = dump()
        log("dashboard present:", "آخرین سفارش" in xml)

    xml = dump()
    if not tap_text(xml, "سفارش جدید", 5):
        log("WARN: new order tap missed")
    time.sleep(3)
    shot("05-order-editor")
    xml = dump()
    ets = centers_of(xml, "android.widget.EditText")
    log("editor fields:", len(ets))
    if ets:
        tap(*ets[0]); time.sleep(1); type_text("PatientTest"); time.sleep(1)
        adb("shell input keyevent 111"); time.sleep(1)
    serial("input swipe 360 900 360 300 400", 6)
    time.sleep(1.5)
    xml = dump()
    if not tap_text(xml, "ثبت سفارش", 6):
        serial("input swipe 360 900 360 250 400", 6); time.sleep(1.5)
        xml = dump()
        tap_text(xml, "ثبت سفارش", 6)
    time.sleep(3)
    shot("06-after-save")
    log("after save focus:", V.current_focus().strip())

    adb("shell am start -n com.rayadent.app/.OrdersActivity")
    time.sleep(4)
    shot("07-orders-list")
    xml = dump()
    if tap_text(xml, "PatientTest", 5):
        time.sleep(3)
        shot("08-order-detail")
        xml = dump()
        if not tap_text(xml, "در حال ساخت", 4):
            log("WARN: status chip missed")
        time.sleep(2)
        shot("09-status-changed")
        xml = dump()
        if not tap_text(xml, "برگ سفارش", 5):
            log("WARN: pdf button missed")
        time.sleep(6)
        shot("10-pdf-share")
        adb("shell input keyevent 4"); time.sleep(2)
        xml = dump()
        if not tap_text(xml, "ثبت پرداخت", 4):
            serial("input swipe 360 900 360 350 400", 6); time.sleep(1.5)
            xml = dump()
            tap_text(xml, "ثبت پرداخت", 4)
        time.sleep(3)
        xml = dump()
        pet = centers_of(xml, "android.widget.EditText")
        if pet:
            tap(*pet[0]); time.sleep(1); type_text("500000"); time.sleep(1)
            adb("shell input keyevent 111"); time.sleep(1)
        xml = dump()
        tap_text(xml, "ثبت", 5)
        time.sleep(3)
        shot("11-payment-added")

    adb("shell am start -n com.rayadent.app/.FinanceActivity")
    time.sleep(4)
    shot("12-finance")

    adb("shell am start -n com.rayadent.app/.SettingsActivity")
    time.sleep(4)
    shot("13-settings")
    xml = dump()
    sw = centers_of(xml, "android.widget.Switch")
    log("switches:", len(sw))
    if sw:
        tap(*sw[0], 3)
        time.sleep(2)
        xml = dump()
        pe = centers_of(xml, "android.widget.EditText")
        if len(pe) >= 1:
            tap(*pe[0]); time.sleep(1); type_text("1234"); time.sleep(1)
            adb("shell input keyevent 111"); time.sleep(0.5)
            xml = dump()
            pe2 = centers_of(xml, "android.widget.EditText")
            if len(pe2) >= 2:
                tap(*pe2[1]); time.sleep(1); type_text("1234"); time.sleep(1)
                adb("shell input keyevent 111"); time.sleep(0.5)
        shot("14-pin-dialog")
        xml = dump()
        if not tap_text(xml, "فعال", 5):
            log("WARN: enable missed")
        time.sleep(2)
        shot("15-lock-enabled")

    adb("shell input keyevent 3")
    time.sleep(2)
    adb("shell am start -n com.rayadent.app/.MainActivity")
    time.sleep(4)
    shot("16-locked-screen")
    xml = dump()
    le = centers_of(xml, "android.widget.EditText")
    if le:
        tap(*le[0]); time.sleep(1); type_text("1234"); time.sleep(1)
        adb("shell input keyevent 111"); time.sleep(0.5)
        xml = dump()
        if not tap_text(xml, "ورود", 4):
            log("WARN: unlock button missed")
        time.sleep(3)
        shot("17-unlocked")

    adb("logcat -c")
    for i in range(3):
        adb("shell am force-stop com.rayadent.app")
        time.sleep(2)
        adb("shell am start -n com.rayadent.app/.MainActivity")
        time.sleep(5)
        o = adb("shell pidof com.rayadent.app")
        log(f"hardtest {i+1}: pid={o.strip()}")
        shot(f"18-hardtest-{i+1}")
    f = adb("shell logcat -d -s AndroidRuntime:E | grep -c FATAL || true")
    log("FATAL count:", f.strip())

    log("E2E DONE")


if __name__ == "__main__":
    main()
