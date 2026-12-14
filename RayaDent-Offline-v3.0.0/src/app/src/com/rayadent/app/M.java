package com.rayadent.app;

/** مدل‌های داده */
public class M {

    public static class Profile {
        public String role = "DENTIST";       // DENTIST | LAB
        public String fullName = "", clinicName = "", city = "", phone = "", specialty = "";
        public long createdAt;
    }

    public static class Patient {
        public long id;
        public String fullName = "", phone = "", notes = "";
        public long createdAt;
    }

    public static class Order {
        public long id;
        public String code = "";              // ORD-1001
        public String direction = "SENT";     // DENTIST: SENT | LAB: RECEIVED
        public String patientName = "", patientPhone = "";
        public String counterparty = "";      // نام لابراتوار (برای دندانپزشک) یا دندانپزشک (برای لابراتوار)
        public String workType = "", teeth = "", shade = "", material = "";
        public long dueDate;                  // epoch — آغاز روز
        public long price;
        public String status = "NEW";         // NEW | IN_PROGRESS | READY | DELIVERED | CANCELED
        public String notes = "";
        public long createdAt, updatedAt;

        public long paidSum;                  // محاسبه‌شده هنگام خواندن
        public long remaining() { return Math.max(0, price - paidSum); }
    }

    public static class OrderEvent {
        public long id, orderId, at;
        public String status = "", note = "";
    }

    public static class Payment {
        public long id, orderId, paidAt;
        public long amount;
        public String note = "";
    }

    /* --- برچسب‌های فارسی --- */
    public static final String[] ST_IDS = {"NEW", "IN_PROGRESS", "READY", "DELIVERED", "CANCELED"};
    public static final String[] ST_FA = {"ثبت‌شده", "در حال ساخت", "آماده", "تحویل شده", "لغو شده"};

    public static int statusIndex(String id) {
        for (int i = 0; i < ST_IDS.length; i++) if (ST_IDS[i].equals(id)) return i;
        return 0;
    }

    public static String statusFa(String id) { return ST_FA[statusIndex(id)]; }

    public static final String[] WORK_TYPES = {
        "روکش PFM", "روکش زیرکونیا", "روکش سرامیکی", "بریج", "دنچر کامل", "دنچر پارسیال",
        "ایمپلنت", "ارتودنسی", "اینله/اونله", "ونیر", "نگین‌کاری", "سایر"
    };

    public static final String[] SHADES = {
        "A1", "A2", "A3", "A3.5", "A4", "B1", "B2", "B3", "B4", "C1", "C2", "C3", "C4", "D2", "D3", "D4", "BL"
    };

    public static final String[] MATERIALS = {
        "زیرکونیا", "لایت‌فلد", "مبس", "گلد", "NA", "فلز-سرامیک", "آکریل", "فلکسیل"
    };

    public static final String[] SPECIALTIES = {
        "عمومی", "ترمیمی و زیبایی", "ثابت", "متحرک", "ایمپلنت", "ارتودنسی", "اطفال", "پریودانتیکس", "اندودنتیکس"
    };

    public static final String[] CITIES = {
        "یزد", "تهران", "مشهد", "اصفهان", "شیراز", "تبریز", "کرج", "اهواز", "قم", "کرمان", "رفسنجان",
        "اردکان", "میبد", "اردبیل", "بندرعباس", "زاهدان", "همدان", "کرمانشاه", "اراک", "قزوین", "سایر"
    };
}
