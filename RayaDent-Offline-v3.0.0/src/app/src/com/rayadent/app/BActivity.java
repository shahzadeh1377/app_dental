package com.rayadent.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

/** پایهٔ همهٔ صفحات: RTL + دروازهٔ قفل */
public abstract class BActivity extends Activity {

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    }

    @Override protected void onResume() {
        super.onResume();
        if (App.p().hasProfile() && Lock.needed()) {
            startActivity(new Intent(this, LockActivity.class));
        }
    }
}
