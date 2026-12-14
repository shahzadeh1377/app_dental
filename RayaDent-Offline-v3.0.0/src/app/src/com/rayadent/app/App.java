package com.rayadent.app;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.graphics.Typeface;

/** App singleton — دسترسی سراسری به دیتابیس و تنظیمات و فونت‌ها */
public class App extends Application {
    private static App inst;
    private Db db;
    private Prefs prefs;
    private Typeface fReg, fMed, fBold;
    /** شمارندهٔ activityهای باز — وقتی صفر شود اپ در پس‌زمینه است و قفل دوباره فعال می‌شود */
    public int openActivities = 0;
    public boolean unlockedNow = false;

    @Override public void onCreate() {
        super.onCreate();
        inst = this;
        db = new Db(this);
        prefs = new Prefs(this);
        try { fReg = Typeface.createFromAsset(getAssets(), "fonts/vazirmatn_regular.ttf"); } catch (Exception e) { fReg = null; }
        try { fMed = Typeface.createFromAsset(getAssets(), "fonts/vazirmatn_medium.ttf"); } catch (Exception e) { fMed = fReg; }
        try { fBold = Typeface.createFromAsset(getAssets(), "fonts/vazirmatn_bold.ttf"); } catch (Exception e) { fBold = fMed; }
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override public void onActivityStarted(Activity a) { openActivities++; }
            @Override public void onActivityStopped(Activity a) { openActivities--; if (openActivities <= 0) unlockedNow = false; }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityResumed(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    public static App i() { return inst; }
    public static Db db() { return inst.db; }
    public static Prefs p() { return inst.prefs; }
    public Typeface fontReg() { return fReg != null ? fReg : Typeface.DEFAULT; }
    public Typeface fontMed() { return fMed != null ? fMed : Typeface.DEFAULT; }
    public Typeface fontBold() { return fBold != null ? fBold : Typeface.DEFAULT; }
}
