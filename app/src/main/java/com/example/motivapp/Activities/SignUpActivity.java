package com.example.motivapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.Helpers.SQLiteAuthHelper;
import com.example.motivapp.R;

public class SignUpActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignup;
    private SQLiteAuthHelper authHelper;
    private PreferenceHelper preferenceHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        authHelper = new SQLiteAuthHelper(this);
        preferenceHelper = new PreferenceHelper(this);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSignup = findViewById(R.id.btn_signup);

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show();
                } else {
                    if (password.equals(confirmPassword)) {
                        if (authHelper.checkEmail(email)) {
                            Toast.makeText(SignUpActivity.this, getString(R.string.user_exists), Toast.LENGTH_SHORT).show();
                        } else {
                            boolean isRegistered = authHelper.registerUser(name, email, password);
                            if (isRegistered) {
                                preferenceHelper.setLoggedIn(true);
                                preferenceHelper.setUserEmail(email);
                                Toast.makeText(SignUpActivity.this, getString(R.string.registration_success), Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(SignUpActivity.this, WelcomeActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(SignUpActivity.this, getString(R.string.registration_failed), Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        Toast.makeText(SignUpActivity.this, getString(R.string.passwords_mismatch), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
