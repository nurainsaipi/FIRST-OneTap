package com.kuatkuat.first.ui.onboarding;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.core.view.WindowCompat;

import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.auth.LoginActivity;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.utils.PreferenceManager;

public class OnboardingActivity extends BaseActivity {

    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Edge-to-edge so illustration flows behind status bar
        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);

        setContentView(R.layout.activity_onboarding);

        preferenceManager = new PreferenceManager(this);

        View btnSkip = findViewById(R.id.btnSkipOnboarding);
        View btnContinue = findViewById(R.id.btnOnboardingContinue);
        View layoutLoginLink = findViewById(R.id.layoutOnboardingLoginLink);

        if (btnSkip != null) {
            btnSkip.setOnClickListener(v -> navigateToLogin());
        }

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                preferenceManager.setOnboardingCompleted(true);
                navigateToLogin();
            });
        }

        if (layoutLoginLink != null) {
            layoutLoginLink.setOnClickListener(v -> navigateToLogin());
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(OnboardingActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
