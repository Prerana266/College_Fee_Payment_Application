package com.example.collegefeepaymentapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        emailEditText = findViewById(R.id.email_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);
        loginButton = findViewById(R.id.login_button);
        registerTextView = findViewById(R.id.register_text_view);

        databaseHelper = new DatabaseHelper(this);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    showCustomToast(getString(R.string.please_fill_all_fields), false, false);
                } else if (databaseHelper.checkUser(email, password)) {
                    long userId = databaseHelper.getUserId(email); // Get the user ID
                    if (userId != -1L) {
                        showCustomToast(getString(R.string.login_successful), true, false);
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("USER_ID", userId); // Pass user ID to MainActivity
                        startActivity(intent);
                        finish(); // Close LoginActivity
                    } else {
                        // This case should ideally not happen if checkUser returns true
                        showCustomToast("Error: User ID not found after successful login.", false, true);
                    }
                } else {
                    showCustomToast(getString(R.string.invalid_credentials), false, true);
                }
            }
        });

        registerTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void showCustomToast(String message, boolean isSuccess, boolean isError) {
        LayoutInflater inflater = getLayoutInflater();
        View layout;
        ImageView icon;
        TextView text;

        if (isSuccess) {
            layout = inflater.inflate(R.layout.custom_toast_success, null);
            icon = layout.findViewById(R.id.toast_icon_success);
            text = layout.findViewById(R.id.toast_text_success);
            icon.setImageResource(R.drawable.ic_info);
        } else if (isError) {
            layout = inflater.inflate(R.layout.custom_toast_error, null);
            icon = layout.findViewById(R.id.toast_icon_error);
            text = layout.findViewById(R.id.toast_text_error);
            icon.setImageResource(R.drawable.ic_info);
        } else { // Default to a neutral/cancelled style if neither success nor error
            layout = inflater.inflate(R.layout.custom_toast_cancelled, null);
            icon = layout.findViewById(R.id.toast_icon_cancelled);
            text = layout.findViewById(R.id.toast_text_cancelled);
            icon.setImageResource(R.mipmap.ic_launcher_round);
        }

        text.setText(message);

        Toast toast = new Toast(getApplicationContext());
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 100);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }
}
