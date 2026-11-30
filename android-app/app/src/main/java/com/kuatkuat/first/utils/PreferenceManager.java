package com.kuatkuat.first.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "first_citizen_prefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private static final String KEY_REMEMBER_DEVICE = "remember_device";
    private static final String KEY_CACHED_USER_NAME = "cached_user_name";
    private static final String KEY_CACHED_USER_PHONE = "cached_user_phone";
    private static final String KEY_CACHED_USER_EMAIL = "cached_user_email";
    private static final String KEY_CACHED_USER_ADDRESS = "cached_user_address";
    private static final String KEY_CITIZEN_ID = "citizen_id";
    private static final String KEY_BLOOD_TYPE = "blood_type";
    private static final String KEY_MEDICAL_CONDITIONS = "medical_conditions";

    // SOS & Dispatch Settings
    private static final String KEY_SOS_COUNTDOWN_SECONDS = "sos_countdown_seconds";
    private static final String KEY_GPS_TELEMETRY_BROADCAST = "gps_telemetry_broadcast";
    private static final String KEY_BIOMETRIC_SOS_LOCKOUT = "biometric_sos_lockout";

    // Notification Preferences
    private static final String KEY_HAZARD_SIRENS = "hazard_sirens";
    private static final String KEY_VIBRATION_OVERRIDE = "vibration_override";
    private static final String KEY_APP_LANGUAGE = "app_language";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getAppLanguage() {
        return prefs.getString(KEY_APP_LANGUAGE, "in"); // Default Bahasa Indonesia
    }

    public void setAppLanguage(String language) {
        prefs.edit().putString(KEY_APP_LANGUAGE, language).apply();
    }

    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
    }

    public boolean isRememberDevice() {
        return prefs.getBoolean(KEY_REMEMBER_DEVICE, true);
    }

    public void setRememberDevice(boolean remember) {
        prefs.edit().putBoolean(KEY_REMEMBER_DEVICE, remember).apply();
    }

    public String getCachedUserName() {
        return prefs.getString(KEY_CACHED_USER_NAME, "");
    }

    public void setCachedUserName(String name) {
        prefs.edit().putString(KEY_CACHED_USER_NAME, name).apply();
    }

    public String getCachedUserPhone() {
        return prefs.getString(KEY_CACHED_USER_PHONE, "");
    }

    public void setCachedUserPhone(String phone) {
        prefs.edit().putString(KEY_CACHED_USER_PHONE, phone).apply();
    }

    public String getCachedUserEmail() {
        return prefs.getString(KEY_CACHED_USER_EMAIL, "");
    }

    public void setCachedUserEmail(String email) {
        prefs.edit().putString(KEY_CACHED_USER_EMAIL, email).apply();
    }

    public String getCachedUserAddress() {
        return prefs.getString(KEY_CACHED_USER_ADDRESS, "");
    }

    public void setCachedUserAddress(String address) {
        prefs.edit().putString(KEY_CACHED_USER_ADDRESS, address).apply();
    }

    public String getCitizenId() {
        String id = prefs.getString(KEY_CITIZEN_ID, "");
        if ("FR-CIT-88219".equals(id)) {
            return "";
        }
        return id != null ? id : "";
    }

    public void setCitizenId(String id) {
        if (id != null && !id.trim().isEmpty() && !"FR-CIT-88219".equals(id)) {
            prefs.edit().putString(KEY_CITIZEN_ID, id.trim()).apply();
        } else {
            prefs.edit().remove(KEY_CITIZEN_ID).apply();
        }
    }

    public String getBloodType() {
        return prefs.getString(KEY_BLOOD_TYPE, "-");
    }

    public void setBloodType(String bloodType) {
        prefs.edit().putString(KEY_BLOOD_TYPE, bloodType).apply();
    }

    public String getMedicalConditions() {
        return prefs.getString(KEY_MEDICAL_CONDITIONS, "Tidak ada riwayat alergi");
    }

    public void setMedicalConditions(String conditions) {
        prefs.edit().putString(KEY_MEDICAL_CONDITIONS, conditions).apply();
    }

    public int getSosCountdownSeconds() {
        return prefs.getInt(KEY_SOS_COUNTDOWN_SECONDS, 3);
    }

    public void setSosCountdownSeconds(int seconds) {
        prefs.edit().putInt(KEY_SOS_COUNTDOWN_SECONDS, seconds).apply();
    }

    public boolean isAutomatedGpsTelemetry() {
        return prefs.getBoolean(KEY_GPS_TELEMETRY_BROADCAST, true);
    }

    public void setAutomatedGpsTelemetry(boolean enabled) {
        prefs.edit().putBoolean(KEY_GPS_TELEMETRY_BROADCAST, enabled).apply();
    }

    public boolean isBiometricSosLockout() {
        return prefs.getBoolean(KEY_BIOMETRIC_SOS_LOCKOUT, true);
    }

    public void setBiometricSosLockout(boolean enabled) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_SOS_LOCKOUT, enabled).apply();
    }

    public String getAreaHazardSirens() {
        return prefs.getString(KEY_HAZARD_SIRENS, "High Urgency Only");
    }

    public void setAreaHazardSirens(String setting) {
        prefs.edit().putString(KEY_HAZARD_SIRENS, setting).apply();
    }

    public String getVibrationSoundOverride() {
        return prefs.getString(KEY_VIBRATION_OVERRIDE, "Active");
    }

    public void setVibrationSoundOverride(String setting) {
        prefs.edit().putString(KEY_VIBRATION_OVERRIDE, setting).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
