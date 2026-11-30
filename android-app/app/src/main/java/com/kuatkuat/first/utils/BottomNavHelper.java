package com.kuatkuat.first.utils;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.home.HomeActivity;
import com.kuatkuat.first.ui.profile.ProfileActivity;
import com.kuatkuat.first.ui.report.ReportsActivity;
import com.kuatkuat.first.ui.tracking.TrackingActivity;

public class BottomNavHelper {

    public enum Tab {
        HOME, TRACKING, REPORTS, PROFILE
    }

    public static void setup(Activity activity, Tab currentTab) {
        View tabHome = activity.findViewById(R.id.navTabHome);
        View tabTracking = activity.findViewById(R.id.navTabTracking);
        View tabReports = activity.findViewById(R.id.navTabReports);
        View tabProfile = activity.findViewById(R.id.navTabProfile);

        if (tabHome == null || tabTracking == null || tabReports == null || tabProfile == null) {
            return;
        }

        ImageView iconHome = activity.findViewById(R.id.navIconHome);
        TextView labelHome = activity.findViewById(R.id.navLabelHome);

        ImageView iconTracking = activity.findViewById(R.id.navIconTracking);
        TextView labelTracking = activity.findViewById(R.id.navLabelTracking);

        ImageView iconReports = activity.findViewById(R.id.navIconReports);
        TextView labelReports = activity.findViewById(R.id.navLabelReports);

        ImageView iconProfile = activity.findViewById(R.id.navIconProfile);
        TextView labelProfile = activity.findViewById(R.id.navLabelProfile);

        labelHome.setText(R.string.nav_home);
        labelTracking.setText(R.string.nav_tracking);
        labelReports.setText(R.string.nav_reports);
        labelProfile.setText(R.string.nav_profile);

        int activeColor = ContextCompat.getColor(activity, R.color.primary_blue);
        int inactiveColor = ContextCompat.getColor(activity, R.color.bottom_nav_inactive);

        // Highlight active tab
        setTabState(iconHome, labelHome, currentTab == Tab.HOME, activeColor, inactiveColor);
        setTabState(iconTracking, labelTracking, currentTab == Tab.TRACKING, activeColor, inactiveColor);
        setTabState(iconReports, labelReports, currentTab == Tab.REPORTS, activeColor, inactiveColor);
        setTabState(iconProfile, labelProfile, currentTab == Tab.PROFILE, activeColor, inactiveColor);

        // Navigation listeners
        tabHome.setOnClickListener(v -> {
            if (currentTab != Tab.HOME) {
                navigate(activity, HomeActivity.class);
            }
        });

        tabTracking.setOnClickListener(v -> {
            if (currentTab != Tab.TRACKING) {
                navigate(activity, TrackingActivity.class);
            }
        });

        tabReports.setOnClickListener(v -> {
            if (currentTab != Tab.REPORTS) {
                navigate(activity, ReportsActivity.class);
            }
        });

        tabProfile.setOnClickListener(v -> {
            if (currentTab != Tab.PROFILE) {
                navigate(activity, ProfileActivity.class);
            }
        });
    }

    private static void setTabState(ImageView icon, TextView label, boolean isActive, int activeColor, int inactiveColor) {
        if (icon != null && label != null) {
            icon.setColorFilter(isActive ? activeColor : inactiveColor);
            label.setTextColor(isActive ? activeColor : inactiveColor);
            label.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private static void navigate(Activity currentActivity, Class<?> targetActivityClass) {
        Intent intent = new Intent(currentActivity, targetActivityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        currentActivity.startActivity(intent);
        currentActivity.overridePendingTransition(0, 0);
    }
}
