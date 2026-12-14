package com.rayadent.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** راه‌اندازی اولیه — جایگزین کامل gate سرور: ۳۰ ثانیه، بدون هیچ شبکه‌ای */
public class SetupActivity extends Activity {
    private String role = "DENTIST";
    private LinearLayout roleDentist, roleLab;
    private LinearLayout form, specWrap;
    private TextView[] banner = new TextView[1];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        ScrollView sc = Ui.scrollBody(this);
        LinearLayout page = Ui.pageCol(this, 20);

        TextView logo = Ui.text(this, "د", 34, Ui.PRIMARY, App.i().fontBold(), false);
        logo.setBackground(Ui.shape(Ui.PRIMARY_LIGHT, 24, 0, 0, this));
        logo.setGravity(Gravity.CENTER);
        page.addView(logo, new LayoutParams(dp(this, 64), dp(this, 64)));
        Ui.setMargins(logo, 0, dp(this, 16), 0, dp(this, 10));

        page.addView(Ui.text(this, "رایادنت", 24, Ui.TEXT_MAIN, App.i().fontBold(), false));
        TextView sub = Ui.text(this, "مدیریت سفارش‌های دندان‌سازی — نسخهٔ کاملاً آفلاین، بدون نیاز به سرور", 14, Ui.TEXT_SUB, null, false);
        page.addView(sub);
        Ui.setMargins(sub, 0, dp(this, 4), 0, dp(this, 20));

        page.addView(Ui.title(this, "شما کدام هستید؟"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, dp(this, 6), 0, dp(this, 10));

        roleDentist = roleCard("دندانپزشک", "ثبت سفارش برای لابراتوار", "مثبت سفراش");
        roleLab = roleCard("لابراتوار", "مدیریت کارهای دریافتی", "ساخت پروتز");
        page.addView(roleDentist);
        page.addView(roleLab);
        Ui.setMargins(roleDentist, 0, 0, 0, dp(this, 10));

        form = Ui.vCol(this);
        page.addView(form);
        Ui.setMargins(form, 0, dp(this, 14), 0, 0);

        sc.addView(page);
        setContentView(sc);
        buildForm();
        applyRoleSelection();
    }

    private LinearLayout roleCard(String title, String desc, String tagline) {
        LinearLayout c = Ui.vCol(this);
        c.setBackground(Ui.shape(Ui.CARD, 16, Ui.PRIMARY, 1.5f, this));
        c.setPadding(dp(this, 18), dp(this, 14), dp(this, 18), dp(this, 14));
        c.addView(Ui.title(this, title));
        TextView d = Ui.text(this, desc, 13, Ui.TEXT_SUB, null, false);
        c.addView(d);
        Ui.setMargins(d, 0, dp(this, 2), 0, 0);
        c.setOnClickListener(v -> { role = title.equals("دندانپزشک") ? "DENTIST" : "LAB"; applyRoleSelection(); });
        return c;
    }

    private void applyRoleSelection() {
        boolean dentist = "DENTIST".equals(role);
        roleDentist.setBackground(Ui.shape(dentist ? Ui.PRIMARY_LIGHT : Ui.CARD, 16, dentist ? Ui.PRIMARY : Ui.INPUT_STROKE, dentist ? 2f : 1.5f, this));
        roleLab.setBackground(Ui.shape(!dentist ? Ui.PRIMARY_LIGHT : Ui.CARD, 16, !dentist ? Ui.PRIMARY : Ui.INPUT_STROKE, !dentist ? 2f : 1.5f, this));
        View spec = form.findViewWithTag("specWrap");
        if (spec != null) spec.setVisibility(dentist ? View.VISIBLE : View.GONE);
    }

    private void buildForm() {
        form.addView(Ui.label(this, "نام و نام خانوادگی"));
        EditText name = Ui.input(this, "مثلاً دکتر علی رضایی", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        name.setTag("name");
        form.addView(name);
        Ui.setMargins(name, 0, dp(this, 4), 0, dp(this, 12));

        form.addView(Ui.label(this, role.equals("LAB") ? "نام لابراتوار" : "نام کلینیک / مطب (اختیاری)"));
        EditText clinic = Ui.input(this, role.equals("LAB") ? "مثلاً لابراتوار دندان‌سازی یزد" : "مثلاً کلینیک لبخند", "", InputType.TYPE_CLASS_TEXT);
        clinic.setTag("clinic");
        form.addView(clinic);
        Ui.setMargins(clinic, 0, dp(this, 4), 0, dp(this, 12));

        form.addView(Ui.label(this, "شهر"));
        Spinner city = new Spinner(this);
        ArrayAdapter<String> ca = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, M.CITIES);
        ca.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        city.setAdapter(ca);
        city.setTag("city");
        city.setBackground(Ui.shape(Ui.CARD, 12, Ui.INPUT_STROKE, 1, this));
        city.setPadding(dp(this, 8), dp(this, 6), dp(this, 8), dp(this, 6));
        form.addView(city, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 48)));
        Ui.setMargins(city, 0, dp(this, 4), 0, dp(this, 12));

        form.addView(Ui.label(this, "تلفن همراه"));
        EditText phone = Ui.input(this, "۰۹…", "", InputType.TYPE_CLASS_PHONE);
        phone.setTag("phone");
        form.addView(phone);
        Ui.setMargins(phone, 0, dp(this, 4), 0, dp(this, 12));

        LinearLayout specWrap = Ui.vCol(this);
        specWrap.setTag("specWrap");
        specWrap.addView(Ui.label(this, "تخصص"));
        Spinner spec = new Spinner(this);
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, M.SPECIALTIES);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spec.setAdapter(sa);
        spec.setTag("spec");
        spec.setBackground(Ui.shape(Ui.CARD, 12, Ui.INPUT_STROKE, 1, this));
        spec.setPadding(dp(this, 8), dp(this, 6), dp(this, 8), dp(this, 6));
        specWrap.addView(spec, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 48)));
        Ui.setMargins(specWrap, 0, dp(this, 4), 0, dp(this, 12));
        form.addView(specWrap);

        TextView info = Ui.text(this, "هیچ داده‌ای از گوشی شما بیرون نمی‌رود؛ همه‌چیز فقط روی همین دستگاه ذخیره می‌شود.", 12.5f, Ui.TEXT_SUB, null, false);
        form.addView(info);
        Ui.setMargins(info, 0, dp(this, 14), 0, 0);

        TextView errHolder = Ui.text(this, "", 0, 0, null, false);
        form.addView(errHolder);
        errHolder.setVisibility(View.GONE);

        LinearLayout btnRow = Ui.row(this);
        Button start = Ui.button(this, "شروع می‌کنم", Ui.PRIMARY, 0xFFFFFFFF, false);
        start.setOnClickListener(v -> save(name, clinic, city, phone, spec));
        btnRow.addView(start, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 52)));
        form.addView(btnRow);
        Ui.setMargins(btnRow, 0, dp(this, 16), 0, 0);
    }

    private void save(EditText name, EditText clinic, Spinner city, EditText phone, Spinner spec) {
        String n = name.getText().toString().trim();
        if (n.length() < 3) {
            Ui.toast(this, "نام و نام خانوادگی را کامل وارد کنید");
            return;
        }
        M.Profile p = new M.Profile();
        p.role = role;
        p.fullName = n;
        p.clinicName = clinic.getText().toString().trim();
        p.city = city.getSelectedItem() == null ? "" : city.getSelectedItem().toString();
        p.phone = Fa.toLatinDigits(phone.getText().toString().trim());
        p.specialty = spec.getSelectedItem() == null ? "" : spec.getSelectedItem().toString();
        p.createdAt = System.currentTimeMillis();
        App.db().saveProfile(p);
        App.p().setRole(role);
        App.p().setHasProfile(true);
        Ui.toast(this, "خوش آمدید! همه‌چیز آماده است.");
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
