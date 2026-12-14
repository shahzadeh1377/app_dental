package com.rayadent.app;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** جزئیات سفارش: وضعیت، تایم‌لاین، PDF، پرداخت‌ها */
public class OrderDetailActivity extends BActivity {
    private long id;
    private M.Order o;
    private M.Profile prof;
    private LinearLayout root, statusBox, payWrap, eventWrap;
    private TextView[] banner = new TextView[1];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        id = getIntent().getLongExtra("id", -1);
        build();
    }

    @Override protected void onResume() {
        super.onResume();
        if (o != null) { o = App.db().getOrder(id); render(); }
    }

    private void build() {
        prof = App.db().getProfile();
        o = App.db().getOrder(id);
        if (o == null) { finish(); return; }

        LinearLayout rootL = Ui.vCol(this);
        TextView edit = Ui.text(this, "ویرایش", 14, 0xFFFFFFFF, Ui.med(), false);
        edit.setPadding(dp(this, 12), 0, dp(this, 12), 0);
        edit.setOnClickListener(v -> {
            Intent i = new Intent(this, OrderEditorActivity.class);
            i.putExtra("id", o.id);
            startActivity(i);
        });
        rootL.addView(Ui.header(this, "سفارش " + Fa.digits(o.code), true, () -> finish(), edit));

        ScrollView sc = Ui.scrollBody(this);
        root = Ui.pageCol(this, 16);
        sc.addView(root);
        rootL.addView(sc, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(rootL);
        render();
    }

    private void render() {
        root.removeAllViews();

        // کارت اصلی
        LinearLayout card = Ui.vCol(this);
        card.setBackground(Ui.shape(0xFFFFFFFF, 14, 0, 0, this));
        card.setPadding(dp(this, 16), dp(this, 14), dp(this, 16), dp(this, 14));

        LinearLayout top = Ui.row(this);
        top.addView(Ui.text(this, o.patientName, 17, Ui.TEXT_MAIN, Ui.bold(), false),
                new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        top.addView(Ui.statusBadge(this, o.status));
        card.addView(top);

        if (!o.patientPhone.isEmpty()) {
            TextView ph = Ui.text(this, "تلفن بیمار: " + Fa.digits(o.patientPhone), 13, Ui.TEXT_SUB, null, false);
            card.addView(ph);
            Ui.setMargins(ph, 0, dp(this, 4), 0, 0);
        }
        if (!o.counterparty.isEmpty()) {
            String lbl = "DENTIST".equals(prof.role) ? "لابراتوار: " : "دندانپزشک: ";
            TextView cp = Ui.text(this, lbl + o.counterparty, 13, Ui.TEXT_SUB, null, false);
            card.addView(cp);
            Ui.setMargins(cp, 0, dp(this, 2), 0, 0);
        }
        Ui.sep(card, this, dp(this, 8), dp(this, 8));

        kv(card, "نوع کار", o.workType);
        kv(card, "دندان‌ها", o.teeth.isEmpty() ? "—" : Fa.digits(o.teeth.replace(",", "، ")));
        kv(card, "کد رنگ", o.shade);
        kv(card, "متریال", o.material);
        kv(card, "تاریخ ثبت", Jalali.fmtLongJ(Jalali.fromEpoch(o.createdAt)));
        kv(card, "مهلت تحویل", o.dueDate > 0 ? Jalali.fmtLong(o.dueDate) : "—");
        if (!o.notes.isEmpty()) kv(card, "توضیحات", o.notes);

        Ui.sep(card, this, dp(this, 6), dp(this, 6));
        kv(card, "مبلغ", Fa.toman(o.price));
        kv(card, "پرداخت‌شده", Fa.toman(o.paidSum));
        kv(card, "مانده", Fa.toman(o.remaining()));
        root.addView(card);

        // تغییر وضعیت
        TextView stTitle = Ui.title(this, "تغییر وضعیت");
        root.addView(stTitle);
        Ui.setMargins(stTitle, 0, dp(this, 14), 0, dp(this, 8));
        statusBox = Ui.row(this);
        for (int i = 0; i < M.ST_IDS.length; i++) {
            final String st = M.ST_IDS[i];
            boolean active = st.equals(o.status);
            TextView c = Ui.chip(this, M.ST_FA[i], active);
            c.setOnClickListener(v -> {
                if (st.equals(o.status)) return;
                App.db().setStatus(o.id, st, "تغییر وضعیت از «" + M.statusFa(o.status) + "» به «" + M.statusFa(st) + "»");
                o = App.db().getOrder(id);
                render();
                Ui.toast(this, "وضعیت: " + M.statusFa(st));
            });
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(this, 3), 0, dp(this, 3), 0);
            statusBox.addView(c, lp);
        }
        root.addView(statusBox);

        // PDF ها
        TextView pdfTitle = Ui.title(this, "خروجی PDF");
        root.addView(pdfTitle);
        Ui.setMargins(pdfTitle, 0, dp(this, 16), 0, dp(this, 8));
        LinearLayout pdfRow = Ui.row(this);
        Button bOrder = Ui.button(this, "برگ سفارش", Ui.PRIMARY, 0xFFFFFFFF, false);
        bOrder.setOnClickListener(v -> makePdfAsync(false));
        pdfRow.addView(bOrder, new LayoutParams(0, dp(this, 48), 1));
        Button bInv = Ui.button(this, "فاکتور", 0xFFFFFFFF, Ui.PRIMARY, true);
        bInv.setOnClickListener(v -> makePdfAsync(true));
        LinearLayout.LayoutParams ilp = new LayoutParams(0, dp(this, 48), 1);
        ilp.setMargins(dp(this, 8), 0, 0, 0);
        pdfRow.addView(bInv, ilp);
        root.addView(pdfRow);

        // پرداخت‌ها
        TextView payTitle = Ui.title(this, "پرداخت‌ها");
        root.addView(payTitle);
        Ui.setMargins(payTitle, 0, dp(this, 16), 0, dp(this, 8));
        payWrap = Ui.vCol(this);
        root.addView(payWrap);
        LinearLayout payRow = Ui.row(this);
        Button addPay = Ui.button(this, o.remaining() > 0 ? "ثبت پرداخت" : "پرداخت جدید", Ui.PRIMARY, 0xFFFFFFFF, false);
        addPay.setOnClickListener(v -> paymentDialog());
        payRow.addView(addPay, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 46)));
        payWrap.addView(payRow);
        Ui.setMargins(payRow, 0, 0, 0, 0);
        renderPayments();

        // تایم‌لاین
        TextView evTitle = Ui.title(this, "سابقهٔ سفارش");
        root.addView(evTitle);
        Ui.setMargins(evTitle, 0, dp(this, 16), 0, dp(this, 8));
        eventWrap = Ui.vCol(this);
        renderEvents(eventWrap);
        root.addView(eventWrap);

        // حذف
        Button del = Ui.button(this, "حذف سفارش", 0xFFFFFFFF, Ui.DANGER, true);
        del.setOnClickListener(v -> confirmDelete());
        root.addView(del, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 48)));
        Ui.setMargins(del, 0, dp(this, 20), 0, 0);
    }

    private void kv(LinearLayout card, String k, String v) {
        LinearLayout r = Ui.row(this);
        TextView kt = Ui.text(this, k + ": ", 13.5f, Ui.TEXT_SUB, null, false);
        r.addView(kt, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView vt = Ui.text(this, v, 13.5f, Ui.TEXT_MAIN, Ui.med(), false);
        r.addView(vt, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(r);
        Ui.setMargins(r, 0, dp(this, 3), 0, 0);
    }

    private void renderPayments() {
        // ردیف‌های پرداخت بین کارت عنوان و دکمه — بازسازی کامل
        List<M.Payment> pays = App.db().payments(o.id);
        int insertAt = 0;
        for (final M.Payment p : pays) {
            LinearLayout r = Ui.row(this);
            r.setBackground(Ui.shape(0xFFFAFBFB, 12, 0, 0, this));
            r.setPadding(dp(this, 12), dp(this, 10), dp(this, 12), dp(this, 10));
            TextView date = Ui.text(this, Jalali.fmtLong(p.paidAt), 12.5f, Ui.TEXT_MAIN, Ui.med(), false);
            r.addView(date, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView amt = Ui.text(this, Fa.money(p.amount), 13, Ui.OK, Ui.bold(), false);
            r.addView(amt);
            LinearLayout.LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(this, insertAt++ == 0 ? 0 : 6), 0, 0);
            payWrap.addView(r, payWrap.getChildCount() - 1, lp);
        }
    }

    private void renderEvents(LinearLayout wrap) {
        wrap.removeAllViews();
        List<M.OrderEvent> evs = App.db().events(o.id);
        if (evs.isEmpty()) {
            wrap.addView(Ui.text(this, "—", 13, Ui.TEXT_SUB, null, false));
            return;
        }
        for (int i = evs.size() - 1; i >= 0; i--) {
            M.OrderEvent e = evs.get(i);
            LinearLayout r = Ui.row(this);
            View dot = new View(this);
            dot.setBackground(Ui.shape(Ui.PRIMARY, 5, 0, 0, this));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(this, 10), dp(this, 10));
            dlp.setMargins(0, dp(this, 6), dp(this, 10), 0);
            r.addView(dot, dlp);
            LinearLayout col = Ui.vCol(this);
            col.addView(Ui.text(this, M.statusFa(e.status) + " — " + e.note, 13, Ui.TEXT_MAIN, Ui.med(), false));
            TextView when = Ui.text(this, Jalali.fmtLong(e.at) + " • " + String.format("%02d:%02d",
                    new java.util.Date(e.at).getHours(), new java.util.Date(e.at).getMinutes()), 11.5f, Ui.TEXT_SUB, null, false);
            col.addView(when);
            Ui.setMargins(when, 0, dp(this, 2), 0, 0);
            r.addView(col, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            wrap.addView(r);
            Ui.setMargins(r, 0, 0, 0, dp(this, 10));
        }
    }

    private void paymentDialog() {
        LinearLayout box = Ui.vCol(this);
        box.setPadding(dp(this, 20), dp(this, 10), dp(this, 20), 0);
        final EditText amt = Ui.input(this, "مبلغ (تومان)" + (o.remaining() > 0 ? " — مانده: " + Fa.money(o.remaining()) : ""), "", InputType.TYPE_CLASS_NUMBER);
        box.addView(amt);
        final EditText note = Ui.input(this, "توضیح (اختیاری)", "", InputType.TYPE_CLASS_TEXT);
        box.addView(note);
        Ui.setMargins(note, 0, dp(this, 10), 0, 0);
        new AlertDialog.Builder(this)
                .setTitle("ثبت پرداخت")
                .setView(box)
                .setPositiveButton("ثبت", (d, w) -> {
                    long v = Fa.parseMoney(amt.getText().toString());
                    if (v <= 0) { Ui.toast(this, "مبلغ نامعتبر است"); return; }
                    App.db().addPayment(o.id, v, note.getText().toString().trim());
                    o = App.db().getOrder(id);
                    render();
                    Ui.toast(this, "پرداخت ثبت شد");
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void sharePdf(java.io.File f) {
        try {
            Uri uri = ShareProvider.uriFor(f);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/pdf");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "اشتراک‌گذاری " + f.getName()));
        } catch (Exception e) {
            Ui.toast(this, "ساخت PDF ناموفق بود: " + e.getMessage());
        }
    }

    /** ساخت PDF در نخ پس‌زمینه + اشتراک‌گذاری روی UI (بدون فریز شدن روی دستگاه‌های کند) */
    private void makePdfAsync(final boolean invoice) {
        Ui.toast(this, invoice ? "در حال ساخت فاکتور…" : "در حال ساخت برگ سفارش…");
        final M.Order ord = o;
        final M.Profile prf = prof;
        new Thread(() -> {
            java.io.File f = null;
            String err = null;
            try {
                f = invoice ? PdfKit.invoice(ord, prf) : PdfKit.orderSheet(ord, prf);
            } catch (Exception e) {
                err = e.getMessage();
            }
            final java.io.File ff = f;
            final String eMsg = err;
            runOnUiThread(() -> {
                if (ff != null) sharePdf(ff);
                else Ui.toast(this, "ساخت PDF ناموفق بود: " + eMsg);
            });
        }, "pdf-gen").start();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("حذف سفارش")
                .setMessage("سفارش " + Fa.digits(o.code) + " برای همیشه حذف شود؟")
                .setPositiveButton("حذف", (d, w) -> {
                    App.db().deleteOrder(o.id);
                    Ui.toast(this, "سفارش حذف شد");
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }
}
