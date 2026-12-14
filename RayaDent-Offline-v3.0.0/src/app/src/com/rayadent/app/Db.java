package com.rayadent.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** دیتابیس محلی — تک‌فایل SQLite روی دستگاه؛ هیچ شبکه‌ای در کار نیست */
public class Db extends SQLiteOpenHelper {
    /* نام متمایز تا با دیتابیس اپ قدیمی (fix12) تداخل نکند */
    private static final String NAME = "rayadent_offline.db";
    private static final int VER = 1;

    public Db(Context c) { super(c, NAME, null, VER); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE profile(id INTEGER PRIMARY KEY CHECK(id=1), role TEXT, fullName TEXT, clinicName TEXT, city TEXT, phone TEXT, specialty TEXT, createdAt INTEGER)");
        db.execSQL("CREATE TABLE patients(id INTEGER PRIMARY KEY AUTOINCREMENT, fullName TEXT, phone TEXT, notes TEXT, createdAt INTEGER)");
        db.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT, direction TEXT, patientName TEXT, patientPhone TEXT, counterparty TEXT, workType TEXT, teeth TEXT, shade TEXT, material TEXT, dueDate INTEGER, price INTEGER, status TEXT, notes TEXT, createdAt INTEGER, updatedAt INTEGER)");
        db.execSQL("CREATE TABLE order_events(id INTEGER PRIMARY KEY AUTOINCREMENT, orderId INTEGER, status TEXT, note TEXT, at INTEGER)");
        db.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, orderId INTEGER, amount INTEGER, note TEXT, paidAt INTEGER)");
        db.execSQL("CREATE INDEX idx_events_order ON order_events(orderId)");
        db.execSQL("CREATE INDEX idx_pay_order ON payments(orderId)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int o, int n) { /* v1 */ }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        /* اگر نسخهٔ قدیمی‌تر — پاک و بازسازی (فقط برای مقاوم‌سازی) */
        reset(db);
    }

    private void reset(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS profile");
        db.execSQL("DROP TABLE IF EXISTS patients");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS order_events");
        db.execSQL("DROP TABLE IF EXISTS payments");
        onCreate(db);
    }

    /* ---------------- پروفایل ---------------- */
    public void saveProfile(M.Profile p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", 1);
        cv.put("role", p.role);
        cv.put("fullName", p.fullName);
        cv.put("clinicName", p.clinicName);
        cv.put("city", p.city);
        cv.put("phone", p.phone);
        cv.put("specialty", p.specialty);
        cv.put("createdAt", p.createdAt);
        db.insertWithOnConflict("profile", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public M.Profile getProfile() {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM profile WHERE id=1", null);
        M.Profile p = null;
        if (c.moveToFirst()) {
            p = new M.Profile();
            p.role = c.getString(c.getColumnIndexOrThrow("role"));
            p.fullName = c.getString(c.getColumnIndexOrThrow("fullName"));
            p.clinicName = c.getString(c.getColumnIndexOrThrow("clinicName"));
            p.city = c.getString(c.getColumnIndexOrThrow("city"));
            p.phone = c.getString(c.getColumnIndexOrThrow("phone"));
            p.specialty = c.getString(c.getColumnIndexOrThrow("specialty"));
            p.createdAt = c.getLong(c.getColumnIndexOrThrow("createdAt"));
        }
        c.close();
        return p;
    }

    /* ---------------- سفارش‌ها ---------------- */
    private M.Order rowToOrder(Cursor c) {
        M.Order o = new M.Order();
        o.id = c.getLong(c.getColumnIndexOrThrow("id"));
        o.code = c.getString(c.getColumnIndexOrThrow("code"));
        o.direction = c.getString(c.getColumnIndexOrThrow("direction"));
        o.patientName = c.getString(c.getColumnIndexOrThrow("patientName"));
        o.patientPhone = c.getString(c.getColumnIndexOrThrow("patientPhone"));
        o.counterparty = c.getString(c.getColumnIndexOrThrow("counterparty"));
        o.workType = c.getString(c.getColumnIndexOrThrow("workType"));
        o.teeth = c.getString(c.getColumnIndexOrThrow("teeth"));
        o.shade = c.getString(c.getColumnIndexOrThrow("shade"));
        o.material = c.getString(c.getColumnIndexOrThrow("material"));
        o.dueDate = c.getLong(c.getColumnIndexOrThrow("dueDate"));
        o.price = c.getLong(c.getColumnIndexOrThrow("price"));
        o.status = c.getString(c.getColumnIndexOrThrow("status"));
        o.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        o.createdAt = c.getLong(c.getColumnIndexOrThrow("createdAt"));
        o.updatedAt = c.getLong(c.getColumnIndexOrThrow("updatedAt"));
        return o;
    }

    private static final String[] ORD_COLS = {
        "id", "code", "direction", "patientName", "patientPhone", "counterparty", "workType",
        "teeth", "shade", "material", "dueDate", "price", "status", "notes", "createdAt", "updatedAt"
    };

    public long insertOrder(M.Order o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        fillOrder(cv, o);
        long id = db.insert("orders", null, cv);
        db.execSQL("INSERT INTO order_events(orderId,status,note,at) VALUES(?,?,?,?)",
                new Object[]{id, o.status, "ثبت سفارش", o.createdAt});
        return id;
    }

    public void updateOrder(M.Order o) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        fillOrder(cv, o);
        db.update("orders", cv, "id=?", new String[]{String.valueOf(o.id)});
    }

    private void fillOrder(ContentValues cv, M.Order o) {
        cv.put("code", o.code);
        cv.put("direction", o.direction);
        cv.put("patientName", o.patientName);
        cv.put("patientPhone", o.patientPhone);
        cv.put("counterparty", o.counterparty);
        cv.put("workType", o.workType);
        cv.put("teeth", o.teeth);
        cv.put("shade", o.shade);
        cv.put("material", o.material);
        cv.put("dueDate", o.dueDate);
        cv.put("price", o.price);
        cv.put("status", o.status);
        cv.put("notes", o.notes);
        cv.put("createdAt", o.createdAt);
        cv.put("updatedAt", o.updatedAt);
    }

    public M.Order getOrder(long id) {
        Cursor c = getReadableDatabase().query("orders", ORD_COLS, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        M.Order o = null;
        if (c.moveToFirst()) {
            o = rowToOrder(c);
            o.paidSum = paidSum(id);
        }
        c.close();
        return o;
    }

    /** فیلتر: q متن جست‌وجو (کد/بیمار/طرف معامله)، status: "" یا id وضعیت */
    public List<M.Order> listOrders(String q, String status) {
        StringBuilder sel = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            sel.append(" AND (patientName LIKE ? OR code LIKE ? OR counterparty LIKE ?)");
            String like = "%" + q.trim() + "%";
            args.add(like); args.add(like); args.add(like);
        }
        if (status != null && !status.isEmpty() && !"ALL".equals(status)) {
            sel.append(" AND status=?");
            args.add(status);
        }
        Cursor c = getReadableDatabase().query("orders", ORD_COLS, sel.toString(),
                args.toArray(new String[0]), null, null, "updatedAt DESC");
        List<M.Order> out = new ArrayList<>();
        while (c.moveToNext()) {
            M.Order o = rowToOrder(c);
            o.paidSum = paidSum(o.id);
            out.add(o);
        }
        c.close();
        return out;
    }

    public int countByStatus(String status) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM orders WHERE status=?",
                new String[]{status});
        int n = 0;
        if (c.moveToFirst()) n = c.getInt(0);
        c.close();
        return n;
    }

    public void setStatus(long orderId, String status, String note) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        db.execSQL("UPDATE orders SET status=?, updatedAt=? WHERE id=?", new Object[]{status, now, orderId});
        db.execSQL("INSERT INTO order_events(orderId,status,note,at) VALUES(?,?,?,?)",
                new Object[]{orderId, status, note, now});
    }

    public void deleteOrder(long orderId) {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM order_events WHERE orderId=?", new Object[]{orderId});
        db.execSQL("DELETE FROM payments WHERE orderId=?", new Object[]{orderId});
        db.execSQL("DELETE FROM orders WHERE id=?", new Object[]{orderId});
    }

    /* ---------------- رویدادها ---------------- */
    public List<M.OrderEvent> events(long orderId) {
        Cursor c = getReadableDatabase().query("order_events", new String[]{"id", "orderId", "status", "note", "at"},
                "orderId=?", new String[]{String.valueOf(orderId)}, null, null, "at ASC");
        List<M.OrderEvent> out = new ArrayList<>();
        while (c.moveToNext()) {
            M.OrderEvent e = new M.OrderEvent();
            e.id = c.getLong(0); e.orderId = c.getLong(1); e.status = c.getString(2); e.note = c.getString(3); e.at = c.getLong(4);
            out.add(e);
        }
        c.close();
        return out;
    }

    /* ---------------- پرداخت‌ها ---------------- */
    public long addPayment(long orderId, long amount, String note) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        ContentValues cv = new ContentValues();
        cv.put("orderId", orderId);
        cv.put("amount", amount);
        cv.put("note", note == null ? "" : note);
        cv.put("paidAt", now);
        long id = db.insert("payments", null, cv);
        db.execSQL("UPDATE orders SET updatedAt=? WHERE id=?", new Object[]{now, orderId});
        return id;
    }

    public void deletePayment(long paymentId) {
        getWritableDatabase().execSQL("DELETE FROM payments WHERE id=?", new Object[]{paymentId});
    }

    public List<M.Payment> payments(long orderId) {
        Cursor c = getReadableDatabase().query("payments", new String[]{"id", "orderId", "amount", "note", "paidAt"},
                "orderId=?", new String[]{String.valueOf(orderId)}, null, null, "paidAt ASC");
        List<M.Payment> out = new ArrayList<>();
        while (c.moveToNext()) {
            M.Payment p = new M.Payment();
            p.id = c.getLong(0); p.orderId = c.getLong(1); p.amount = c.getLong(2); p.note = c.getString(3); p.paidAt = c.getLong(4);
            out.add(p);
        }
        c.close();
        return out;
    }

    public long paidSum(long orderId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM payments WHERE orderId=?",
                new String[]{String.valueOf(orderId)});
        long s = 0;
        if (c.moveToFirst()) s = c.getLong(0);
        c.close();
        return s;
    }

    /** کل مطالبات: مجموع قیمت سفارش‌های غیرلغو‌شده منهای مجموع پرداخت‌ها */
    public long unpaidTotal() {
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT (SELECT COALESCE(SUM(price),0) FROM orders WHERE status!='CANCELED') - (SELECT COALESCE(SUM(amount),0) FROM payments)", null);
        long s = 0;
        if (c.moveToFirst()) s = c.getLong(0);
        c.close();
        return Math.max(0, s);
    }

    /** درآمد (مجموع پرداخت‌ها) در ماه جلالی مشخص (شکل 1405/09) */
    public long incomeInMonth(String monthKey) {
        long from = Jalali.toEpoch(Integer.parseInt(monthKey.substring(0, 4)),
                Integer.parseInt(monthKey.substring(5, 7)), 1);
        int jy = Integer.parseInt(monthKey.substring(0, 4));
        int jm = Integer.parseInt(monthKey.substring(5, 7));
        long to = Jalali.addDays(from, Jalali.monthLen(jy, jm));
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM payments WHERE paidAt>=? AND paidAt<?",
                new String[]{String.valueOf(from), String.valueOf(to)});
        long s = 0;
        if (c.moveToFirst()) s = c.getLong(0);
        c.close();
        return s;
    }

    /* ---------------- بیماران ---------------- */
    public long insertPatient(M.Patient p) {
        ContentValues cv = new ContentValues();
        cv.put("fullName", p.fullName);
        cv.put("phone", p.phone);
        cv.put("notes", p.notes);
        cv.put("createdAt", p.createdAt);
        return getWritableDatabase().insert("patients", null, cv);
    }

    public void updatePatient(M.Patient p) {
        ContentValues cv = new ContentValues();
        cv.put("fullName", p.fullName);
        cv.put("phone", p.phone);
        cv.put("notes", p.notes);
        getWritableDatabase().update("patients", cv, "id=?", new String[]{String.valueOf(p.id)});
    }

    public void deletePatient(long id) {
        getWritableDatabase().execSQL("DELETE FROM patients WHERE id=?", new Object[]{id});
    }

    public List<M.Patient> listPatients(String q) {
        String sel = "1=1";
        String[] args = null;
        if (q != null && !q.trim().isEmpty()) {
            sel = "fullName LIKE ? OR phone LIKE ?";
            args = new String[]{"%" + q.trim() + "%", "%" + q.trim() + "%"};
        }
        Cursor c = getReadableDatabase().query("patients", new String[]{"id", "fullName", "phone", "notes", "createdAt"},
                sel, args, null, null, "fullName COLLATE NOCASE ASC");
        List<M.Patient> out = new ArrayList<>();
        while (c.moveToNext()) {
            M.Patient p = new M.Patient();
            p.id = c.getLong(0); p.fullName = c.getString(1); p.phone = c.getString(2); p.notes = c.getString(3); p.createdAt = c.getLong(4);
            out.add(p);
        }
        c.close();
        return out;
    }

    /* ---------------- پشتیبان‌گیری ---------------- */
    public JSONObject exportJson() throws Exception {
        JSONObject root = new JSONObject();
        root.put("app", "rayadent-offline");
        root.put("v", 1);
        root.put("exportedAt", System.currentTimeMillis());
        M.Profile p = getProfile();
        if (p != null) {
            JSONObject po = new JSONObject();
            po.put("role", p.role); po.put("fullName", p.fullName); po.put("clinicName", p.clinicName);
            po.put("city", p.city); po.put("phone", p.phone); po.put("specialty", p.specialty);
            po.put("createdAt", p.createdAt);
            root.put("profile", po);
        }
        JSONArray pa = new JSONArray();
        for (M.Patient x : listPatients(null)) {
            JSONObject o = new JSONObject();
            o.put("fullName", x.fullName); o.put("phone", x.phone); o.put("notes", x.notes); o.put("createdAt", x.createdAt);
            pa.put(o);
        }
        root.put("patients", pa);
        JSONArray oa = new JSONArray();
        for (M.Order o : listOrders(null, "ALL")) {
            JSONObject oo = new JSONObject();
            oo.put("code", o.code); oo.put("direction", o.direction); oo.put("patientName", o.patientName);
            oo.put("patientPhone", o.patientPhone); oo.put("counterparty", o.counterparty);
            oo.put("workType", o.workType); oo.put("teeth", o.teeth); oo.put("shade", o.shade);
            oo.put("material", o.material); oo.put("dueDate", o.dueDate); oo.put("price", o.price);
            oo.put("status", o.status); oo.put("notes", o.notes); oo.put("createdAt", o.createdAt);
            oo.put("updatedAt", o.updatedAt);
            JSONArray ev = new JSONArray();
            for (M.OrderEvent e : events(o.id)) {
                JSONObject eo = new JSONObject();
                eo.put("status", e.status); eo.put("note", e.note); eo.put("at", e.at);
                ev.put(eo);
            }
            oo.put("events", ev);
            JSONArray py = new JSONArray();
            for (M.Payment pay : payments(o.id)) {
                JSONObject po2 = new JSONObject();
                po2.put("amount", pay.amount); po2.put("note", pay.note); po2.put("paidAt", pay.paidAt);
                py.put(po2);
            }
            oo.put("payments", py);
            oa.put(oo);
        }
        root.put("orders", oa);
        return root;
    }

    /** بازیابی کامل — فقط وقتی root معتبر باشد */
    public void importJson(JSONObject root) throws Exception {
        if (!"rayadent-offline".equals(root.optString("app")))
            throw new IllegalArgumentException("این فایل پشتیبان رایادنت نیست");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.execSQL("DELETE FROM profile");
            db.execSQL("DELETE FROM patients");
            db.execSQL("DELETE FROM order_events");
            db.execSQL("DELETE FROM payments");
            db.execSQL("DELETE FROM orders");
            JSONObject po = root.optJSONObject("profile");
            if (po != null) {
                M.Profile p = new M.Profile();
                p.role = po.optString("role", "DENTIST");
                p.fullName = po.optString("fullName");
                p.clinicName = po.optString("clinicName");
                p.city = po.optString("city");
                p.phone = po.optString("phone");
                p.specialty = po.optString("specialty");
                p.createdAt = po.optLong("createdAt");
                saveProfile(p);
                App.p().setRole(p.role);
                App.p().setHasProfile(true);
            }
            JSONArray pa = root.optJSONArray("patients");
            if (pa != null) for (int i = 0; i < pa.length(); i++) {
                JSONObject o = pa.getJSONObject(i);
                M.Patient x = new M.Patient();
                x.fullName = o.optString("fullName");
                x.phone = o.optString("phone");
                x.notes = o.optString("notes");
                x.createdAt = o.optLong("createdAt");
                insertPatient(x);
            }
            int seq = 1001;
            JSONArray oa = root.optJSONArray("orders");
            if (oa != null) for (int i = 0; i < oa.length(); i++) {
                JSONObject o = oa.getJSONObject(i);
                M.Order x = new M.Order();
                x.code = o.optString("code");
                try { int no = Integer.parseInt(x.code.replaceAll("\\D", "")); if (no >= seq) seq = no + 1; } catch (Exception ig) {}
                x.direction = o.optString("direction", "SENT");
                x.patientName = o.optString("patientName");
                x.patientPhone = o.optString("patientPhone");
                x.counterparty = o.optString("counterparty");
                x.workType = o.optString("workType");
                x.teeth = o.optString("teeth");
                x.shade = o.optString("shade");
                x.material = o.optString("material");
                x.dueDate = o.optLong("dueDate");
                x.price = o.optLong("price");
                x.status = o.optString("status", "NEW");
                x.notes = o.optString("notes");
                x.createdAt = o.optLong("createdAt");
                x.updatedAt = o.optLong("updatedAt");
                long id = insertOrder(x);
                JSONArray ev = o.optJSONArray("events");
                if (ev != null) for (int k = 0; k < ev.length(); k++) {
                    JSONObject eo = ev.getJSONObject(k);
                    db.execSQL("INSERT INTO order_events(orderId,status,note,at) VALUES(?,?,?,?)",
                            new Object[]{id, eo.optString("status"), eo.optString("note"), eo.optLong("at")});
                }
                JSONArray py = o.optJSONArray("payments");
                if (py != null) for (int k = 0; k < py.length(); k++) {
                    JSONObject po2 = py.getJSONObject(k);
                    ContentValues cv = new ContentValues();
                    cv.put("orderId", id);
                    cv.put("amount", po2.optLong("amount"));
                    cv.put("note", po2.optString("note"));
                    cv.put("paidAt", po2.optLong("paidAt"));
                    db.insert("payments", null, cv);
                }
            }
            App.p().bumpOrderSeqTo(seq);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
