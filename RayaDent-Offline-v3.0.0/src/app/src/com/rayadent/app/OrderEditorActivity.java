package com.rayadent.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** ساخت/ویرایش سفارش — کاملاً محلی */
public class OrderEditorActivity extends BActivity {
    private AutoCompleteTextView patient;
    private EditText patientPhone, counterparty, price, notes, dueField, teethField;
    private Spinner workType, shade, material;
    private long orderId = -1;
    private M.Order existing;
    private long due = 0;
    private final Set<Integer> teeth = new HashSet<>();
    private LinearLayout root;
    private TextView[] banner = new TextView[1];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        orderId = getIntent().getLongExtra("id", -1);
        if (orderId > 0) existing = App.db().getOrder(orderId);
        build();
    }

    private void build() {
        M.Profile prof = App.db().getProfile();
        boolean dentist = prof != null && "DENTIST".equals(prof.role);

        TextView back = Ui.text(this, "‹", 26, 0xFFFFFFFF, Ui.bold(), false);
        back.setPadding(dp(this, 6), 0, dp(this, 12), dp(this, 2));
        back.setOnClickListener(v -> finish());

        LinearLayout rootL = Ui.vCol(this);
        rootL.addView(Ui.header(this, orderId > 0 ? "ویرایش سفارش" : (dentist ? "سفارش جدید" : "کار جدید"),
                true, () -> finish(), null));

        ScrollView sc = Ui.scrollBody(this);
        root = Ui.pageCol(this, 16);

        root.addView(sectionTitle("بیمار"));
        patient = new AutoCompleteTextView(this);
        styleInput(patient, "نام بیمار *");
        List<M.Patient> plist = App.db().listPatients(null);
        List<String> names = new ArrayList<>();
        for (M.Patient p : plist) names.add(p.fullName);
        ArrayAdapter<String> pa = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        patient.setAdapter(pa);
        root.addView(patient);
        Ui.setMargins(patient, 0, dp(this, 6), 0, dp(this, 12));

        patientPhone = Ui.input(this, "تلفن بیمار (اختیاری)", "", InputType.TYPE_CLASS_PHONE);
        root.addView(patientPhone);
        Ui.setMargins(patientPhone, 0, 0, 0, dp(this, 12));

        root.addView(sectionTitle(dentist ? "لابراتوار مقصد" : "دندانپزشک سفارش‌دهنده"));
        counterparty = Ui.input(this, dentist ? "مثلاً لابراتوار یزد" : "مثلاً دکتر رضایی", "", InputType.TYPE_CLASS_TEXT);
        root.addView(counterparty);
        Ui.setMargins(counterparty, 0, 0, 0, dp(this, 12));

        root.addView(sectionTitle("مشخصات کار"));
        root.addView(Ui.label(this, "نوع کار"));
        workType = spinner(M.WORK_TYPES);
        root.addView(workType);
        Ui.setMargins(workType, 0, dp(this, 6), 0, dp(this, 12));

        teethField = Ui.input(this, "دندان‌ها — برای انتخاب بزنید", "", InputType.TYPE_NULL);
        teethField.setFocusable(false);
        teethField.setOnClickListener(v -> teethDialog());
        root.addView(teethField);
        Ui.setMargins(teethField, 0, 0, 0, dp(this, 12));

        root.addView(Ui.label(this, "کد رنگ"));
        shade = spinner(M.SHADES);
        root.addView(shade);
        Ui.setMargins(shade, 0, dp(this, 6), 0, dp(this, 12));

        root.addView(Ui.label(this, "متریال"));
        material = spinner(M.MATERIALS);
        root.addView(material);
        Ui.setMargins(material, 0, dp(this, 6), 0, dp(this, 12));

        root.addView(sectionTitle("زمان و مبلغ"));
        root.addView(Ui.label(this, "مهلت تحویل (شمسی)"));
        dueField = Ui.input(this, "برای انتخاب تاریخ بزنید", "", InputType.TYPE_NULL);
        dueField.setFocusable(false);
        dueField.setOnClickListener(v -> dueDialog());
        root.addView(dueField);
        Ui.setMargins(dueField, 0, dp(this, 6), 0, dp(this, 12));

        price = Ui.input(this, "مبلغ (تومان) — اختیاری", "", InputType.TYPE_CLASS_NUMBER);
        price.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            public void afterTextChanged(android.text.Editable s) {
                price.removeTextChangedListener(this);
                long v = Fa.parseMoney(s.toString());
                price.setText(s.length() == 0 ? "" : Fa.money(v));
                price.setSelection(price.getText().length());
                price.addTextChangedListener(this);
            }
        });
        root.addView(price);
        Ui.setMargins(price, 0, 0, 0, dp(this, 12));

        root.addView(sectionTitle("توضیحات"));
        notes = Ui.input(this, "هر نکتهٔ لازم برای لابراتوار…", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        notes.setMinLines(3);
        root.addView(notes);
        Ui.setMargins(notes, 0, 0, 0, dp(this, 16));

        Button save = Ui.button(this, orderId > 0 ? "ذخیرهٔ تغییرات" : "ثبت سفارش", Ui.PRIMARY, 0xFFFFFFFF, false);
        save.setOnClickListener(v -> persist());
        root.addView(save, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 52)));

        if (existing != null) fillFrom(existing);
        else {
            int[] t = Jalali.today();
            due = Jalali.toEpoch(t[0], t[1], t[2]) + 7 * 86400000L; // پیش‌فرض: یک هفتهٔ بعد
            showDue();
        }

        sc.addView(root);
        rootL.addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(rootL);
    }

    private TextView sectionTitle(String s) {
        TextView t = Ui.text(this, s, 14.5f, Ui.PRIMARY_DARK, Ui.bold(), false);
        Ui.setMargins(t, 0, dp(this, 8), 0, dp(this, 2));
        return t;
    }

    private void styleInput(EditText e, String hint) {
        e.setHint(hint);
        e.setHintTextColor(Ui.TEXT_SUB);
        e.setTextColor(Ui.TEXT_MAIN);
        e.setTextSize(15);
        e.setTypeface(Ui.reg());
        e.setBackground(Ui.shape(0xFFFFFFFF, 12, Ui.INPUT_STROKE, 1, this));
        e.setPadding(dp(this, 14), dp(this, 12), dp(this, 14), dp(this, 12));
    }

    private Spinner spinner(String[] items) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        s.setBackground(Ui.shape(0xFFFFFFFF, 12, Ui.INPUT_STROKE, 1, this));
        s.setPadding(dp(this, 8), dp(this, 6), dp(this, 8), dp(this, 6));
        s.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 48)));
        return s;
    }

    private void teethDialog() {
        AlertDialog.Builder ab = new AlertDialog.Builder(this);
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 16), dp(this, 16), dp(this, 16), dp(this, 16));
        int[][] quads = {
            {18, 17, 16, 15, 14, 13, 12, 11},
            {21, 22, 23, 24, 25, 26, 27, 28},
            {48, 47, 46, 45, 44, 43, 42, 41},
            {31, 32, 33, 34, 35, 36, 37, 38}
        };
        List<TextView> cells = new ArrayList<>();
        for (int q = 0; q < 4; q++) {
            GridLayout g = new GridLayout(this);
            g.setColumnCount(8);
            for (final int tooth : quads[q]) {
                TextView t = Ui.text(this, Fa.digits(String.valueOf(tooth)), 13,
                        teeth.contains(tooth) ? 0xFFFFFFFF : Ui.PRIMARY_DARK, Ui.med(), false);
                t.setGravity(Gravity.CENTER);
                t.setBackground(Ui.shape(teeth.contains(tooth) ? Ui.PRIMARY : Ui.PRIMARY_LIGHT, 10, 0, 0, this));
                GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
                glp.width = dp(this, 44); glp.height = dp(this, 44);
                glp.setMargins(dp(this, 3), dp(this, 3), dp(this, 3), dp(this, 3));
                t.setLayoutParams(glp);
                t.setOnClickListener(v -> {
                    boolean on = teeth.contains(tooth);
                    if (on) teeth.remove(tooth); else teeth.add(tooth);
                    t.setTextColor(on ? Ui.PRIMARY_DARK : 0xFFFFFFFF);
                    t.setBackground(Ui.shape(on ? Ui.PRIMARY_LIGHT : Ui.PRIMARY, 10, 0, 0, this));
                });
                cells.add(t);
                g.addView(t);
            }
            box.addView(g);
            Ui.setMargins(g, 0, dp(this, 6), 0, 0);
        }
        ab.setView(box);
        ab.setPositiveButton("تأیید", (d, w) -> showTeeth());
        ab.setNeutralButton("پاک‌کردن", (d, w) -> { teeth.clear(); showTeeth(); });
        ab.setNegativeButton("انصراف", null);
        ab.show();
    }

    private void showTeeth() {
        List<Integer> s = new ArrayList<>(teeth);
        java.util.Collections.sort(s);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.size(); i++) { if (i > 0) sb.append("، "); sb.append(s.get(i)); }
        teethField.setText(sb.toString().isEmpty() ? "" : Fa.digits(sb.toString()));
        teethField.setHint(sb.toString().isEmpty() ? "دندان‌ها — برای انتخاب بزنید" : "");
    }

    private void dueDialog() {
        int[] cur = due > 0 ? Jalali.fromEpoch(due) : Jalali.today();
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 16), dp(this, 12), dp(this, 16), dp(this, 4));

        LinearLayout quick = Ui.row(this);
        quick.setGravity(Gravity.CENTER);
        addQuick(quick, "امروز", 0);
        addQuick(quick, "فردا", 1);
        addQuick(quick, "۳ روز", 3);
        addQuick(quick, "۱ هفته", 7);
        addQuick(quick, "۲ هفته", 14);
        box.addView(quick);

        LinearLayout row = Ui.row(this);
        final android.widget.NumberPicker py = picker(row, cur[0], 1370, 1450);
        final android.widget.NumberPicker pm = picker(row, cur[1], 1, 12);
        final android.widget.NumberPicker pd = picker(row, cur[2], 1, Jalali.monthLen(cur[0], cur[1]));
        box.addView(row);
        android.widget.NumberPicker.OnValueChangeListener fix = (p, oldV, newV) -> {
            int maxY = pm.getValue() == 12 && Jalali.monthLen(py.getValue(), 12) == 30 ? 30 : Jalali.monthLen(py.getValue(), pm.getValue());
            pd.setMaxValue(maxY);
        };
        py.setOnValueChangedListener(fix);
        pm.setOnValueChangedListener(fix);

        TextView preview = Ui.text(this, "", 13, Ui.PRIMARY_DARK, Ui.med(), false);
        Runnable upd = () -> preview.setText("انتخاب: " + Jalali.fmtLongJ(new int[]{py.getValue(), pm.getValue(), pd.getValue()}));
        Runnable[] updRef = new Runnable[]{upd};
        android.widget.NumberPicker.OnValueChangeListener fix2 = (p, o, n) -> {
            int maxY = Jalali.monthLen(py.getValue(), pm.getValue());
            pd.setMaxValue(maxY);
            updRef[0].run();
        };
        py.setOnValueChangedListener(fix2);
        pm.setOnValueChangedListener(fix2);
        pd.setOnValueChangedListener(fix2);
        upd.run();
        box.addView(preview);
        Ui.setMargins(preview, 0, dp(this, 6), 0, 0);

        new AlertDialog.Builder(this)
                .setTitle("مهلت تحویل")
                .setView(box)
                .setPositiveButton("تأیید", (d, w) -> {
                    due = Jalali.toEpoch(py.getValue(), pm.getValue(), pd.getValue());
                    showDue();
                })
                .setNeutralButton("بدون مهلت", (d, w) -> { due = 0; showDue(); })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void addQuick(LinearLayout row, String label, final int days) {
        TextView t = Ui.chip(this, label, false);
        t.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            int[] cur = Jalali.fromEpoch(now);
            long today0 = Jalali.toEpoch(cur[0], cur[1], cur[2]);
            int[] target = Jalali.fromEpoch(today0 + days * 86400000L);
            due = today0 + days * 86400000L;
            showDue();
            Ui.toast(this, "مهلت: " + Jalali.fmt(target));
        });
        LinearLayout.LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(this, 4), 0, dp(this, 4), 0);
        row.addView(t, lp);
    }

    private android.widget.NumberPicker picker(LinearLayout row, int val, int min, int max) {
        android.widget.NumberPicker p = new android.widget.NumberPicker(this);
        p.setMinValue(min);
        p.setMaxValue(max);
        p.setValue(val);
        p.setFormatter(v -> Fa.digits(String.valueOf(v)));
        LinearLayout.LayoutParams lp = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        row.addView(p, lp);
        return p;
    }

    private void showDue() {
        dueField.setText(due > 0 ? Jalali.fmtLongJ(Jalali.fromEpoch(due)) : "");
        dueField.setHint(due > 0 ? "" : "برای انتخاب تاریخ بزنید");
    }

    private void fillFrom(M.Order o) {
        patient.setText(o.patientName);
        patientPhone.setText(o.patientPhone);
        counterparty.setText(o.counterparty);
        for (int i = 0; i < M.WORK_TYPES.length; i++) if (M.WORK_TYPES[i].equals(o.workType)) workType.setSelection(i);
        for (int i = 0; i < M.SHADES.length; i++) if (M.SHADES[i].equals(o.shade)) shade.setSelection(i);
        for (int i = 0; i < M.MATERIALS.length; i++) if (M.MATERIALS[i].equals(o.material)) material.setSelection(i);
        for (String part : o.teeth.split("[،,]")) {
            try { teeth.add(Integer.parseInt(part.trim().replaceAll("\\D", ""))); } catch (Exception ig) {}
        }
        showTeeth();
        due = o.dueDate;
        showDue();
        price.setText(o.price > 0 ? Fa.money(o.price) : "");
        notes.setText(o.notes);
    }

    private void persist() {
        String pn = patient.getText().toString().trim();
        if (pn.isEmpty()) {
            Ui.toast(this, "نام بیمار را وارد کنید");
            return;
        }
        long now = System.currentTimeMillis();
        M.Order o = existing != null ? existing : new M.Order();
        o.patientName = pn;
        o.patientPhone = Fa.toLatinDigits(patientPhone.getText().toString().trim());
        o.counterparty = counterparty.getText().toString().trim();
        o.workType = (String) workType.getSelectedItem();
        o.shade = (String) shade.getSelectedItem();
        o.material = (String) material.getSelectedItem();
        o.teeth = plainTeeth();
        o.dueDate = due;
        o.price = Fa.parseMoney(price.getText().toString());
        o.notes = notes.getText().toString().trim();
        o.updatedAt = now;
        if (existing == null) {
            o.direction = "DENTIST".equals(App.p().role()) ? "SENT" : "RECEIVED";
            o.code = App.p().orderPrefix() + "-" + App.p().nextOrderNo();
            o.status = "NEW";
            o.createdAt = now;
            long id = App.db().insertOrder(o);
            App.p().bumpOrderNo();
            o.id = id;
            Ui.toast(this, "سفارش " + Fa.digits(o.code) + " ثبت شد");
        } else {
            App.db().updateOrder(o);
            Ui.toast(this, "تغییرات ذخیره شد");
        }
        setResult(RESULT_OK);
        finish();
    }

    private String plainTeeth() {
        List<Integer> s = new ArrayList<>(teeth);
        java.util.Collections.sort(s);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.size(); i++) { if (i > 0) sb.append(","); sb.append(s.get(i)); }
        return sb.toString();
    }
}
