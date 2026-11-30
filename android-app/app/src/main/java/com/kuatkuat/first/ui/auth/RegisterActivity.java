package com.kuatkuat.first.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.User;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.home.HomeActivity;
import com.kuatkuat.first.utils.PasswordUtils;
import com.kuatkuat.first.utils.PreferenceManager;

public class RegisterActivity extends BaseActivity {

    private EditText etFullName, etEmail, etPhone, etPassword, etAddress;
    private TextView tvCountryCodeSelector, tvPasswordComplexityLabel, tvBloodType;
    private ProgressBar progressPasswordComplexity, progressRegister;
    private CheckBox cbTerms;
    private ImageView btnTogglePasswordVisibility;
    private View btnRegisterSubmit, layoutRegisterBtnContent, layoutBloodType;

    private boolean isPasswordVisible = false;
    private String selectedCountryCode = "+1";
    private String selectedBloodType = "";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etFullName = findViewById(R.id.etRegisterFullName);
        etEmail = findViewById(R.id.etRegisterEmail);
        etPhone = findViewById(R.id.etRegisterPhone);
        etPassword = findViewById(R.id.etRegisterPassword);
        etAddress = findViewById(R.id.etRegisterAddress);
        layoutBloodType = findViewById(R.id.layoutRegisterBloodType);
        tvBloodType = findViewById(R.id.tvRegisterBloodType);
        tvCountryCodeSelector = findViewById(R.id.tvCountryCodeSelector);
        tvPasswordComplexityLabel = findViewById(R.id.tvPasswordComplexityLabel);
        progressPasswordComplexity = findViewById(R.id.progressPasswordComplexity);
        progressRegister = findViewById(R.id.progressRegister);
        cbTerms = findViewById(R.id.cbRegisterTerms);
        btnTogglePasswordVisibility = findViewById(R.id.btnTogglePasswordVisibility);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        layoutRegisterBtnContent = findViewById(R.id.layoutRegisterBtnContent);
    }

    private void setupListeners() {
        findViewById(R.id.btnRegisterBack).setOnClickListener(v -> finish());
        findViewById(R.id.layoutRegisterSignInLink).setOnClickListener(v -> finish());

        // Country code selector dialog
        tvCountryCodeSelector.setOnClickListener(v -> showCountryCodeDialog());

        // Blood type selector dialog
        if (layoutBloodType != null) {
            layoutBloodType.setOnClickListener(v -> showBloodTypeDialog());
        }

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

        // Real-time password complexity calculation
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                PasswordUtils.StrengthResult result = PasswordUtils.calculateStrength(s.toString());
                tvPasswordComplexityLabel.setText(result.label);
                progressPasswordComplexity.setProgress(result.progressPercent);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnRegisterSubmit.setOnClickListener(v -> performRegistration());
    }

    private void showCountryCodeDialog() {
        String[] countryCodes = {"+1 (US / Canada)", "+44 (UK)", "+62 (Indonesia)", "+61 (Australia)", "+65 (Singapore)", "+49 (Germany)", "+33 (France)", "+81 (Japan)"};
        String[] rawCodes = {"+1", "+44", "+62", "+61", "+65", "+49", "+33", "+81"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Country Code");
        builder.setItems(countryCodes, (dialog, which) -> {
            selectedCountryCode = rawCodes[which];
            tvCountryCodeSelector.setText(selectedCountryCode + " ▾");
        });
        builder.show();
    }

    private void showBloodTypeDialog() {
        String[] bloodTypes = {"A+", "B+", "AB+", "O+", "A-", "B-", "AB-", "O-", "A", "B", "AB", "O"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Golongan Darah");
        builder.setItems(bloodTypes, (dialog, which) -> {
            selectedBloodType = bloodTypes[which];
            tvBloodType.setText(selectedBloodType);
            tvBloodType.setTextColor(getResources().getColor(R.color.text_primary));
        });
        builder.show();
    }

    private void performRegistration() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String address = etAddress != null ? etAddress.getText().toString().trim() : "";

        if (fullName.isEmpty()) {
            etFullName.setError("Full Name is required");
            etFullName.requestFocus();
            return;
        }

        if (email.isEmpty() || !PasswordUtils.isValidEmail(email)) {
            etEmail.setError("Valid email address is required");
            etEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            if (etAddress != null) {
                etAddress.setError("Alamat rumah harus diisi");
                etAddress.requestFocus();
            } else {
                Toast.makeText(this, "Alamat rumah harus diisi", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please agree to Emergency Broadcast Terms & Data Privacy Protocol", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        String uid = firebaseUser.getUid();

                        // Set Firebase User Profile Display Name
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(fullName)
                                .build();
                        firebaseUser.updateProfile(profileUpdates);

                        String finalBloodType = selectedBloodType.isEmpty() ? "-" : selectedBloodType;

                        // Save User Profile in Firestore
                        User user = new User(uid, fullName, email, phone, selectedCountryCode, "citizen", System.currentTimeMillis(), address, finalBloodType);
                        db.collection("users").document(uid)
                                .set(user.toMap())
                                .addOnSuccessListener(aVoid -> {
                                    preferenceManager.setCachedUserName(fullName);
                                    preferenceManager.setCachedUserEmail(email);
                                    preferenceManager.setCachedUserPhone(selectedCountryCode + " " + phone);
                                    preferenceManager.setCachedUserAddress(address);
                                    preferenceManager.setBloodType(finalBloodType);
                                    preferenceManager.setCitizenId(user.getCitizenCode());
                                    preferenceManager.setOnboardingCompleted(true);
                                    setLoading(false);
                                    Toast.makeText(RegisterActivity.this, "Account created successfully", Toast.LENGTH_SHORT).show();
                                    navigateToHome();
                                })
                                .addOnFailureListener(e -> {
                                    // Fallback: save to preferences locally so profile displays correctly even if Firestore write fails
                                    preferenceManager.setCachedUserName(fullName);
                                    preferenceManager.setCachedUserEmail(email);
                                    preferenceManager.setCachedUserPhone(selectedCountryCode + " " + phone);
                                    preferenceManager.setCachedUserAddress(address);
                                    preferenceManager.setBloodType(finalBloodType);
                                    preferenceManager.setCitizenId(user.getCitizenCode());
                                    preferenceManager.setOnboardingCompleted(true);
                                    setLoading(false);
                                    navigateToHome();
                                });
                    } else {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this, "Registration failed: User could not be created", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(RegisterActivity.this, "Registration Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        btnRegisterSubmit.setEnabled(!loading);
        if (loading) {
            layoutRegisterBtnContent.setVisibility(View.GONE);
            progressRegister.setVisibility(View.VISIBLE);
        } else {
            layoutRegisterBtnContent.setVisibility(View.VISIBLE);
            progressRegister.setVisibility(View.GONE);
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
