package com.kuatkuat.first.utils;

import com.google.firebase.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TimeUtils {

    public static String formatRelative(Timestamp timestamp) {
        if (timestamp == null) return "Recently";
        return formatRelative(timestamp.toDate().getTime());
    }

    public static String formatRelative(long timeMillis) {
        long now = System.currentTimeMillis();
        long diff = now - timeMillis;

        if (diff < 60 * 1000) {
            return "Just now";
        } else if (diff < 60 * 60 * 1000) {
            long minutes = diff / (60 * 1000);
            return minutes + "m ago";
        } else if (diff < 24 * 60 * 60 * 1000) {
            long hours = diff / (60 * 60 * 1000);
            return hours + "h ago";
        } else if (diff < 48 * 60 * 60 * 1000) {
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.US);
            return "Yesterday, " + timeFmt.format(new Date(timeMillis));
        } else {
            SimpleDateFormat fullFmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
            return fullFmt.format(new Date(timeMillis));
        }
    }

    public static String formatReportTime(Timestamp timestamp) {
        if (timestamp == null) return "Today, 12:00";
        return formatReportTime(timestamp.toDate().getTime());
    }

    public static String formatReportTime(long timeMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timeMillis);

        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.US);
        String rel = formatRelative(timeMillis);

        if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            return "Today, " + timeFmt.format(new Date(timeMillis)) + " (" + rel + ")";
        } else if (cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
            return "Yesterday, " + timeFmt.format(new Date(timeMillis));
        } else {
            SimpleDateFormat dateFmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
            return dateFmt.format(new Date(timeMillis));
        }
    }

    public static String getDayGroup(Timestamp timestamp) {
        if (timestamp == null) return "TODAY";
        return getDayGroup(timestamp.toDate().getTime());
    }

    public static String getDayGroup(long timeMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timeMillis);

        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            return "TODAY";
        } else if (cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) {
            return "YESTERDAY";
        } else {
            SimpleDateFormat dateFmt = new SimpleDateFormat("MMMM d", Locale.US);
            return dateFmt.format(new Date(timeMillis)).toUpperCase();
        }
    }
}
