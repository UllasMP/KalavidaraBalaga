package com.kalavidara;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private FirebaseRepository firebaseRepository;
    private TextInputEditText etUsername;
    private TextInputEditText etAddress;
    private TextInputEditText etPhone;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        firebaseRepository = new FirebaseRepository();
        setupToolbar();

        etUsername = findViewById(R.id.etUsername);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        MaterialButton btnSignup = findViewById(R.id.btnCreateAccount);
        btnSignup.setOnClickListener(v -> handleSignup());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void handleSignup() {
        String username = getValue(etUsername);
        String address = getValue(etAddress);
        String phone = getValue(etPhone);
        String email = getValue(etEmail);
        String password = getValue(etPassword);

        if (username.isEmpty()) {
            etUsername.setError("Enter username");
            etUsername.requestFocus();
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Enter address");
            etAddress.requestFocus();
            return;
        }
        if (phone.length() != 10) {
            etPhone.setError("Enter a valid 10-digit phone number");
            etPhone.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        FirebaseRepository.UserProfile profile =
                new FirebaseRepository.UserProfile(username, address, phone, email);

        firebaseRepository.registerUser(email, password, profile, new FirebaseRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(SignupActivity.this, "Signup successful", Toast.LENGTH_LONG).show();
                startActivity(new Intent(SignupActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SignupActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getValue(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
