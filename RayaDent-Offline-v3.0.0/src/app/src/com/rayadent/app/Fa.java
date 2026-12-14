package com.rayadent.app;

import java.util.Locale;

/** ابزارهای فارسی: ارقام، پول، جداسازی هزارگان */
public class Fa {
    private static final String[] FA = {"۰","۱","۲","۳","۴","۵","۶","۷","۸","۹"};

    public static String digits(String in) {
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : in.toCharArray()) {
            if (c >= '0' && c <= '9') sb.append(FA[c - '0']);
            else sb.append(c);
        }
        return sb.toString();
    }

    /** تبدیل ارقام فارسی/عربی به لاتین (برای ورودی‌ها) */
    public static String toLatinDigits(String in) {
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : in.toCharArray()) {
            if (c >= 0x06F0 && c <= 0x06F9) sb.append((char) ('0' + (c - 0x06F0)));
            else if (c >= 0x0660 && c <= 0x0669) sb.append((char) ('0' + (c - 0x0660)));
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String num(long n) { return digits(String.valueOf(n)); }

    /** 1234567 → ۱٬۲۳۴٬۵۶۷ */
    public static String money(long v) {
        String s = String.format(Locale.US, "%d", v);
        StringBuilder sb = new StringBuilder();
        int c = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            sb.append(s.charAt(i));
            if (++c % 3 == 0 && i > 0) sb.append('\u066C'); // ٬
        }
        return digits(sb.reverse().toString());
    }

    public static String toman(long v) { return money(v) + " تومان"; }

    /** پاک‌سازی متن پول ورودی به عدد لاتین */
    public static long parseMoney(String in) {
        String s = toLatinDigits(in == null ? "" : in).replace("\u066C", "").replace(",", "").trim();
        if (s.isEmpty()) return 0;
        try { return Long.parseLong(s); } catch (Exception e) { return 0; }
    }

    public static boolean validMobile(String m) {
        String s = toLatinDigits(m == null ? "" : m).trim();
        return s.matches("^09\\d{9}$");
    }
}
