package com.rayadent.app;

import android.content.Context;
import android.content.Intent;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** ردیف‌های نمایشی مشترک بین صفحات */
public class Rows {

    /** ردیف سفارش برای ListView و داشبورد */
    public static LinearLayout orderRow(Context c, final M.Order o) {
        LinearLayout card = Ui.vCol(c);
        card.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, c));
        card.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));

        LinearLayout top = Ui.row(c);
        TextView code = Ui.text(c, Fa.digits(o.code), 13, Ui.PRIMARY_DARK, Ui.med(), false);
        top.addView(code, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        top.addView(Ui.statusBadge(c, o.status));
        card.addView(top);

        LinearLayout mid = Ui.row(c);
        TextView who = Ui.text(c, o.patientName.isEmpty() ? "—" : o.patientName, 15, Ui.TEXT_MAIN, Ui.bold(), false);
        mid.addView(who, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView work = Ui.text(c, o.workType, 13, Ui.TEXT_SUB, null, false);
        mid.addView(work);
        card.addView(mid);
        Ui.setMargins(mid, 0, dp(c, 4), 0, dp(c, 4));

        LinearLayout bottom = Ui.row(c);
        String due = o.dueDate > 0 ? "مهلت: " + Jalali.fmt(Jalali.fromEpoch(o.dueDate)) : "بدون مهلت";
        boolean overdue = o.dueDate > 0 && o.dueDate < System.currentTimeMillis()
                && !"DELIVERED".equals(o.status) && !"CANCELED".equals(o.status);
        TextView dueT = Ui.text(c, due, 12, overdue ? Ui.DANGER : Ui.TEXT_SUB, null, false);
        bottom.addView(dueT, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (o.price > 0) {
            bottom.addView(Ui.text(c, "مانده: " + Fa.money(o.remaining()), 12,
                    o.remaining() > 0 ? Ui.TEXT_MAIN : Ui.OK, null, false));
        }
        card.addView(bottom);

        card.setOnClickListener(v -> {
            Intent i = new Intent(c, OrderDetailActivity.class);
            i.putExtra("id", o.id);
            c.startActivity(i);
        });
        return card;
    }

    /** ردیف بیمار */
    public static LinearLayout patientRow(Context c, final M.Patient p, Runnable onEdit) {
        LinearLayout card = Ui.vCol(c);
        card.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, c));
        card.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));

        LinearLayout top = Ui.row(c);
        TextView name = Ui.text(c, p.fullName, 15, Ui.TEXT_MAIN, Ui.bold(), false);
        top.addView(name, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!p.phone.isEmpty()) {
            TextView ph = Ui.text(c, Fa.digits(p.phone), 13, Ui.PRIMARY_DARK, null, false);
            top.addView(ph);
        }
        card.addView(top);
        if (!p.notes.isEmpty()) {
            TextView nt = Ui.text(c, p.notes, 12.5f, Ui.TEXT_SUB, null, false);
            card.addView(nt);
            Ui.setMargins(nt, 0, dp(c, 4), 0, 0);
        }
        card.setOnClickListener(v -> { if (onEdit != null) onEdit.run(); });
        return card;
    }
}
