package com.rayadent.app;

import android.content.Context;
import android.hardware.fingerprint.FingerprintManager;
import android.os.Build;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** قفل اپ: رمز عددی + اثر انگشت (اگر سخت‌افزار داشته باشد) */
public class Lock {

    public static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    public static boolean hasFingerprintHardware(Context c) {
        try {
            if (Build.VERSION.SDK_INT < 23) return false;
            FingerprintManager fm = (FingerprintManager) c.getSystemService(Context.FINGERPRINT_SERVICE);
            return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
        } catch (Exception e) { return false; }
    }

    public static FingerprintManager getFingerprintManager(Context c) {
        try { return (FingerprintManager) c.getSystemService(Context.FINGERPRINT_SERVICE); }
        catch (Exception e) { return null; }
    }

    /** آیا هنگام باز شدن اپ قفل لازم است؟ */
    public static boolean needed() {
        return App.p().lockEnabled() && !App.i().unlockedNow;
    }

    public static void unlock() { App.i().unlockedNow = true; }
}
