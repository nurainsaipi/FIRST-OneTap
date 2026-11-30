package com.kuatkuat.first.utils;

import android.content.Context;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import com.kuatkuat.first.R;

public class StatusMapper {

    public static class StatusInfo {
        public final String displayLabel;
        public final int pillBgColor;
        public final int pillTextColor;
        public final int leftStripeColor;
        public final String actionButtonLabel;

        public StatusInfo(String displayLabel, int pillBgColor, int pillTextColor, int leftStripeColor, String actionButtonLabel) {
            this.displayLabel = displayLabel;
            this.pillBgColor = pillBgColor;
            this.pillTextColor = pillTextColor;
            this.leftStripeColor = leftStripeColor;
            this.actionButtonLabel = actionButtonLabel;
        }
    }

    public static StatusInfo map(Context context, String rawStatus) {
        if (rawStatus == null) rawStatus = "submitted";

        String norm = rawStatus.toLowerCase().trim();
        switch (norm) {
            case "assistance_dispatched":
            case "coordinated":
                return new StatusInfo(
                        "ASSISTANCE COORDINATED",
                        Color.parseColor("#F3E8FF"),
                        Color.parseColor("#7E22CE"),
                        ContextCompat.getColor(context, R.color.primary_blue),
                        "Track Live →"
                );

            case "in_progress":
                return new StatusInfo(
                        "IN PROGRESS",
                        Color.parseColor("#DBEAFE"),
                        Color.parseColor("#1E40AF"),
                        ContextCompat.getColor(context, R.color.primary_blue),
                        "View Details >"
                );

            case "resolved":
                return new StatusInfo(
                        "RESOLVED",
                        Color.parseColor("#DCFCE7"),
                        Color.parseColor("#15803D"),
                        Color.parseColor("#10B981"),
                        "View Incident Log"
                );

            case "under_verification":
            case "triage_pending":
                return new StatusInfo(
                        "UNDER VERIFICATION",
                        Color.parseColor("#EEF2FF"),
                        Color.parseColor("#4338CA"),
                        Color.parseColor("#6366F1"),
                        "Review Verification"
                );

            case "rejected":
            case "dismissed":
                return new StatusInfo(
                        "REJECTED",
                        Color.parseColor("#FEE2E2"),
                        Color.parseColor("#B91C1C"),
                        Color.parseColor("#DC2626"),
                        "Audit Trail"
                );

            case "verified":
                return new StatusInfo(
                        "VERIFIED",
                        Color.parseColor("#DBEAFE"),
                        Color.parseColor("#1D4ED8"),
                        ContextCompat.getColor(context, R.color.primary_blue),
                        "View Details >"
                );

            case "awaiting_information":
                return new StatusInfo(
                        "AWAITING INFO",
                        Color.parseColor("#FEF3C7"),
                        Color.parseColor("#B45309"),
                        Color.parseColor("#F59E0B"),
                        "Submit Info"
                );

            case "taken":
                return new StatusInfo(
                        "ASSIGNED",
                        Color.parseColor("#EFF6FF"),
                        Color.parseColor("#1D4ED8"),
                        ContextCompat.getColor(context, R.color.primary_blue),
                        "View Details >"
                );

            case "submitted":
            default:
                return new StatusInfo(
                        "SUBMITTED",
                        Color.parseColor("#F1F5F9"),
                        Color.parseColor("#475569"),
                        Color.parseColor("#94A3B8"),
                        "View Details >"
                );
        }
    }
}
