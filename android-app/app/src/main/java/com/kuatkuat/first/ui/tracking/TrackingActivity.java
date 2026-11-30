package com.kuatkuat.first.ui.tracking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.AppNotification;
import com.kuatkuat.first.data.repository.NotificationRepository;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.profile.ProfileActivity;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.BottomNavHelper;
import com.kuatkuat.first.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrackingActivity extends BaseActivity implements NotificationAdapter.NotificationActionListener {

    private RecyclerView rvTimeline;
    private NotificationAdapter adapter;
    private View layoutEmptyState;
    private TextView tvUnreadBadgeCount;
    private TextView tvSampleDataTag;
    private TextView tvAvatarInitials;

    // Segmented tabs
    private TextView tabAll, tabAlerts, tabStatus;
    private String selectedTab = "ALL";

    // Push Dispatch Banner
    private View cardPushDispatchBanner;
    private TextView tvPushDispatchTitle, tvPushDispatchDesc;

    private TextView tvFooterVersion;

    private final List<AppNotification> rawNotifications = new ArrayList<>();
    private NotificationRepository notificationRepository;
    private PreferenceManager preferenceManager;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        notificationRepository = new NotificationRepository();
        preferenceManager = new PreferenceManager(this);

        initPermissionLauncher();
        initViews();
        setupRecyclerView();
        setupSegmentedTabs();
        setupPushBanner();
        setupActions();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.TRACKING);

        loadNotifications();
    }

    private void initPermissionLauncher() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> updatePushBannerState());
    }

    private void initViews() {
        rvTimeline = findViewById(R.id.rvNotificationsTimeline);
        layoutEmptyState = findViewById(R.id.layoutTrackingEmptyState);
        tvUnreadBadgeCount = findViewById(R.id.tvUnreadBadgeCount);
        tvSampleDataTag = findViewById(R.id.tvTrackingSampleDataTag);
        tvAvatarInitials = findViewById(R.id.tvTrackingAvatarInitials);

        tabAll = findViewById(R.id.tabNotifAll);
        tabAlerts = findViewById(R.id.tabNotifAlerts);
        tabStatus = findViewById(R.id.tabNotifStatus);

        cardPushDispatchBanner = findViewById(R.id.cardPushDispatchBanner);
        tvPushDispatchTitle = findViewById(R.id.tvPushDispatchTitle);
        tvPushDispatchDesc = findViewById(R.id.tvPushDispatchDesc);
        tvFooterVersion = findViewById(R.id.tvTrackingFooterVersion);

        // Avatar click routes to profile
        findViewById(R.id.btnTrackingTopAvatar).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        String name = preferenceManager.getCachedUserName();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            name = user.getDisplayName();
        }
        tvAvatarInitials.setText(getInitials(name));

        if (AppConfig.USE_SAMPLE_DATA) {
            tvSampleDataTag.setVisibility(View.VISIBLE);
        } else {
            tvSampleDataTag.setVisibility(View.GONE);
        }

        // Set version footer
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            tvFooterVersion.setText("FIRST Operational Dispatch v" + pInfo.versionName);
        } catch (PackageManager.NameNotFoundException ignored) {}
    }

    private String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "AM";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.US);
        } else {
            return ("" + parts[0].charAt(0)).toUpperCase(Locale.US);
        }
    }

    private void setupRecyclerView() {
        adapter = new NotificationAdapter(this, this);
        rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        rvTimeline.setAdapter(adapter);
    }

    private void setupSegmentedTabs() {
        tabAll.setOnClickListener(v -> selectTab("ALL"));
        tabAlerts.setOnClickListener(v -> selectTab("ALERTS"));
        tabStatus.setOnClickListener(v -> selectTab("STATUS"));
    }

    private void selectTab(String tab) {
        selectedTab = tab;
        updateTabStyles();
        applyFilter();
    }

    private void updateTabStyles() {
        setTabStyle(tabAll, "ALL".equals(selectedTab), "All •");
        setTabStyle(tabAlerts, "ALERTS".equals(selectedTab), "Alerts •");
        setTabStyle(tabStatus, "STATUS".equals(selectedTab), "Status");
    }

    private void setTabStyle(TextView tabView, boolean isSelected, String text) {
        tabView.setText(text);
        if (isSelected) {
            tabView.setBackgroundResource(R.drawable.bg_segmented_selected);
            tabView.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            tabView.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            tabView.setBackground(null);
            tabView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tabView.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void setupPushBanner() {
        updatePushBannerState();
        cardPushDispatchBanner.setOnClickListener(v -> {
            boolean enabled = NotificationManagerCompat.from(this).areNotificationsEnabled();
            if (!enabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                } else {
                    Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                    startActivity(intent);
                }
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Push Dispatch Active")
                        .setMessage("High-urgency emergency telemetry broadcasts are configured for Downtown Sector 4.\n\nNote: Native cloud messaging (FCM) integration arrives in Phase 3.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    private void updatePushBannerState() {
        boolean enabled = NotificationManagerCompat.from(this).areNotificationsEnabled();
        if (enabled) {
            tvPushDispatchTitle.setText("Push Dispatch Active ((•))");
            tvPushDispatchDesc.setText("Receiving priority alerts for Downtown Sector 4");
        } else {
            tvPushDispatchTitle.setText("Enable Notifications ((•))");
            tvPushDispatchDesc.setText("Tap to grant alert dispatch permission");
        }
    }

    private void setupActions() {
        findViewById(R.id.btnMarkAllRead).setOnClickListener(v -> {
            notificationRepository.markAllRead(() -> {
                for (AppNotification n : rawNotifications) {
                    n.setRead(true);
                }
                updateUnreadBadge();
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
            });
        });

        findViewById(R.id.btnManageAlertPreferences).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra(ProfileActivity.EXTRA_SCROLL_TO_NOTIFICATIONS, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }

    private void loadNotifications() {
        notificationRepository.listenNotifications(new NotificationRepository.NotificationsCallback() {
            @Override
            public void onSuccess(List<AppNotification> notifications) {
                rawNotifications.clear();
                if (notifications != null) {
                    rawNotifications.addAll(notifications);
                }
                updateUnreadBadge();
                applyFilter();
            }

            @Override
            public void onError(Exception e) {
                applyFilter();
            }
        });
    }

    private void updateUnreadBadge() {
        int unread = 0;
        for (AppNotification n : rawNotifications) {
            if (!n.isRead() && !n.isDismissed()) {
                unread++;
            }
        }
        tvUnreadBadgeCount.setText(String.valueOf(unread));
        tvUnreadBadgeCount.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
    }

    private void applyFilter() {
        List<AppNotification> filtered = new ArrayList<>();
        for (AppNotification n : rawNotifications) {
            if (n.isDismissed()) continue;

            String type = n.getType() != null ? n.getType().toLowerCase() : "";
            boolean match;
            switch (selectedTab) {
                case "ALERTS":
                    match = "sos".equals(type) || "security".equals(type);
                    break;
                case "STATUS":
                    match = "status".equals(type) || "ai".equals(type);
                    break;
                case "ALL":
                default:
                    match = true;
                    break;
            }
            if (match) {
                filtered.add(n);
            }
        }

        adapter.setNotifications(filtered);
        layoutEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onMarkAsRead(AppNotification notification) {
        notification.setRead(true);
        notificationRepository.markAsRead(notification.getId());
        updateUnreadBadge();
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDismiss(AppNotification notification) {
        notification.setDismissed(true);
        notificationRepository.dismiss(notification.getId(), () -> {
            rawNotifications.remove(notification);
            updateUnreadBadge();
            applyFilter();
            Toast.makeText(this, "Alert dismissed", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePushBannerState();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.TRACKING);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        notificationRepository.removeListener();
    }
}
