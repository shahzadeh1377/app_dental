package com.rayadent.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;

import static com.rayadent.app.ShareProvider.dataDir;

/** ساخت PDF فارسی (برگ سفارش و فاکتور) با فونت وزیرمتن — کاملاً محلی */
public class PdfKit {
    private static final int PAGE_W = 595;   // A4 pt
    private static final int PAGE_H = 842;
    private static final int M = 46;         // حاشیه
    private static final int RIGHT = PAGE_W - M;

    private final PdfDocument doc = new PdfDocument();
    private PdfDocument.Page curPage;
    private Canvas cv;
    private int pageNo = 0, y = 0;
    private Paint fill, stroke, txt;

    private Typeface fBold, fReg, fMed;

    public PdfKit() {
        fill = new Paint();
        stroke = new Paint();
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1);
        txt = new Paint();
        fBold = App.i().fontBold();
        fMed = App.i().fontMed();
        fReg = App.i().fontReg();
    }

    private void newPage() {
        if (curPage != null) doc.finishPage(curPage);
        curPage = doc.startPage(new PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, ++pageNo).create());
        cv = curPage.getCanvas();
        y = M;
    }

    private void ensure(int need) { if (cv == null || y + need > PAGE_H - M) newPage(); }

    private void finish() {
        if (curPage != null) doc.finishPage(curPage);
        curPage = null;
    }

    private void drawTextR(String s, float xRight, float size, int color, Typeface f) {
        txt.setTextSize(size);
        txt.setColor(color);
        txt.setTypeface(f);
        txt.setTextAlign(Paint.Align.RIGHT);
        cv.drawText(s, xRight, y, txt);
    }

    private void drawTextL(String s, float xLeft, float size, int color, Typeface f) {
        txt.setTextSize(size);
        txt.setColor(color);
        txt.setTypeface(f);
        txt.setTextAlign(Paint.Align.LEFT);
        cv.drawText(s, xLeft, y, txt);
    }

    private void line(float x1, float y1, float x2, float y2, int color) {
        stroke.setColor(color);
        cv.drawLine(x1, y1, x2, y2, stroke);
    }

    private void box(float l, float t, float r, float b, int fillColor, int strokeColor) {
        fill.setColor(fillColor);
        cv.drawRect(l, t, r, b, fill);
        if (strokeColor != 0) { stroke.setColor(strokeColor); cv.drawRect(l, t, r, b, stroke); }
    }

    private void header(String title, String subtitle) {
        ensure(90);
        box(M, M, RIGHT, M + 64, 0xFFE0F2F1, 0);
        y = M + 26;
        drawTextR("رایادنت — " + title, RIGHT - 14, 16, 0xFF00695C, fBold);
        y = M + 50;
        drawTextR(subtitle, RIGHT - 14, 11, 0xFF3C4C56, fMed);
        y = M + 82;
    }

    private void kv(String k, String v) {
        ensure(24);
        drawTextR(k + ": ", RIGHT - 14, 12.5f, 0xFF7B8794, fMed);
        // مقدار سمت چپِ کلید
        txt.setTextSize(12.5f);
        txt.setColor(0xFF1F2933);
        txt.setTypeface(fReg);
        txt.setTextAlign(Paint.Align.RIGHT);
        float kw = txt.measureText(k + ": ");
        txt.setTextAlign(Paint.Align.RIGHT);
        cv.drawText(v, RIGHT - 14 - kw, y, txt);
        y += 20;
    }

    private void section(String s) {
        ensure(30);
        y += 8;
        drawTextR(s, RIGHT - 14, 13.5f, 0xFF00695C, fBold);
        line(M, y + 7, RIGHT, y + 7, 0xFFB2DFDB);
        y += 24;
    }

    private File save(String name) {
        finish();
        File d = dataDir();
        File f = new File(d, name);
        try {
            FileOutputStream fo = new FileOutputStream(f);
            doc.writeTo(fo);
            fo.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        doc.close();
        return f;
    }

    /** برگ سفارش — برای دندانپزشک: ارسالی به لابراتوار؛ برای لابراتوار: دریافتی */
    public static File orderSheet(M.Order o, M.Profile prof) {
        PdfKit k = new PdfKit();
        boolean dentist = "DENTIST".equals(prof.role);
        String sub = dentist
                ? "برگ سفارش ارسالی به لابراتوار: " + (o.counterparty.isEmpty() ? "—" : o.counterparty)
                : "برگ سفارش دریافتی از دندانپزشک: " + (o.counterparty.isEmpty() ? "—" : o.counterparty);
        k.header("برگ سفارش", sub);
        k.kv("شماره سفارش", Fa.digits(o.code));
        k.kv("تاریخ ثبت", Jalali.fmtLongJ(Jalali.fromEpoch(o.createdAt)));
        k.kv("مهلت تحویل", o.dueDate > 0 ? Jalali.fmtLong(o.dueDate) : "—");
        k.kv("سفارش‌دهنده", prof.clinicName.isEmpty() ? prof.fullName : prof.clinicName + " — " + prof.fullName);
        k.kv("تلفن", Fa.digits(prof.phone.isEmpty() ? "—" : prof.phone));
        k.section("مشخصات بیمار");
        k.kv("نام بیمار", o.patientName.isEmpty() ? "—" : o.patientName);
        k.kv("تلفن بیمار", o.patientPhone.isEmpty() ? "—" : Fa.digits(o.patientPhone));
        k.section("مشخصات کار");
        k.kv("نوع کار", o.workType);
        k.kv("دندان‌ها", o.teeth.isEmpty() ? "—" : Fa.digits(o.teeth));
        k.kv("کد رنگ", o.shade);
        k.kv("متریال", o.material);
        k.kv("مبلغ", Fa.toman(o.price));
        if (!o.notes.isEmpty()) {
            k.section("توضیحات");
            k.ensure(40);
            k.drawTextL(wrap(o.notes, 70).get(0), M + 14, 12.5f, 0xFF1F2933, k.fReg);
            k.y += 18;
            java.util.List<String> lines = wrap(o.notes, 70);
            for (int i = 1; i < lines.size(); i++) {
                k.ensure(24);
                k.drawTextL(lines.get(i), M + 14, 12.5f, 0xFF1F2933, k.fReg);
                k.y += 18;
            }
        }
        k.ensure(70);
        k.y = PdfKit.PAGE_H - 150;
        k.line(k.RIGHT - 190, k.y, k.RIGHT, k.y, 0xFF9AA5B1);
        k.y += 16;
        k.drawTextR("امضای سفارش‌دهنده", k.RIGHT - 14, 11, 0xFF7B8794, k.fMed);
        k.line(k.M, k.y - 6, k.M + 170, k.y - 6, 0xFF9AA5B1);
        k.drawTextL("امضای لابراتوار", k.M + 14, 11, 0xFF7B8794, k.fMed);
        k.y = PdfKit.PAGE_H - 60;
        k.drawTextL("ساخته‌شده با اپ رایادنت — کاملاً آفلاین", k.M + 14, 9, 0xFF9AA5B1, k.fReg);
        return k.save(o.code + "-order.pdf");
    }

    /** فاکتور سفارش */
    public static File invoice(M.Order o, M.Profile prof) {
        PdfKit k = new PdfKit();
        k.header("فاکتور", "فاکتور کار " + Fa.digits(o.code) + " — بیمار: " + (o.patientName.isEmpty() ? "—" : o.patientName));
        k.kv("تاریخ صدور", Jalali.fmtLongJ(Jalali.today()));
        k.kv("صادرکننده", prof.clinicName.isEmpty() ? prof.fullName : prof.clinicName);
        k.kv("مهلت تحویل", o.dueDate > 0 ? Jalali.fmtLong(o.dueDate) : "—");
        k.section("ریز کار");
        k.y += 4;
        int t = k.y;
        k.box(k.M, t, k.RIGHT, t + 30, 0xFFE0F2F1, 0xFFB2DFDB);
        k.y = t + 20;
        k.drawTextR("شرح", k.RIGHT - 14, 12, 0xFF00695C, k.fBold);
        k.drawTextL("مبلغ (تومان)", k.M + 14, 12, 0xFF00695C, k.fBold);
        k.y = t + 30;
        int rowT = k.y;
        k.ensure(28);
        k.box(k.M, rowT, k.RIGHT, rowT + 26, 0xFFFFFFFF, 0xFFD5DEE4);
        k.y = rowT + 18;
        k.drawTextR(o.workType + (o.teeth.isEmpty() ? "" : " — دندان " + Fa.digits(o.teeth)) + (o.shade.isEmpty() ? "" : " — رنگ " + o.shade), k.RIGHT - 14, 11.5f, 0xFF1F2933, k.fReg);
        k.drawTextL(Fa.money(o.price), k.M + 14, 11.5f, 0xFF1F2933, k.fReg);
        k.y = rowT + 40;
        k.section("پرداخت‌ها");
        if (o.paidSum == 0) {
            k.ensure(22);
            k.drawTextL("پرداختی ثبت نشده است", k.M + 14, 11.5f, 0xFF7B8794, k.fReg);
            k.y += 20;
        } else {
            for (M.Payment p : App.db().payments(o.id)) {
                k.ensure(24);
                k.y += 2;
                k.drawTextR(Jalali.fmtLong(p.paidAt), k.RIGHT - 14, 11.5f, 0xFF1F2933, k.fReg);
                k.drawTextL(Fa.money(p.amount) + (p.note.isEmpty() ? "" : " — " + p.note), k.M + 14, 11.5f, 0xFF1F2933, k.fReg);
                k.y += 20;
            }
        }
        k.section("جمع‌بندی");
        k.kv("مبلغ کل", Fa.toman(o.price));
        k.kv("پرداخت‌شده", Fa.toman(o.paidSum));
        k.kv("مانده", Fa.toman(o.remaining()));
        k.ensure(70);
        k.y = PdfKit.PAGE_H - 110;
        k.drawTextR("مهر و امضا", k.RIGHT - 14, 11, 0xFF7B8794, k.fMed);
        k.line(k.RIGHT - 190, k.y + 6, k.RIGHT, k.y + 6, 0xFF9AA5B1);
        k.y = PdfKit.PAGE_H - 60;
        k.drawTextL("ساخته‌شده با اپ رایادنت — کاملاً آفلاین", k.M + 14, 9, 0xFF9AA5B1, k.fReg);
        return k.save(o.code + "-invoice.pdf");
    }

    private static java.util.List<String> wrap(String s, int maxChars) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String part : s.split("\n")) {
            String cur = "";
            for (String w : part.split(" ")) {
                if ((cur + " " + w).trim().length() > maxChars) { out.add(cur.trim()); cur = w; }
                else cur = (cur + " " + w).trim();
            }
            if (!cur.isEmpty()) out.add(cur);
            if (out.isEmpty()) out.add("");
        }
        return out;
    }
}
