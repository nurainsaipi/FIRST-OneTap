package com.kuatkuat.first.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.User;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.home.HomeActivity;
import com.kuatkuat.first.utils.PasswordUtils;
import com.kuatkuat.first.utils.PreferenceManager;

public class LoginActivity extends BaseActivity {

    private EditText etEmail, etPassword;
    private CheckBox cbRememberDevice;
    private ImageView btnTogglePasswordVisibility;
    private View btnLoginSubmit, layoutLoginBtnContent;
    private ProgressBar progressLogin;

    private boolean isPasswordVisible = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        cbRememberDevice = findViewById(R.id.cbRememberDevice);
        btnTogglePasswordVisibility = findViewById(R.id.btnLoginTogglePasswordVisibility);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        layoutLoginBtnContent = findViewById(R.id.layoutLoginBtnContent);
        progressLogin = findViewById(R.id.progressLogin);

        cbRememberDevice.setChecked(preferenceManager.isRememberDevice());
    }

    private void setupListeners() {
        findViewById(R.id.btnLoginBack).setOnClickListener(v -> finish());

        // Password visibility toggle
        btnTogglePasswordVisibility.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnTogglePasswordVisibility.setImageResource(R.drawable.ic_visibility_off);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnTogglePasswordVisibility.setImageResource(R.drawable.ic_visibility);
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // Forgot password flow
        findViewById(R.id.tvForgotPassword).setOnClickListener(v -> showForgotPasswordDialog());

        // Sign In button
        btnLoginSubmit.setOnClickListener(v -> performLogin());

        // Biometric login action
        findViewById(R.id.btnBiometricLogin).setOnClickListener(v -> showBiometricNotConfiguredDialog());

        // Register link
        findViewById(R.id.layoutLoginRegisterLink).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || !PasswordUtils.isValidEmail(email)) {
            etEmail.setError("Valid email address is required");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        setLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        preferenceManager.setRememberDevice(cbRememberDevice.isChecked());
                        preferenceManager.setOnboardingCompleted(true);

                        String defaultCitizenId = User.generateCitizenCode(firebaseUser.getUid());
                        if (!defaultCitizenId.isEmpty()) {
                            preferenceManager.setCitizenId(defaultCitizenId);
                        }

                        if (firebaseUser.getDisplayName() != null && !firebaseUser.getDisplayName().isEmpty()) {
                            preferenceManager.setCachedUserName(firebaseUser.getDisplayName());
                        }

                        // Also fetch Firestore user profile in background
                        db.collection("users").document(firebaseUser.getUid())
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot != null && documentSnapshot.exists()) {
                                        String citizenCode = documentSnapshot.getString("citizenCode");
                                        if (citizenCode != null && !citizenCode.isEmpty() && !"FR-CIT-88219".equals(citizenCode)) {
                                            preferenceManager.setCitizenId(citizenCode);
                                        } else {
                                            preferenceManager.setCitizenId(User.generateCitizenCode(firebaseUser.getUid()));
                                        }

                                        String fullName = documentSnapshot.getString("fullName");
                                        if (fullName != null && !fullName.isEmpty()) {
                                            preferenceManager.setCachedUserName(fullName);
                                        }
                                        String emailStr = documentSnapshot.getString("email");
                                        if (emailStr != null && !emailStr.isEmpty()) {
                                            preferenceManager.setCachedUserEmail(emailStr);
                                        }
                                        String phoneStr = documentSnapshot.getString("phoneNumber");
                                        String countryCode = documentSnapshot.getString("countryCode");
                                        if (phoneStr != null && !phoneStr.isEmpty()) {
                                            preferenceManager.setCachedUserPhone((countryCode != null ? countryCode + " " : "") + phoneStr);
                                        }
                                        String addressStr = documentSnapshot.getString("homeAddress");
                                        if (addressStr != null && !addressStr.isEmpty()) {
                                            preferenceManager.setCachedUserAddress(addressStr);
                                        }
                                        String bloodStr = documentSnapshot.getString("bloodType");
                                        if (bloodStr != null && !bloodStr.isEmpty()) {
                                            preferenceManager.setBloodType(bloodStr);
                                        }
                                    }
                                });

                        setLoading(false);
                        Toast.makeText(LoginActivity.this, "Signed in successfully", Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    } else {
                        setLoading(false);
                        Toast.makeText(LoginActivity.this, "Sign in failed", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(LoginActivity.this, "Authentication Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showForgotPasswordDialog() {
        final EditText input = new EditText(this);
        input.setHint("Enter your registered email");
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        String currentEmail = etEmail.getText().toString().trim();
        if (!currentEmail.isEmpty()) {
            input.setText(currentEmail);
        }

        new AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("A secure password reset link will be sent to your email address.")
                .setView(input)
                .setPositiveButton("Send Reset Link", (dialog, which) -> {
                    String resetEmail = input.getText().toString().trim();
                    if (resetEmail.isEmpty() || !PasswordUtils.isValidEmail(resetEmail)) {
                        Toast.makeText(LoginActivity.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    mAuth.sendPasswordResetEmail(resetEmail)
                            .addOnSuccessListener(aVoid -> Toast.makeText(LoginActivity.this, "Reset email sent to " + resetEmail, Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBiometricNotConfiguredDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Biometric Authentication")
                .setMessage("Biometric hardware authentication has not been provisioned for this account yet. Please authenticate using your registered Email Address and Password.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void setLoading(boolean loading) {
        btnLoginSubmit.setEnabled(!loading);
        if (loading) {
            layoutLoginBtnContent.setVisibility(View.GONE);
            progressLogin.setVisibility(View.VISIBLE);
        } else {
            layoutLoginBtnContent.setVisibility(View.VISIBLE);
            progressLogin.setVisibility(View.GONE);
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
