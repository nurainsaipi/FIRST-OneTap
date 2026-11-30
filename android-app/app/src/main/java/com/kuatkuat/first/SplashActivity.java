package com.kuatkuat.first;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kuatkuat.first.ui.auth.LoginActivity;
import com.kuatkuat.first.ui.home.HomeActivity;
import com.kuatkuat.first.ui.onboarding.OnboardingActivity;
import com.kuatkuat.first.utils.LocaleHelper;
import com.kuatkuat.first.utils.PreferenceManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2200;
    private FirebaseAuth mAuth;
    private PreferenceManager preferenceManager;

    @Override
    protected void attachBaseContext(Context newBase) {
        PreferenceManager pm = new PreferenceManager(newBase);
        super.attachBaseContext(LocaleHelper.applyLocale(newBase, pm.getAppLanguage()));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Make truly full page edge-to-edge
        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        setContentView(R.layout.activity_splash);

        mAuth = FirebaseAuth.getInstance();
        preferenceManager = new PreferenceManager(this);

        new Handler(Looper.getMainLooper()).postDelayed(this::checkNavigationFlow, SPLASH_DELAY_MS);
    }

    private void checkNavigationFlow() {
        if (isFinishing() || isDestroyed()) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is already authenticated
            Intent intent = new Intent(SplashActivity.this, HomeActivity.class);
            startActivity(intent);
        } else {
            // Pengguna belum login -> buka halaman sambutan / onboarding terlebih dahulu
            Intent intent = new Intent(SplashActivity.this, OnboardingActivity.class);
            startActivity(intent);
        }
        finish();
    }
}
