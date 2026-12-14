#!/usr/bin/env python3
"""offline_drive2.py — درایو E2E با مختصات ثابت (adb-only) + اسکرین‌شات هر مرحله"""
import sys, time, subprocess, os

ADB = "/tmp/my-project/emul2/tools/adb"
SER = "127.0.0.1:15556"
SHOTS = "/tmp/my-project/download/rayadent-vm-evidence/fix13-offline"
os.makedirs(SHOTS, exist_ok=True)
t0 = time.time()


def log(*a):
    print(f"[{time.time()-t0:5.0f}s]", *a, flush=True)


def adb(cmd, timeout=60):
    return subprocess.run([ADB, "-s", SER, "shell"] + cmd.split(" "),
                          capture_output=True, text=True, timeout=timeout).stdout


def tap(x, y, wait=2.0):
    adb(f"input tap {x} {y}")
    time.sleep(wait)


def swipe(x1, y1, x2, y2, ms=300, wait=1.5):
    adb(f"input swipe {x1} {y1} {x2} {y2} {ms}")
    time.sleep(wait)


def typ(s):
    adb(f"input text '{s}'")
    time.sleep(1)


def key(k, wait=1.2):
    adb(f"input keyevent {k}")
    time.sleep(wait)


def shot(name):
    try:
        subprocess.run(["/tmp/my-project/emul2/rootfs/usr/bin/qemu-system-x86_64"],
                       capture_output=True)  # noop warm
    except Exception:
        pass
    import socket
    s = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
    try:
        s.connect("/tmp/my-project/emul/mon.sock")
        time.sleep(0.3)
        try: s.recv(65536)
        except Exception: pass
        ppm = f"/tmp/my-project/emul/sd-{name}.ppm"
        s.sendall(f"screendump {ppm}\n".encode())
        time.sleep(2.5)
        try: s.recv(65536)
        except Exception: pass
        s.close()
        from PIL import Image
        im = Image.open(ppm)
        im.save(f"{SHOTS}/{name}.png")
        log("shot:", name)
    except Exception as e:
        log("shot FAIL", name, str(e)[:80])


def main():
    # ۰) ریست تمیز اپ
    adb("shell am force-stop com.rayadent.app")
    time.sleep(2)
    adb("shell pm clear com.rayadent.app")   # دادهٔ تازه — راه‌اندازی از صفر
    time.sleep(2)
    adb("logcat -c")
    adb("shell am start -n com.rayadent.app/.MainActivity")
    time.sleep(7)
    shot("02-first-launch")

    # ۱) راه‌اندازی: انتخاب دندانپزشک + فرم
    tap(512, 258, 1.5)          # کارت دندانپزشک
    tap(512, 460, 1.5)          # نام
    typ("DrAliRezaei")
    key(4)                      # بستن کیبورد
    tap(512, 540, 1.5)          # کلینیک
    typ("ClinicNoServer")
    key(4)
    tap(512, 710, 1.5)          # تلفن
    typ("09130000001")
    key(4)
    shot("03-setup-filled")

    # ۲) اسکرول و شروع
    swipe(512, 640, 512, 220)
    shot("03b-setup-scrolled")
    tap(512, 640, 4)            # دکمهٔ شروع می‌کنم (بعد از اسکرول)
    shot("04-dashboard")

    # ۳) سفارش جدید
    tap(147, 588, 4)            # میان‌بر «سفارش جدید» — تقریبی؛ ردیف اول میان‌برها
    shot("05-order-editor")

    tap(512, 300, 1.5)          # فیلد نام بیمار (اولین EditText)
    typ("PatientTest")
    key(4)
    swipe(512, 640, 512, 200)
    shot("05b-editor-scrolled")
    tap(512, 620, 4)            # دکمهٔ ثبت سفارش (بعد از اسکرول)
    time.sleep(2)
    shot("06-after-save")

    # ۴) لیست و جزئیات
    adb("shell am start -n com.rayadent.app/.OrdersActivity")
    time.sleep(4)
    shot("07-orders-list")
    tap(512, 380, 4)            # روی ردیف سفارش
    shot("08-order-detail")

    # ۵) تغییر وضعیت: «در حال ساخت» چیپ — ردیف چیپ‌ها زیر کارت
    tap(700, 545, 3)
    shot("09-status-changed")

    # ۶) PDF برگ سفارش
    tap(700, 690, 3)
    swipe(512, 640, 512, 300)
    tap(760, 480, 6)
    shot("10-pdf-share")
    key(4, 2)                   # بستن chooser
    shot("10b-after-share")

    # ۷) مالی
    adb("shell am start -n com.rayadent.app/.FinanceActivity")
    time.sleep(4)
    shot("12-finance")

    # ۸) تنظیمات و قفل PIN
    adb("shell am start -n com.rayadent.app/.SettingsActivity")
    time.sleep(4)
    shot("13-settings")
    tap(950, 640, 3)            # سوییچ رمز — تقریبی
    shot("13b-pin-dialog")
    # رمز: بعد از باز شدن دیالوگ، فیلد اول
    tap(512, 330, 1.5)
    typ("1234")
    tap(512, 410, 1.5)
    typ("1234")
    key(4)
    shot("14-pin-dialog-filled")
    tap(700, 480, 3)            # فعال‌سازی
    shot("15-lock-enabled")

    # ۹) قفل و بازگشایی
    key(3, 2)                   # home
    adb("shell am start -n com.rayadent.app/.MainActivity")
    time.sleep(4)
    shot("16-locked-screen")
    tap(512, 350, 1.5)
    typ("1234")
    key(4)
    tap(512, 470, 3)            # دکمهٔ ورود
    shot("17-unlocked")

    # ۱۰) hardtest ×۳
    adb("logcat -c")
    for i in range(1, 4):
        adb("shell am force-stop com.rayadent.app")
        time.sleep(2)
        adb("shell am start -n com.rayadent.app/.MainActivity")
        time.sleep(6)
        pid = adb("shell pidof com.rayadent.app").strip()
        log(f"hardtest {i}: pid={pid}")
        shot(f"18-hardtest-{i}")
    f = adb("shell logcat -d | grep -c FATAL") if False else adb("shell logcat -d -s AndroidRuntime:E")
    fatals = sum(1 for line in f.splitlines() if "FATAL" in line)
    log("FATAL exceptions:", fatals)
    open("/tmp/drive2-result.txt", "w").write(f"fatals={fatals}\n")
    log("DONE")


if __name__ == "__main__":
    main()
