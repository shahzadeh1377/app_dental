package com.rayadent.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.BaseAdapter;
import android.widget.ScrollView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** لیست سفارش‌ها با جست‌وجو و فیلتر وضعیت */
public class OrdersActivity extends BActivity {
    private LinearLayout page;
    private EditText search;
    private LinearLayout chips;
    private ListView list;
    private TextView empty;
    private String statusFilter = "";
    private OrderAdapter adapter;
    private List<M.Order> data = new ArrayList<>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(buildView());
        refresh();
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private View buildView() {
        TextView add = Ui.text(this, "＋", 24, 0xFFFFFFFF, Ui.bold(), false);
        add.setPadding(dp(this, 14), 0, dp(this, 14), 0);
        add.setOnClickListener(v -> startActivity(new Intent(this, OrderEditorActivity.class)));

        LinearLayout root = Ui.vCol(this);
        root.addView(Ui.header(this, App.p().role().equals("DENTIST") ? "سفارش‌های من" : "کارهای من", true, () -> finish(), add));

        LinearLayout body = Ui.vCol(this);
        body.setPadding(dp(this, 14), dp(this, 12), dp(this, 14), dp(this, 8));

        search = Ui.input(this, "جست‌وجو: بیمار، شمارهٔ سفارش، لابراتوار…", "", android.text.InputType.TYPE_CLASS_TEXT);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            public void afterTextChanged(Editable s) { refresh(); }
        });
        body.addView(search);

        chips = Ui.row(this);
        chips.setPadding(0, dp(this, 10), 0, dp(this, 4));
        body.addView(chips);

        LinearLayout listWrap = Ui.vCol(this);
        list = new ListView(this);
        list.setDivider(null);
        adapter = new OrderAdapter();
        list.setAdapter(adapter);
        listWrap.addView(list, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));

        empty = Ui.text(this, "چیزی برای نمایش نیست.", 14, Ui.TEXT_SUB, null, false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(this, 60), 0, 0);
        listWrap.addView(empty, new LayoutParams(LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(body);
        root.addView(listWrap, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    private void refresh() {
        data = App.db().listOrders(search.getText().toString(), statusFilter);
        adapter.notifyDataSetChanged();
        empty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
        list.setVisibility(data.isEmpty() ? View.GONE : View.VISIBLE);
        buildChips();
    }

    private void buildChips() {
        chips.removeAllViews();
        addChip("همه", "");
        addChip(M.statusFa("NEW"), "NEW");
        addChip(M.statusFa("IN_PROGRESS"), "IN_PROGRESS");
        addChip(M.statusFa("READY"), "READY");
        addChip(M.statusFa("DELIVERED"), "DELIVERED");
        addChip(M.statusFa("CANCELED"), "CANCELED");
    }

    private void addChip(String label, String id) {
        boolean active = statusFilter.equals(id);
        TextView c = Ui.chip(this, label, active);
        c.setOnClickListener(v -> { statusFilter = id; refresh(); });
        LinearLayout.LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(this, 3), 0, dp(this, 3), 0);
        chips.addView(c, lp);
    }

    private class OrderAdapter extends BaseAdapter {
        @Override public int getCount() { return data.size(); }
        @Override public Object getItem(int i) { return data.get(i); }
        @Override public long getItemId(int i) { return data.get(i).id; }
        @Override public View getView(int i, View cv, ViewGroup parent) {
            return Rows.orderRow(OrdersActivity.this, data.get(i));
        }
    }
}
