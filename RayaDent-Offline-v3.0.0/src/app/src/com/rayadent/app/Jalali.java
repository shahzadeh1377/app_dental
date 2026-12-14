package com.rayadent.app;

import java.util.Calendar;

/** تبدیل میلادی↔جلالی — پیاده‌سازی دقیق الگوریتم jalaali-js (با تست خودکار جداگانه) */
public class Jalali {
    public final int jy, jm, jd;

    public Jalali(int jy, int jm, int jd) { this.jy = jy; this.jm = jm; this.jd = jd; }

    private static int div(int a, int b) { return a / b; }              // تقسیم صحیح با قطع به صفر (مثل JS)
    private static int mod(int a, int b) { return a - div(a, b) * b; }

    private static final int[] BREAKS = {-61,9,38,199,426,686,756,818,1111,1181,1210,1635,2060,2097,2192,2262,2324,2394,2456,3178};

    /** [leap, gy, march] */
    private static int[] jalCal(int jy) {
        int bl = BREAKS.length;
        int gy = jy + 621;
        int leapJ = -14, jp = BREAKS[0], jm = 0, jump = 0;
        if (jy < jp || jy >= BREAKS[bl - 1]) throw new IllegalArgumentException("bad jy " + jy);
        for (int i = 1; i < bl; i++) {
            jm = BREAKS[i];
            jump = jm - jp;
            if (jy < jm) break;
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4);
            jp = jm;
        }
        int n = jy - jp;
        leapJ += div(n, 33) * 8 + div(mod(n, 33) + 3, 4);
        if (mod(jump, 33) == 4 && jump - n == 4) leapJ += 1;
        int leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150;
        int march = 20 + leapJ - leapG;
        if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33;
        int leap = mod(mod(n + 1, 33) - 1, 4);
        if (leap == -1) leap = 4;
        return new int[]{leap, gy, march};
    }

    private static int g2d(int gy, int gm, int gd) {
        int d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4)
                + div(153 * mod(gm + 9, 12) + 2, 5)
                + gd - 34840408;
        d = d - div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4) + 752;
        return d;
    }

    private static int[] d2g(int jdn) {
        int j = 4 * jdn + 139361631;
        j = j + div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908;
        int i = div(mod(j, 1461), 4) * 5 + 308;
        int gd = div(mod(i, 153), 5) + 1;
        int gm = mod(div(i, 153), 12) + 1;
        int gy = div(j, 1461) - 100100 + div(8 - gm, 6);
        return new int[]{gy, gm, gd};
    }

    private static int j2d(int jy, int jm, int jd) {
        int[] r = jalCal(jy);
        return g2d(r[1], 3, r[2]) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1;
    }

    private static int[] d2j(int jdn) {
        int gy = d2g(jdn)[0];
        int jy = gy - 621;
        int[] r = jalCal(jy);
        int jdn1f = g2d(gy, 3, r[2]);
        int k = jdn - jdn1f;
        if (k >= 0) {
            if (k <= 185) return new int[]{jy, 1 + div(k, 31), mod(k, 31) + 1};
            k -= 186;
        } else {
            jy -= 1;
            k += 179;
            if (r[0] == 1) k += 1;
        }
        return new int[]{jy, 7 + div(k, 30), mod(k, 30) + 1};
    }

    /** میلادی → جلالی */
    public static int[] toJalali(int gy, int gm, int gd) { return d2j(g2d(gy, gm, gd)); }

    /** جلالی → میلادی */
    public static int[] toGregorian(int jy, int jm, int jd) { return d2g(j2d(jy, jm, jd)); }

    public static int monthLen(int jy, int jm) {
        if (jm <= 6) return 31;
        if (jm <= 11) return 30;
        return jalCal(jy)[0] == 0 ? 30 : 29;
    }

    public static final String[] MONTHS = {"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};
    public static final String[] WD = {"شنبه","یک‌شنبه","دوشنبه","سه‌شنبه","چهارشنبه","پنج‌شنبه","جمعه"};

    public static int[] today() {
        Calendar c = Calendar.getInstance();
        return toJalali(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** epoch millis → [jy,jm,jd] */
    public static int[] fromEpoch(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        return toJalali(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** جلالی → epoch آغاز روز به وقت محلی */
    public static long toEpoch(int jy, int jm, int jd) {
        int[] g = toGregorian(jy, jm, jd);
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(g[0], g[1] - 1, g[2], 0, 0, 0);
        return c.getTimeInMillis();
    }

    /** شنبه=0 … جمعه=6 از epoch */
    public static int weekdayIndex(long epoch) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(epoch);
        int d = c.get(Calendar.DAY_OF_WEEK); // SUN=1..SAT=7
        return d == 7 ? 0 : d; // SAT→0, SUN→1, MON→2 … FRI→6
    }

    /** 1405/08/04 */
    public static String fmt(int[] j) {
        return Fa.digits(j[0] + "/" + (j[1] < 10 ? "0" : "") + j[1] + "/" + (j[2] < 10 ? "0" : "") + j[2]);
    }

    /** شنبه ۴ آبان ۱۴۰۵ */
    public static String fmtLong(long epoch) {
        int[] j = fromEpoch(epoch);
        return WD[weekdayIndex(epoch)] + " " + Fa.digits(String.valueOf(j[2])) + " " + MONTHS[j[1] - 1] + " " + Fa.digits(String.valueOf(j[0]));
    }

    public static String fmtLongJ(int[] j) {
        long e = toEpoch(j[0], j[1], j[2]);
        return WD[weekdayIndex(e)] + " " + Fa.digits(String.valueOf(j[2])) + " " + MONTHS[j[1] - 1] + " " + Fa.digits(String.valueOf(j[0]));
    }

    /** ماه جلالی فعلی به شکل «آبان ۱۴۰۵» برای گروه‌بندی مالی */
    public static String monthKey(int[] j) { return Fa.digits(String.valueOf(j[0])) + "/" + (j[1] < 10 ? "0" : "") + j[1]; }

    public static long addDays(long epoch, int days) { return epoch + days * 86400000L; }
}
