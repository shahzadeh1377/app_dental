package com.rayadent.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** دفتر بیماران */
public class PatientsActivity extends BActivity {
    private LinearLayout wrap;
    private EditText search;
    private List<M.Patient> data = new ArrayList<>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView add = Ui.text(this, "＋", 24, 0xFFFFFFFF, Ui.bold(), false);
        add.setPadding(dp(this, 14), 0, dp(this, 14), 0);
        add.setOnClickListener(v -> editDialog(null));

        LinearLayout root = Ui.vCol(this);
        root.addView(Ui.header(this, "بیماران", true, () -> finish(), add));
        LinearLayout body = Ui.vCol(this);
        body.setPadding(dp(this, 14), dp(this, 12), dp(this, 14), dp(this, 8));
        search = Ui.input(this, "جست‌وجوی نام یا تلفن…", "", android.text.InputType.TYPE_CLASS_TEXT);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            public void afterTextChanged(Editable s) { refresh(); }
        });
        body.addView(search);
        root.addView(body);

        ScrollView sc = new ScrollView(this);
        wrap = Ui.vCol(this);
        wrap.setPadding(dp(this, 14), dp(this, 4), dp(this, 14), dp(this, 20));
        sc.addView(wrap);
        root.addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        refresh();
    }

    private void refresh() {
        data = App.db().listPatients(search.getText().toString());
        wrap.removeAllViews();
        if (data.isEmpty()) {
            TextView empty = Ui.text(this, "بیماری ثبت نشده است — با ＋ اضافه کنید.", 14, Ui.TEXT_SUB, null, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(this, 60), 0, 0);
            wrap.addView(empty);
            return;
        }
        for (final M.Patient p : data) {
            wrap.addView(Rows.patientRow(this, p, () -> editDialog(p)));
            Ui.setMargins(wrap.getChildAt(wrap.getChildCount() - 1), 0, 0, 0, dp(this, 8));
        }
    }

    private void editDialog(final M.Patient existing) {
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 20), dp(this, 10), dp(this, 20), 0);
        final EditText name = Ui.input(this, "نام بیمار *", existing == null ? "" : existing.fullName, android.text.InputType.TYPE_CLASS_TEXT);
        box.addView(name);
        final EditText phone = Ui.input(this, "تلفن (اختیاری)", existing == null ? "" : existing.phone, android.text.InputType.TYPE_CLASS_PHONE);
        box.addView(phone);
        Ui.setMargins(phone, 0, dp(this, 10), 0, 0);
        final EditText notes = Ui.input(this, "یادداشت", existing == null ? "" : existing.notes, android.text.InputType.TYPE_CLASS_TEXT);
        box.addView(notes);
        Ui.setMargins(notes, 0, dp(this, 10), 0, 0);

        AlertDialog.Builder ab = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "بیمار جدید" : "ویرایش بیمار")
                .setView(box)
                .setPositiveButton("ذخیره", (d, w) -> {
                    String n = name.getText().toString().trim();
                    if (n.isEmpty()) { Ui.toast(this, "نام را وارد کنید"); return; }
                    M.Patient p = existing != null ? existing : new M.Patient();
                    p.fullName = n;
                    p.phone = Fa.toLatinDigits(phone.getText().toString().trim());
                    p.notes = notes.getText().toString().trim();
                    if (existing == null) { p.createdAt = System.currentTimeMillis(); App.db().insertPatient(p); }
                    else App.db().updatePatient(p);
                    refresh();
                })
                .setNegativeButton("انصراف", null);
        if (existing != null) ab.setNeutralButton("حذف", (d, w) -> {
            App.db().deletePatient(existing.id);
            refresh();
        });
        ab.show();
    }
}
