package com.rayadent.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** جعبه‌ابزار UI — همهٔ نماها با کد ساخته می‌شوند (RTL کامل فارسی) */
public class Ui {
    // رنگ‌ها — هم‌ارز res/values/colors.xml
    public static final int PRIMARY = 0xFF00897B;
    public static final int PRIMARY_DARK = 0xFF00695C;
    public static final int PRIMARY_LIGHT = 0xFFE0F2F1;
    public static final int BG = 0xFFF6F8F8;
    public static final int CARD = 0xFFFFFFFF;
    public static final int TEXT_MAIN = 0xFF1F2933;
    public static final int TEXT_SUB = 0xFF7B8794;
    public static final int DANGER = 0xFFC62828;
    public static final int DANGER_BG = 0xFFFDECEA;
    public static final int OK = 0xFF2E7D32;
    public static final int OK_BG = 0xFFE8F5E9;
    public static final int WARN = 0xFFE65100;
    public static final int WARN_BG = 0xFFFFF3E0;
    public static final int DIVIDER = 0xFFE4E9ED;
    public static final int INPUT_STROKE = 0xFFD5DEE4;
    public static final int READY_BLUE = 0xFF1565C0;

    public static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    public static Typeface reg() { return App.i().fontReg(); }
    public static Typeface med() { return App.i().fontMed(); }
    public static Typeface bold() { return App.i().fontBold(); }

    public static GradientDrawable shape(int fill, int radiusDp, int strokeColor, float strokeDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (strokeColor != 0) g.setStroke(dp(c, strokeDp), strokeColor);
        return g;
    }

    public static LinearLayout vCol(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static TextView text(Context c, String s, float sizeSp, int color, Typeface f, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sizeSp);
        t.setTextColor(color);
        t.setTypeface(f != null ? f : (bold ? bold() : reg()));
        return t;
    }

    public static TextView title(Context c, String s) {
        TextView t = text(c, s, 17, TEXT_MAIN, med(), false);
        t.setTypeface(bold());
        return t;
    }

    public static EditText input(Context c, String hint, String value, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(TEXT_SUB);
        e.setTextColor(TEXT_MAIN);
        e.setTextSize(15);
        e.setTypeface(reg());
        e.setBackground(shape(CARD, 12, INPUT_STROKE, 1, c));
        e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        e.setInputType(inputType);
        if (value != null) e.setText(value);
        return e;
    }

    public static Button button(Context c, String label, int bg, int fg, boolean ghost) {
        Button b = new Button(c);
        b.setText(label);
        b.setTextSize(15);
        b.setTypeface(med());
        b.setTextColor(fg);
        b.setAllCaps(false);
        b.setBackground(ghost ? shape(CARD, 14, PRIMARY, 1.5f, c) : shape(bg, 14, 0, 0, c));
        b.setPadding(dp(c, 16), dp(c, 10), dp(c, 16), dp(c, 10));
        return b;
    }

    public static TextView chip(Context c, String label, boolean active) {
        TextView t = text(c, label, 13, active ? Color.WHITE : PRIMARY, med(), false);
        t.setBackground(shape(active ? PRIMARY : PRIMARY_LIGHT, 20, 0, 0, c));
        t.setPadding(dp(c, 16), dp(c, 7), dp(c, 16), dp(c, 7));
        return t;
    }

    /** نوار بالای صفحه: عنوان + دکمهٔ بازگشت اختیاری + اکشن سمت چپ */
    public static LinearLayout header(Context c, String title, boolean back, Runnable onBack, View action) {
        LinearLayout h = row(c);
        h.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setBackgroundColor(PRIMARY);
        TextView t = text(c, title, 18, Color.WHITE, bold(), false);
        if (back) {
            TextView b = text(c, "‹", 26, Color.WHITE, bold(), false);
            b.setPadding(dp(c, 4), 0, dp(c, 14), dp(c, 2));
            b.setOnClickListener(v -> { if (onBack != null) onBack.run(); });
            h.addView(b);
        }
        h.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (action != null) h.addView(action);
        return h;
    }

    public static TextView statusBadge(Context c, String statusId) {
        int idx = M.statusIndex(statusId);
        int fg, bgc;
        switch (idx) {
            case 1: fg = WARN; bgc = WARN_BG; break;
            case 2: fg = READY_BLUE; bgc = 0xFFE3F2FD; break;
            case 3: fg = OK; bgc = OK_BG; break;
            case 4: fg = DANGER; bgc = DANGER_BG; break;
            default: fg = PRIMARY_DARK; bgc = PRIMARY_LIGHT;
        }
        TextView t = text(c, M.statusFa(statusId), 12, fg, med(), false);
        t.setBackground(shape(bgc, 18, fg, 1, c));
        t.setPadding(dp(c, 12), dp(c, 4), dp(c, 12), dp(c, 4));
        return t;
    }

    public static LinearLayout banner(Context c, String msg, int fg, int bg) {
        LinearLayout b = row(c);
        b.setBackground(shape(bg, 12, 0, 0, c));
        b.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        TextView dot = text(c, "!", 13, Color.WHITE, bold(), false);
        GradientDrawable d = shape(fg, 20, 0, 0, c);
        d.setSize(dp(c, 22), dp(c, 22));
        dot.setBackground(d);
        dot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(c, 22), dp(c, 22));
        dlp.setMargins(0, dp(c, 2), dp(c, 10), 0);
        b.addView(dot, dlp);
        TextView m = text(c, msg, 14, fg, med(), false);
        b.addView(m, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return b;
    }

    public static LinearLayout card(Context c, View inner, int padDp) {
        LinearLayout l = vCol(c);
        l.setBackground(shape(CARD, 14, 0, 0, c));
        l.setPadding(dp(c, padDp), dp(c, padDp), dp(c, padDp), dp(c, padDp));
        l.addView(inner);
        return l;
    }

    public static void toast(Context c, String msg) {
        Toast.makeText(c.getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
    }

    public static void hideKb(Activity a) {
        try {
            View v = a.getCurrentFocus();
            if (v != null) ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Exception ig) {}
    }

    /** اسکرول اصلی صفحه با حاشیهٔ استاندارد */
    public static ScrollView scrollBody(Context c) {
        ScrollView sc = new ScrollView(c);
        sc.setFillViewport(true);
        sc.setBackgroundColor(BG);
        return sc;
    }

    public static LinearLayout pageCol(Context c, int pad) {
        LinearLayout l = vCol(c);
        l.setPadding(dp(c, pad), dp(c, 12), dp(c, pad), dp(c, 24));
        return l;
    }

    public static void sep(LinearLayout parent, Context c, int top, int bottom) {
        View v = new View(c);
        v.setBackgroundColor(DIVIDER);
        parent.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1))));
        setMargins(v, 0, dp(c, top), 0, dp(c, bottom));
    }

    public static void setMargins(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp0 = v.getLayoutParams();
        LinearLayout.LayoutParams lp;
        if (lp0 instanceof LinearLayout.LayoutParams) lp = (LinearLayout.LayoutParams) lp0;
        else lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(l, t, r, b);
        v.setLayoutParams(lp);
    }

    public static TextView label(Context c, String s) { return text(c, s, 13, TEXT_SUB, med(), false); }

    public static void errorBanner(Context c, LinearLayout parent, TextView[] holder, String msg) {
        if (holder[0] != null && holder[0].getParent() != null) ((ViewGroup) holder[0].getParent()).removeView(holder[0]);
        TextView t = text(c, msg, 14, DANGER, med(), false);
        t.setBackground(shape(DANGER_BG, 12, 0, 0, c));
        t.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        holder[0] = t;
        parent.addView(t);
        setMargins(t, 0, dp(c, 10), 0, 0);
    }

    public static void clearBanner(TextView[] holder) {
        if (holder[0] != null && holder[0].getParent() != null)
            ((ViewGroup) holder[0].getParent()).removeView(holder[0]);
        holder[0] = null;
    }
}
