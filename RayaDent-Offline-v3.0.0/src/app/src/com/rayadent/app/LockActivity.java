package com.rayadent.app;

import android.app.Activity;
import android.hardware.fingerprint.FingerprintManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import static android.widget.LinearLayout.LayoutParams;
import static com.rayadent.app.Ui.dp;

/** صفحهٔ قفل — رمز عددی یا اثر انگشت */
public class LockActivity extends Activity {
    private TextView[] banner = new TextView[1];
    private LinearLayout body;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        ScrollView sc = Ui.scrollBody(this);
        LinearLayout page = Ui.pageCol(this, 20);
        page.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

        TextView logo = Ui.text(this, "🔒", 30, Ui.PRIMARY, null, false);
        page.addView(logo, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Ui.setMargins(logo, 0, dp(this, 40), 0, dp(this, 8));

        page.addView(Ui.title(this, "اپ قفل است"));
        TextView sub = Ui.text(this, "برای ورود رمز را وارد کنید", 14, Ui.TEXT_SUB, null, false);
        page.addView(sub);
        Ui.setMargins(sub, 0, dp(this, 6), 0, dp(this, 20));

        body = Ui.vCol(this);
        page.addView(body, new LayoutParams(LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sc.addView(page);
        setContentView(sc);
        buildPin();
        buildBio();
    }

    private void buildPin() {
        final EditText pin = Ui.input(this, "رمز (۴ رقم یا بیشتر)", "", InputTypeNum());
        body.addView(pin, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 52)));
        LinearLayout row = Ui.row(this);
        TextView err = Ui.text(this, "", 13, Ui.DANGER, null, false);
        banner[0] = err;
        Button ok = Ui.button(this, "ورود", Ui.PRIMARY, 0xFFFFFFFF, false);
        ok.setOnClickListener(v -> {
            String s = Fa.toLatinDigits(pin.getText().toString()).trim();
            if (Lock.sha256(s).equals(App.p().pinHash())) {
                Lock.unlock();
                finish();
            } else {
                Ui.clearBanner(banner);
                Ui.errorBanner(this, body, banner, "رمز اشتباه است؛ دوباره تلاش کنید.");
                pin.setText("");
            }
        });
        body.addView(ok, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 52)));
        Ui.setMargins(ok, 0, dp(this, 12), 0, 0);
    }

    private int InputTypeNum() {
        return android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private void buildBio() {
        if (!App.p().bioEnabled() || !Lock.hasFingerprintHardware(this)) return;
        TextView bio = buttonLike("با اثر انگشت باز کن");
        body.addView(bio, new LayoutParams(LayoutParams.MATCH_PARENT, dp(this, 52)));
        Ui.setMargins(bio, 0, dp(this, 10), 0, 0);
        bio.setOnClickListener(v -> startBio());
    }

    private TextView buttonLike(String s) {
        TextView t = Ui.text(this, s, 15, Ui.PRIMARY, Ui.med(), false);
        t.setGravity(android.view.Gravity.CENTER);
        t.setBackground(Ui.shape(0xFFFFFFFF, 14, Ui.PRIMARY, 1.5f, this));
        return t;
    }

    private void startBio() {
        try {
            FingerprintManager fm = Lock.getFingerprintManager(this);
            if (fm == null) return;
            fm.authenticate(null, null, 0, new FingerprintManager.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(FingerprintManager.AuthenticationResult result) {
                    Lock.unlock();
                    runOnUiThread(() -> finish());
                }
                @Override public void onAuthenticationError(int code, CharSequence err) {
                    runOnUiThread(() -> { Ui.clearBanner(banner); Ui.errorBanner(LockActivity.this, body, banner, String.valueOf(err)); });
                }
                @Override public void onAuthenticationFailed() {
                    runOnUiThread(() -> { Ui.clearBanner(banner); Ui.errorBanner(LockActivity.this, body, banner, "اثر انگشت شناسایی نشد."); });
                }
            }, null);
        } catch (Exception e) {
            Ui.clearBanner(banner);
            Ui.errorBanner(this, body, banner, "سنسور اثر انگشت در دسترس نیست.");
        }
    }

    @Override public void onBackPressed() {
        // قفل را نمی‌شود رد شد — به لانچر برمی‌گردیم
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_HOME);
        startActivity(i);
    }
}
