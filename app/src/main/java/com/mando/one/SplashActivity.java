
package com.mando.one;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

public class SplashActivity extends Activity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable openHome = () -> {
        startActivity(new Intent(
                SplashActivity.this,
                MainActivity.class
        ));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(
                android.graphics.Color.rgb(9, 16, 34)
        );

        getWindow().setNavigationBarColor(
                android.graphics.Color.rgb(9, 16, 34)
        );

        setContentView(R.layout.activity_splash);

        handler.postDelayed(openHome, 1800);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openHome);
        super.onDestroy();
    }
}
