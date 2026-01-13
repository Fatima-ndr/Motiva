package com.example.motivapp.Activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.motivapp.Helpers.LocaleHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.Helpers.SQLiteAuthHelper;
import com.example.motivapp.R;

public class MainActivity extends AppCompatActivity {

    private Button btnLogin, btnSignup;
    private PreferenceHelper preferenceHelper;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocaleForce(newBase, "en"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        preferenceHelper = new PreferenceHelper(this);
        
        if (preferenceHelper.isLoggedIn()) {
            showDashboard();
        } else {
            showLanding();
        }
    }

    private void showLanding() {
        setContentView(R.layout.activity_main);

        btnLogin = findViewById(R.id.btn_login);
        btnSignup = findViewById(R.id.btn_signup);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
    }

    private void showDashboard() {
        Intent intent = new Intent(MainActivity.this, com.motiva.ui.DashboardActivity.class);
        startActivity(intent);
        finish();
    }
}
