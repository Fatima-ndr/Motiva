package com.example.motivapp.Activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(com.example.motivapp.Helpers.LocaleHelper.setLocaleForce(newBase, "en"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                PreferenceHelper preferenceHelper = new PreferenceHelper(SplashActivity.this);
                if (preferenceHelper.isLoggedIn()) {
                    // If logged in, go to Dashboard (MainActivity with logged in state)
                    // For now, we'll just go to MainActivity, logic will be handled there
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                } else {
                    // If not logged in, go to MainActivity (Landing)
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                }
                finish();
            }
        }, 2000); // 2 seconds delay
    }
}
