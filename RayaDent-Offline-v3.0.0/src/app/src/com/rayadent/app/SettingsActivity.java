package com.rayadent.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** تنظیمات: پروفایل، قفل، پشتیبان‌گیری، دربارهٔ */
public class SettingsActivity extends BActivity {
    private static final int REQ_EXPORT = 41;
    private static final int REQ_IMPORT = 42;

    private LinearLayout profileCard;
    private Switch lockSwitch, bioSwitch;
    private TextView[] banner = new TextView[1];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        build();
    }

    @Override protected void onResume() { super.onResume(); renderProfile(); }

    private void build() {
        LinearLayout root = Ui.vCol(this);
        root.addView(Ui.header(this, "تنظیمات", true, () -> finish(), null));
        ScrollView sc = Ui.scrollBody(this);
        LinearLayout page = Ui.pageCol(this, 16);

        profileCard = Ui.vCol(this);
        page.addView(profileCard);
        Ui.setMargins(profileCard, 0, 0, 0, dp(this, 14));
        TextView editProf = btn("ویرایش پروفایل");
        editProf.setOnClickListener(v -> profileDialog());
        page.addView(editProf, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 46)));
        Ui.setMargins(editProf, 0, 0, 0, dp(this, 18));

        page.addView(Ui.title(this, "قفل اپ"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, 0, 0, dp(this, 8));
        LinearLayout lockCard = Ui.vCol(this);
        lockCard.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        lockCard.setPadding(dp(this, 16), dp(this, 12), dp(this, 16), dp(this, 12));

        LinearLayout lrow = Ui.row(this);
        lrow.addView(Ui.text(this, "رمز ورود به اپ", 14.5f, Ui.TEXT_MAIN, Ui.med(), false),
                new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        lockSwitch = new Switch(this);
        lockSwitch.setChecked(App.p().lockEnabled());
        lockSwitch.setOnCheckedChangeListener((btn, on) -> {
            if (on) setPinDialog();
            else {
                App.p().setLockEnabled(false);
                App.p().setPinHash("");
                Ui.toast(this, "قفل برداشته شد");
            }
        });
        lrow.addView(lockSwitch);
        lockCard.addView(lrow);

        bioSwitch = new Switch(this);
        boolean bioAvailable = Lock.hasFingerprintHardware(this);
        LinearLayout brow = Ui.row(this);
        TextView bt = Ui.text(this, "بازکردن با اثر انگشت", 14.5f, bioAvailable ? Ui.TEXT_MAIN : Ui.TEXT_SUB, Ui.med(), false);
        brow.addView(bt, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        brow.addView(bioSwitch);
        bioSwitch.setEnabled(bioAvailable && App.p().lockEnabled());
        bioSwitch.setChecked(App.p().bioEnabled());
        bioSwitch.setOnCheckedChangeListener((btn, on) -> App.p().setBioEnabled(on));
        lockCard.addView(brow);
        Ui.setMargins(brow, 0, dp(this, 8), 0, 0);

        TextView lockInfo = Ui.text(this, "وقتی قفل فعال باشد، هر بار بازکردن اپ رمز (یا اثر انگشت) می‌خواهد.", 12, Ui.TEXT_SUB, null, false);
        lockCard.addView(lockInfo);
        page.addView(lockCard);
        Ui.setMargins(lockCard, 0, 0, 0, dp(this, 18));

        page.addView(Ui.title(this, "پشتیبان‌گیری و بازیابی"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, 0, 0, dp(this, 8));
        LinearLayout bkCard = Ui.vCol(this);
        bkCard.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        bkCard.setPadding(dp(this, 16), dp(this, 14), dp(this, 16), dp(this, 14));

        TextView info = Ui.text(this,
                "پشتیبان یک فایل JSON است؛ در پیام‌رسان یا حافظه ذخیره کنید و هر وقت خواستید روی هر گوشی بازیابی کنید. همه‌چیز محلی است.",
                12.5f, Ui.TEXT_SUB, null, false);
        bkCard.addView(info);
        Ui.setMargins(info, 0, 0, 0, dp(this, 12));

        LinearLayout bRow = Ui.row(this);
        TextView export = btn("خروجی پشتیبان");
        export.setOnClickListener(v -> doExport());
        bRow.addView(export, new LayoutParams(0, dp(this, 46), 1));
        TextView importB = btn("بازیابی");
        importB.setOnClickListener(v -> doImport());
        LinearLayout.LayoutParams ilp = new LayoutParams(0, dp(this, 46), 1);
        ilp.setMargins(dp(this, 8), 0, 0, 0);
        bRow.addView(importB, ilp);
        bkCard.addView(bRow);
        page.addView(bkCard);
        Ui.setMargins(bkCard, 0, 0, 0, dp(this, 18));

        page.addView(Ui.title(this, "دربارهٔ"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, 0, 0, dp(this, 8));
        LinearLayout about = Ui.vCol(this);
        about.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        about.setPadding(dp(this, 16), dp(this, 14), dp(this, 16), dp(this, 14));
        about.addView(Ui.text(this, "رایادنت نسخهٔ ۳.۰.۰ (آفلاین)", 14, Ui.TEXT_MAIN, Ui.bold(), false));
        TextView a2 = Ui.text(this,
                "کاملاً بدون سرور و بدون اینترنت: بدون مجوز شبکه، بدون حساب کاربری، بدون OTP.\n"
                + "دیتابیس و پشتیبان‌ها فقط روی دستگاه خودتان است.",
                12.5f, Ui.TEXT_SUB, null, false);
        about.addView(a2);
        Ui.setMargins(a2, 0, dp(this, 6), 0, 0);
        page.addView(about);

        sc.addView(page);
        root.addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    private TextView btn(String s) {
        TextView t = Ui.text(this, s, 14, Ui.PRIMARY_DARK, Ui.med(), false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.shape(Ui.PRIMARY_LIGHT, 12, 0, 0, this));
        return t;
    }

    private void renderProfile() {
        profileCard.removeAllViews();
        M.Profile p = App.db().getProfile();
        if (p == null) return;
        profileCard.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        profileCard.setPadding(dp(this, 16), dp(this, 14), dp(this, 16), dp(this, 14));
        LinearLayout r = Ui.row(this);
        LinearLayout col = Ui.vCol(this);
        col.addView(Ui.text(this, p.fullName, 16, Ui.TEXT_MAIN, Ui.bold(), false));
        String sub = ("DENTIST".equals(p.role) ? "دندانپزشک" : "لابراتوار")
                + (p.clinicName.isEmpty() ? "" : " — " + p.clinicName)
                + (p.city.isEmpty() ? "" : " — " + p.city)
                + (p.specialty.isEmpty() ? "" : " — " + p.specialty);
        TextView s2 = Ui.text(this, sub, 12.5f, Ui.TEXT_SUB, null, false);
        col.addView(s2);
        Ui.setMargins(s2, 0, dp(this, 3), 0, 0);
        r.addView(col, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!p.phone.isEmpty()) r.addView(Ui.text(this, Fa.digits(p.phone), 13, Ui.PRIMARY_DARK, null, false));
        profileCard.addView(r);
    }

    private void profileDialog() {
        M.Profile cur = App.db().getProfile();
        if (cur == null) return;
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 20), dp(this, 10), dp(this, 20), 0);
        final EditText name = Ui.input(this, "نام", cur.fullName, InputType.TYPE_CLASS_TEXT);
        box.addView(name);
        final EditText clinic = Ui.input(this, "نام کلینیک/لابراتوار", cur.clinicName, InputType.TYPE_CLASS_TEXT);
        box.addView(clinic);
        Ui.setMargins(clinic, 0, dp(this, 10), 0, 0);
        final EditText city = Ui.input(this, "شهر", cur.city, InputType.TYPE_CLASS_TEXT);
        box.addView(city);
        Ui.setMargins(city, 0, dp(this, 10), 0, 0);
        final EditText phone = Ui.input(this, "تلفن", cur.phone, InputType.TYPE_CLASS_PHONE);
        box.addView(phone);
        Ui.setMargins(phone, 0, dp(this, 10), 0, 0);
        new AlertDialog.Builder(this)
                .setTitle("ویرایش پروفایل")
                .setView(box)
                .setPositiveButton("ذخیره", (d, w) -> {
                    cur.fullName = name.getText().toString().trim();
                    cur.clinicName = clinic.getText().toString().trim();
                    cur.city = city.getText().toString().trim();
                    cur.phone = Fa.toLatinDigits(phone.getText().toString().trim());
                    App.db().saveProfile(cur);
                    renderProfile();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void setPinDialog() {
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 20), dp(this, 10), dp(this, 20), 0);
        final EditText p1 = Ui.input(this, "رمز جدید (حداقل ۴ رقم)", "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        box.addView(p1);
        final EditText p2 = Ui.input(this, "تکرار رمز", "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        box.addView(p2);
        Ui.setMargins(p2, 0, dp(this, 10), 0, 0);
        new AlertDialog.Builder(this)
                .setTitle("تعیین رمز ورود")
                .setView(box)
                .setPositiveButton("فعال‌سازی", (d, w) -> {
                    String a = Fa.toLatinDigits(p1.getText().toString()).trim();
                    String b = Fa.toLatinDigits(p2.getText().toString()).trim();
                    if (a.length() < 4) { Ui.toast(this, "رمز حداقل ۴ رقم باشد"); lockSwitch.setChecked(false); return; }
                    if (!a.equals(b)) { Ui.toast(this, "دو رمز یکسان نیستند"); lockSwitch.setChecked(false); return; }
                    App.p().setPinHash(Lock.sha256(a));
                    App.p().setLockEnabled(true);
                    bioSwitch.setEnabled(Lock.hasFingerprintHardware(this));
                    Ui.toast(this, "قفل فعال شد");
                })
                .setNegativeButton("انصراف", (d, w) -> lockSwitch.setChecked(false))
                .setOnCancelListener(d -> lockSwitch.setChecked(false))
                .show();
    }

    /* ---------------- پشتیبان‌گیری ---------------- */
    private void doExport() {
        try {
            JSONObject json = App.db().exportJson();
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "rayadent-backup-" + Jalali.fmt(Jalali.today()).toString().replace("/", "-") + ".json");
            startActivityForResult(i, REQ_EXPORT);
            pendingExport = json.toString().getBytes("UTF-8");
        } catch (Exception e) {
            Ui.toast(this, "ساخت پشتیبان ناموفق بود");
        }
    }

    private byte[] pendingExport = null;

    private void doImport() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        startActivityForResult(i, REQ_IMPORT);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (req == REQ_EXPORT && pendingExport != null) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(pendingExport);
                os.flush();
                Ui.toast(this, "پشتیبان ذخیره شد");
            } catch (Exception e) { Ui.toast(this, "ذخیره ناموفق بود"); }
            pendingExport = null;
        } else if (req == REQ_IMPORT) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
                final JSONObject obj = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
                new AlertDialog.Builder(this)
                        .setTitle("بازیابی پشتیبان")
                        .setMessage("همهٔ داده‌های فعلی با محتوای فایل پشتیبان جایگزین می‌شود. ادامه بدهم؟")
                        .setPositiveButton("بله، بازیابی کن", (d, w) -> {
                            try {
                                App.db().importJson(obj);
                                Ui.toast(this, "بازیابی کامل شد");
                                setResult(RESULT_OK);
                                finish();
                            } catch (Exception e2) {
                                Ui.toast(this, "فایل معتبر نیست: " + e2.getMessage());
                            }
                        })
                        .setNegativeButton("انصراف", null)
                        .show();
            } catch (Exception e) {
                Ui.toast(this, "خواندن فایل ناموفق بود");
            }
        }
    }
}
