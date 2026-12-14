package com.rayadent.app;

import android.content.Context;
import android.content.SharedPreferences;

/** پوشش SharedPreferences */
public class Prefs {
    private final SharedPreferences sp;

    public Prefs(Context c) { sp = c.getSharedPreferences("rayadent_offline", Context.MODE_PRIVATE); }

    public boolean hasProfile() { return sp.getBoolean("hasProfile", false); }
    public void setHasProfile(boolean v) { sp.edit().putBoolean("hasProfile", v).apply(); }

    public String role() { return sp.getString("role", "DENTIST"); }
    public void setRole(String r) { sp.edit().putString("role", r).apply(); }

    public boolean lockEnabled() { return sp.getBoolean("lockEnabled", false); }
    public void setLockEnabled(boolean v) { sp.edit().putBoolean("lockEnabled", v).apply(); }

    public String pinHash() { return sp.getString("pinHash", ""); }
    public void setPinHash(String h) { sp.edit().putString("pinHash", h).apply(); }

    public boolean bioEnabled() { return sp.getBoolean("bioEnabled", false); }
    public void setBioEnabled(boolean v) { sp.edit().putBoolean("bioEnabled", v).apply(); }

    public String orderPrefix() { return sp.getString("orderPrefix", "ORD"); }
    public void setOrderPrefix(String v) { sp.edit().putString("orderPrefix", v).apply(); }

    public int nextOrderNo() { return sp.getInt("orderSeq", 1001); }
    public void bumpOrderNo() { sp.edit().putInt("orderSeq", sp.getInt("orderSeq", 1001) + 1).apply(); }
    public void bumpOrderSeqTo(int v) { if (v > sp.getInt("orderSeq", 1001)) sp.edit().putInt("orderSeq", v).apply(); }
}
