package com.kuatkuat.first.ui.home;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.auth.LoginActivity;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.profile.ProfileActivity;
import com.kuatkuat.first.ui.report.ReportsActivity;
import com.kuatkuat.first.ui.sos.SosConfirmActivity;
import com.kuatkuat.first.ui.tracking.TrackingActivity;
import com.kuatkuat.first.utils.PreferenceManager;

import java.util.Calendar;

public class HomeActivity extends BaseActivity {

    private static final long SOS_REQUIRED_HOLD_DURATION_MS = 5000;

    private TextView tvGreeting, tvSosSubtext;
    private View btnSosHero, viewSosRingOuter, viewSosRingInner;

    private final Handler holdHandler = new Handler(Looper.getMainLooper());
    private long holdStartTime = 0;
    private boolean isSosTriggered = false;
    private ObjectAnimator pulseAnimator;

    private FirebaseAuth mAuth;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupGreeting();
        setupSosHoldListener();
        setupCategoryCards();
        setupIncidentCard();
        setupBottomNavigation();
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tvHomeGreeting);
        tvSosSubtext = findViewById(R.id.tvSosSubtext);
        btnSosHero = findViewById(R.id.btnSosHero);
        viewSosRingOuter = findViewById(R.id.viewSosRingOuter);
        viewSosRingInner = findViewById(R.id.viewSosRingInner);

        findViewById(R.id.btnHomeNotification).setOnClickListener(v -> 
                Toast.makeText(this, "All systems nominal. No active citizen alerts.", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnHomeTopProfile).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        findViewById(R.id.btnDirectRelay).setOnClickListener(v -> 
                Toast.makeText(this, "Direct Relay connected to Sector 4 Dispatch Center", Toast.LENGTH_SHORT).show());
    }

    private void setupGreeting() {
        String cached = preferenceManager.getCachedUserName();
        String displayName = (cached != null && !cached.isEmpty()) ? cached.split(" ")[0] : "Warga";
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            displayName = user.getDisplayName().split(" ")[0];
        }

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String timeGreeting;
        if (hour < 12) {
            timeGreeting = getString(R.string.home_greeting_morning);
        } else if (hour < 17) {
            timeGreeting = getString(R.string.home_greeting_afternoon);
        } else {
            timeGreeting = getString(R.string.home_greeting_evening);
        }

        tvGreeting.setText(timeGreeting + ", " + displayName);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupSosHoldListener() {
        btnSosHero.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    holdStartTime = System.currentTimeMillis();
                    isSosTriggered = false;
                    startHoldFeedback();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    cancelHoldFeedback();
                    long elapsed = System.currentTimeMillis() - holdStartTime;
                    if (!isSosTriggered) {
                        if (elapsed >= SOS_REQUIRED_HOLD_DURATION_MS) {
                            // Successful hold, trigger SOS
                            triggerEmergencySafeDispatch();
                        } else {
                            if (elapsed < 1000) {
                                Toast.makeText(HomeActivity.this, "Tahan tombol SOS selama 5 detik untuk memicu siaran darurat", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(HomeActivity.this, "SOS dibatalkan. Tahan tombol selama 5 detik penuh.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                    return true;
            }
            return false;
        });
    }

    private void startHoldFeedback() {
        // Visual button scale up animation
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
                btnSosHero,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.12f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.12f)
        );
        pulseAnimator.setDuration(SOS_REQUIRED_HOLD_DURATION_MS);
        pulseAnimator.start();

        tvSosSubtext.setText("TAHAN...");

        // Update countdown text every 1 second (5 to 1)
        holdHandler.postDelayed(() -> {
            if (!isSosTriggered && holdStartTime > 0) tvSosSubtext.setText("TAHAN 4 DTIK");
        }, 1000);

        holdHandler.postDelayed(() -> {
            if (!isSosTriggered && holdStartTime > 0) tvSosSubtext.setText("TAHAN 3 DTIK");
        }, 2000);

        holdHandler.postDelayed(() -> {
            if (!isSosTriggered && holdStartTime > 0) tvSosSubtext.setText("TAHAN 2 DTIK");
        }, 3000);

        holdHandler.postDelayed(() -> {
            if (!isSosTriggered && holdStartTime > 0) tvSosSubtext.setText("TAHAN 1 DTIK");
        }, 4000);

        // Continuous 5-second hold success runnable
        holdHandler.postDelayed(this::triggerEmergencySafeDispatch, SOS_REQUIRED_HOLD_DURATION_MS);
    }

    private void cancelHoldFeedback() {
        holdHandler.removeCallbacksAndMessages(null);
        holdStartTime = 0;
        tvSosSubtext.setText("HOLD 5 SEC");

        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }
        btnSosHero.setScaleX(1.0f);
        btnSosHero.setScaleY(1.0f);
    }

    private void triggerEmergencySafeDispatch() {
        isSosTriggered = true;
        cancelHoldFeedback();

        // Haptic Feedback
        try {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(200);
            }
        } catch (Exception ignored) {}

        // Open Real SOS Confirmation Screen (Phase 3)
        Intent intent = new Intent(HomeActivity.this, SosConfirmActivity.class);
        startActivity(intent);
    }

    private void setupCategoryCards() {
        findViewById(R.id.cardCategoryTraffic).setOnClickListener(v -> openWizardWithCategory("traffic"));
        findViewById(R.id.cardCategoryMedical).setOnClickListener(v -> openWizardWithCategory("medical"));
        findViewById(R.id.cardCategoryFire).setOnClickListener(v -> openWizardWithCategory("fire"));
        findViewById(R.id.cardCategoryCrime).setOnClickListener(v -> openWizardWithCategory("crime"));
    }

    private void openWizardWithCategory(String category) {
        Intent intent = new Intent(HomeActivity.this, com.kuatkuat.first.ui.report.wizard.ReportWizardActivity.class);
        intent.putExtra(com.kuatkuat.first.ui.report.wizard.ReportWizardActivity.EXTRA_PRESELECTED_CATEGORY, category);
        intent.putExtra(com.kuatkuat.first.ui.report.wizard.ReportWizardActivity.EXTRA_START_STEP, 2);
        startActivity(intent);
    }

    private void setupIncidentCard() {
        findViewById(R.id.cardActiveIncident).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Active Incident #FR-8291")
                    .setMessage("• Category: Medical Emergency\n• Status: Assistance Coordinated\n• Location: Main St & 4th Ave (0.4 mi)\n• Assigned Unit: Paramedic Unit 12\n• Estimated Arrival: 4 minutes")
                    .setPositiveButton("Track Unit", (dialog, which) -> 
                            Toast.makeText(HomeActivity.this, "Live telemetry stream active.", Toast.LENGTH_SHORT).show())
                    .setNegativeButton("Close", null)
                    .show();
        });
    }

    private void setupBottomNavigation() {
        // Home tab — already active, do nothing on tap
        findViewById(R.id.navTabHome).setOnClickListener(v -> { /* already here */ });

        // Tracking tab → TrackingActivity
        findViewById(R.id.navTabTracking).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TrackingActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        // Reports tab → ReportsActivity
        findViewById(R.id.navTabReports).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ReportsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        // Profile tab → ProfileActivity
        findViewById(R.id.navTabProfile).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupGreeting();
    }
}
