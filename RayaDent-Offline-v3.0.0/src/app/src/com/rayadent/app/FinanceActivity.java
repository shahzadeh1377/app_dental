package com.rayadent.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** مالی: درآمد ماهانه، مطالبات، پرداخت سریع */
public class FinanceActivity extends BActivity {
    private int[] month;                 // ماه جلالی جاریِ نما
    private LinearLayout incomeCard, unpaidCard, listWrap;
    private TextView monthLabel;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        month = Jalali.today();
        build();
        refresh();
    }

    private void build() {
        LinearLayout root = Ui.vCol(this);
        root.addView(Ui.header(this, "مالی", true, () -> finish(), null));

        ScrollView sc = Ui.scrollBody(this);
        LinearLayout page = Ui.pageCol(this, 16);

        LinearLayout monthRow = Ui.row(this);
        TextView prev = Ui.text(this, "‹", 24, Ui.PRIMARY, Ui.bold(), false);
        prev.setPadding(dp(this, 12), 0, dp(this, 12), 0);
        prev.setOnClickListener(v -> { month = shiftMonth(month, -1); refresh(); });
        TextView next = Ui.text(this, "›", 24, Ui.PRIMARY, Ui.bold(), false);
        next.setPadding(dp(this, 12), 0, dp(this, 12), 0);
        next.setOnClickListener(v -> { month = shiftMonth(month, 1); refresh(); });
        monthLabel = Ui.text(this, "", 15, Ui.TEXT_MAIN, Ui.bold(), false);
        monthRow.addView(prev);
        monthRow.addView(monthLabel, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        monthRow.addView(next);
        page.addView(monthRow);
        Ui.setMargins(monthRow, 0, 0, 0, dp(this, 12));

        LinearLayout two = Ui.row(this);
        incomeCard = miniCard();
        unpaidCard = miniCard();
        two.addView(incomeCard, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams lp2 = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp2.setMargins(dp(this, 8), 0, 0, 0);
        two.addView(unpaidCard, lp2);
        page.addView(two);
        Ui.setMargins(two, 0, 0, 0, dp(this, 18));

        page.addView(Ui.title(this, "سفارش‌های دارای مانده"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, 0, 0, dp(this, 10));
        listWrap = Ui.vCol(this);
        page.addView(listWrap);

        sc.addView(page);
        root.addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    private LinearLayout miniCard() {
        LinearLayout c = Ui.vCol(this);
        c.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        c.setPadding(dp(this, 14), dp(this, 12), dp(this, 14), dp(this, 12));
        return c;
    }

    private int[] shiftMonth(int[] j, int delta) {
        int m = j[1] + delta, y = j[0];
        while (m < 1) { m += 12; y--; }
        while (m > 12) { m -= 12; y++; }
        return new int[]{y, m, Math.min(j[2], Jalali.monthLen(y, m))};
    }

    private void refresh() {
        String key = month[0] + "/" + (month[1] < 10 ? "0" : "") + month[1];
        monthLabel.setText(Jalali.MONTHS[month[1] - 1] + " " + Fa.digits(String.valueOf(month[0])));

        incomeCard.removeAllViews();
        TextView iv = Ui.text(this, Fa.money(App.db().incomeInMonth(key)), 18, Ui.OK, Ui.bold(), false);
        incomeCard.addView(iv);
        TextView il = Ui.text(this, "دریافتی این ماه", 12, Ui.TEXT_SUB, null, false);
        incomeCard.addView(il);
        Ui.setMargins(il, 0, dp(this, 2), 0, 0);

        unpaidCard.removeAllViews();
        TextView uv = Ui.text(this, Fa.money(App.db().unpaidTotal()), 18, Ui.DANGER, Ui.bold(), false);
        unpaidCard.addView(uv);
        TextView ul = Ui.text(this, "کل مطالبات", 12, Ui.TEXT_SUB, null, false);
        unpaidCard.addView(ul);
        Ui.setMargins(ul, 0, dp(this, 2), 0, 0);

        listWrap.removeAllViews();
        List<M.Order> all = App.db().listOrders(null, "ALL");
        boolean any = false;
        for (final M.Order o : all) {
            if ("CANCELED".equals(o.status) || o.price <= 0 || o.remaining() <= 0) continue;
            any = true;
            LinearLayout r = Ui.row(this);
            r.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
            r.setPadding(dp(this, 14), dp(this, 12), dp(this, 14), dp(this, 12));
            LinearLayout col = Ui.vCol(this);
            LinearLayout top = Ui.row(this);
            TextView code = Ui.text(this, Fa.digits(o.code), 12.5f, Ui.PRIMARY_DARK, Ui.med(), false);
            top.addView(code, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            top.addView(Ui.text(this, o.patientName, 13.5f, Ui.TEXT_MAIN, Ui.med(), false));
            col.addView(top);
            TextView rem = Ui.text(this, "مانده: " + Fa.money(o.remaining()), 12.5f, Ui.DANGER, null, false);
            col.addView(rem);
            Ui.setMargins(rem, 0, dp(this, 3), 0, 0);
            r.addView(col, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView pay = Ui.text(this, "پرداخت", 13, 0xFFFFFFFF, Ui.med(), false);
            pay.setGravity(Gravity.CENTER);
            pay.setBackground(Ui.shape(Ui.PRIMARY, 10, 0, 0, this));
            pay.setPadding(dp(this, 14), dp(this, 8), dp(this, 14), dp(this, 8));
            pay.setOnClickListener(v -> quickPay(o));
            r.addView(pay);
            listWrap.addView(r);
            Ui.setMargins(r, 0, 0, 0, dp(this, 8));
        }
        if (!any) {
            TextView empty = Ui.text(this, "مانده‌ای برای این وضعیت نیست. 🎉", 13.5f, Ui.TEXT_SUB, null, false);
            listWrap.addView(empty);
        }
    }

    private void quickPay(final M.Order o) {
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 20), dp(this, 10), dp(this, 20), 0);
        final EditText amt = Ui.input(this, "مبلغ (تومان) — مانده: " + Fa.money(o.remaining()), "", InputType.TYPE_CLASS_NUMBER);
        box.addView(amt);
        new AlertDialog.Builder(this)
                .setTitle("پرداخت " + Fa.digits(o.code) + " — " + o.patientName)
                .setView(box)
                .setPositiveButton("ثبت", (d, w) -> {
                    long v = Fa.parseMoney(amt.getText().toString());
                    if (v <= 0) { Ui.toast(this, "مبلغ نامعتبر است"); return; }
                    App.db().addPayment(o.id, v, "");
                    Ui.toast(this, "پرداخت ثبت شد");
                    refresh();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }
}
