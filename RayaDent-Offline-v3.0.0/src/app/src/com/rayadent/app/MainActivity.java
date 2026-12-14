package com.rayadent.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** داشبورد اصلی */
public class MainActivity extends BActivity {

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!App.p().hasProfile()) {
            startActivity(new Intent(this, SetupActivity.class));
            finish();
            return;
        }
        build();
    }

    @Override protected void onResume() {
        super.onResume();
        if (App.p().hasProfile()) refresh();
    }

    private LinearLayout page;
    private LinearLayout statsRow1, statsRow2, recentWrap;

    private void build() {
        M.Profile prof = App.db().getProfile();
        boolean dentist = prof != null && "DENTIST".equals(prof.role);

        TextView gear = Ui.text(this, "⚙", 22, 0xFFFFFFFF, null, false);
        gear.setPadding(dp(this, 10), 0, dp(this, 10), 0);
        gear.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        LinearLayout header = Ui.header(this, "رایادنت", false, null, gear);
        String greet = dentist ? "سلام، " + prof.fullName : "سلام، " + (prof.clinicName.isEmpty() ? prof.fullName : prof.clinicName);
        TextView hello = Ui.text(this, greet, 15, Ui.TEXT_MAIN, Ui.med(), false);

        ScrollView sc = Ui.scrollBody(this);
        page = Ui.pageCol(this, 16);
        page.addView(hello);
        Ui.setMargins(hello, 0, dp(this, 8), 0, dp(this, 4));
        TextView offline = Ui.text(this, "حالت آفلاین — همهٔ داده‌ها فقط روی این گوشی", 12, Ui.TEXT_SUB, null, false);
        page.addView(offline);
        Ui.setMargins(offline, 0, 0, 0, dp(this, 14));

        statsRow1 = Ui.row(this);
        statsRow2 = Ui.row(this);
        page.addView(statsRow1);
        Ui.setMargins(statsRow1, 0, 0, 0, dp(this, 10));
        page.addView(statsRow2);
        Ui.setMargins(statsRow2, 0, 0, 0, dp(this, 18));

        // میان‌برها
        LinearLayout quick = Ui.row(this);
        quick.setGravity(Gravity.CENTER);
        TextView b1 = btn(dentist ? "سفارش جدید" : "کار جدید", () -> startActivity(new Intent(this, OrderEditorActivity.class)));
        TextView b2 = btn(dentist ? "سفارش‌ها" : "کارها", () -> startActivity(new Intent(this, OrdersActivity.class)));
        TextView b3 = btn("بیماران", () -> startActivity(new Intent(this, PatientsActivity.class)));
        TextView b4 = btn("مالی", () -> startActivity(new Intent(this, FinanceActivity.class)));
        quick.addView(b1); quick.addView(b2); quick.addView(b3); quick.addView(b4);
        page.addView(quick);
        Ui.setMargins(quick, 0, 0, 0, dp(this, 20));

        page.addView(Ui.title(this, "آخرین سفارش‌ها"));
        Ui.setMargins(page.getChildAt(page.getChildCount() - 1), 0, 0, 0, dp(this, 10));
        recentWrap = Ui.vCol(this);
        page.addView(recentWrap);

        sc.addView(page);
        setContentView(new LinearLayout(this) {{
            setOrientation(LinearLayout.VERTICAL);
            addView(header, new LayoutParams(LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        }});
        refresh();
    }

    private interface Act { void go(); }

    private TextView btn(String label, Act a) {
        TextView t = Ui.text(this, label, 13.5f, Ui.PRIMARY_DARK, Ui.med(), false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.shape(0xFFFFFFFF, 14, Ui.PRIMARY, 1.5f, this));
        LayoutParams lp = new LayoutParams(0, dp(this, 46), 1);
        lp.setMargins(dp(this, 4), 0, dp(this, 4), 0);
        t.setLayoutParams(lp);
        t.setOnClickListener(v -> a.go());
        return t;
    }

    private View statCard(String label, String value, int color) {
        LinearLayout c = Ui.vCol(this);
        c.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        c.setPadding(dp(this, 14), dp(this, 10), dp(this, 14), dp(this, 10));
        c.setGravity(Gravity.CENTER);
        TextView v = Ui.text(this, value, 21, color, Ui.bold(), false);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        c.addView(v);
        TextView l = Ui.text(this, label, 12.5f, Ui.TEXT_SUB, null, false);
        l.setGravity(Gravity.CENTER);
        l.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        c.addView(l);
        LayoutParams lp = new LayoutParams(0, dp(this, 92), 1);
        lp.setMargins(dp(this, 4), 0, dp(this, 4), 0);
        c.setLayoutParams(lp);
        c.setOnClickListener(clk -> startActivity(new Intent(this, OrdersActivity.class)));
        return c;
    }

    private void refresh() {
        statsRow1.removeAllViews();
        statsRow2.removeAllViews();
        statsRow1.addView(statCard(M.statusFa("NEW"), Fa.num(App.db().countByStatus("NEW")), Ui.PRIMARY_DARK));
        statsRow1.addView(statCard(M.statusFa("IN_PROGRESS"), Fa.num(App.db().countByStatus("IN_PROGRESS")), Ui.WARN));
        statsRow2.addView(statCard(M.statusFa("READY"), Fa.num(App.db().countByStatus("READY")), Ui.READY_BLUE));
        statsRow2.addView(statCard("مطالبات", Fa.money(App.db().unpaidTotal()), Ui.DANGER));

        recentWrap.removeAllViews();
        List<M.Order> rec = App.db().listOrders(null, "ALL");
        if (rec.isEmpty()) {
            TextView empty = Ui.text(this, "هنوز سفارشی ثبت نشده — با «سفارش جدید» شروع کنید.", 13.5f, Ui.TEXT_SUB, null, false);
            recentWrap.addView(empty);
            return;
        }
        int n = 0;
        for (M.Order o : rec) {
            if (n++ >= 5) break;
            View row = Rows.orderRow(this, o);
            recentWrap.addView(row);
            Ui.setMargins(row, 0, 0, 0, dp(this, 8));
        }
    }
}
