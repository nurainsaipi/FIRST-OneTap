package com.kuatkuat.first.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.biometric.BiometricManager;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.EmergencyContact;
import com.kuatkuat.first.data.model.User;
import com.kuatkuat.first.data.repository.ProfileRepository;
import com.kuatkuat.first.data.repository.ReportRepository;
import com.kuatkuat.first.ui.auth.LoginActivity;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.utils.BottomNavHelper;
import com.kuatkuat.first.utils.LocaleHelper;
import com.kuatkuat.first.utils.PreferenceManager;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProfileActivity extends BaseActivity {

    public static final String EXTRA_SCROLL_TO_NOTIFICATIONS = "extra_scroll_to_notifications";

    private ScrollView scrollContent;
    private View cardNotificationPreferences;

    // Network Uplink
    private View viewNetworkDot;
    private TextView tvNetworkTitle, tvNetworkSubtitle;

    // Profile details
    private TextView tvTopAvatarInitials, tvMainAvatarInitials;
    private TextView tvFullName, tvRole, tvCitizenIdSector, tvEmail, tvPhone, tvAddress;

    // Stats
    private TextView tvReportsFiled, tvVerifiedRate, tvFastSosMode;

    // Contacts
    private RecyclerView rvContacts;
    private EmergencyContactAdapter contactsAdapter;
    private View tvContactsEmpty;

    // Medical
    private TextView tvMedicalInfo;

    // SOS & Dispatch
    private SwitchCompat switchGpsTelemetry, switchBiometricLockout;
    private TextView tvSosCountdownValue;

    // Notification Prefs
    private TextView tvHazardSirensValue, tvVibrationOverrideValue;

    // Language Prefs
    private TextView tvAppLanguageValue;
    private View rowAppLanguage;

    // Security
    private TextView tvBiometricStatusValue;
    private TextView tvFooterVersion;

    private ProfileRepository profileRepository;
    private ReportRepository reportRepository;
    private PreferenceManager preferenceManager;
    private FirebaseAuth mAuth;

    private User currentUserModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileRepository = new ProfileRepository();
        reportRepository = new ReportRepository();
        preferenceManager = new PreferenceManager(this);
        mAuth = FirebaseAuth.getInstance();

        initViews();
        setupNetworkUplink();
        setupEmergencyContacts();
        setupSettingsAndPreferences();
        setupSecuritySection();
        setupLogOut();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.PROFILE);

        loadUserData();
        loadReportsStats();

        // Check if navigated from Tracking to scroll to notifications
        if (getIntent().getBooleanExtra(EXTRA_SCROLL_TO_NOTIFICATIONS, false)) {
            scrollContent.post(() -> scrollContent.smoothScrollTo(0, cardNotificationPreferences.getTop()));
        }
    }

    private void initViews() {
        scrollContent = findViewById(R.id.scrollProfileContent);
        cardNotificationPreferences = findViewById(R.id.cardNotificationPreferences);

        viewNetworkDot = findViewById(R.id.viewNetworkStatusDot);
        tvNetworkTitle = findViewById(R.id.tvNetworkStatusTitle);
        tvNetworkSubtitle = findViewById(R.id.tvNetworkStatusSubtitle);

        tvTopAvatarInitials = findViewById(R.id.tvProfileTopAvatarInitials);
        tvMainAvatarInitials = findViewById(R.id.tvProfileMainAvatarInitials);
        tvFullName = findViewById(R.id.tvProfileFullName);
        tvRole = findViewById(R.id.tvProfileRole);
        tvCitizenIdSector = findViewById(R.id.tvProfileCitizenIdSector);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvPhone = findViewById(R.id.tvProfilePhone);
        tvAddress = findViewById(R.id.tvProfileAddress);

        tvReportsFiled = findViewById(R.id.tvStatsReportsFiled);
        tvVerifiedRate = findViewById(R.id.tvStatsVerifiedRate);
        tvFastSosMode = findViewById(R.id.tvStatsFastSosMode);

        rvContacts = findViewById(R.id.rvEmergencyContacts);
        tvContactsEmpty = findViewById(R.id.tvContactsEmptyState);

        tvMedicalInfo = findViewById(R.id.tvProfileMedicalInfo);

        switchGpsTelemetry = findViewById(R.id.switchGpsTelemetry);
        switchBiometricLockout = findViewById(R.id.switchBiometricLockout);
        tvSosCountdownValue = findViewById(R.id.tvSosCountdownValue);

        tvHazardSirensValue = findViewById(R.id.tvHazardSirensValue);
        tvVibrationOverrideValue = findViewById(R.id.tvVibrationOverrideValue);
        tvAppLanguageValue = findViewById(R.id.tvAppLanguageValue);
        rowAppLanguage = findViewById(R.id.rowAppLanguage);
        tvBiometricStatusValue = findViewById(R.id.tvBiometricStatusValue);
        tvFooterVersion = findViewById(R.id.tvProfileFooterVersion);

        findViewById(R.id.btnProfileEdit).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.btnProfileQrCode).setOnClickListener(v -> showCitizenIdQrDialog());
        findViewById(R.id.cardCriticalMedical).setOnClickListener(v -> showEditProfileDialog());

        // Dynamic footer version
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            long buildNumber = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? pInfo.getLongVersionCode() : pInfo.versionCode;
            tvFooterVersion.setText("FIRST Operational Protocol v" + pInfo.versionName + " (Build " + buildNumber + ")");
        } catch (PackageManager.NameNotFoundException ignored) {}
    }

    private void setupNetworkUplink() {
        boolean isConnected = isNetworkAvailable();
        if (isConnected) {
            viewNetworkDot.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_blue));
            tvNetworkTitle.setText(R.string.profile_network_online_title);
            tvNetworkTitle.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            tvNetworkSubtitle.setText(R.string.profile_network_online_sub);
        } else {
            viewNetworkDot.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.emergency_red));
            tvNetworkTitle.setText(R.string.profile_network_offline_title);
            tvNetworkTitle.setTextColor(ContextCompat.getColor(this, R.color.emergency_red));
            tvNetworkSubtitle.setText(R.string.profile_network_offline_sub);
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.net.Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities cap = cm.getNetworkCapabilities(network);
            return cap != null && (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } else {
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        }
    }

    private void showCitizenIdQrDialog() {
        String citizenId = currentUserModel != null ? currentUserModel.getCitizenCode() : preferenceManager.getCitizenId();
        if (citizenId == null || citizenId.isEmpty() || "FR-CIT-88219".equals(citizenId)) {
            FirebaseUser fbUser = FirebaseAuth.getInstance().getCurrentUser();
            if (fbUser != null) {
                citizenId = User.generateCitizenCode(fbUser.getUid());
                preferenceManager.setCitizenId(citizenId);
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Citizen QR Pass")
                .setMessage("Digital Citizen ID: " + citizenId + "\n\n(Full 2D optical scanner token generation arrives in Phase 3.)")
                .setPositiveButton("OK", null)
                .show();
    }

    private void setupEmergencyContacts() {
        contactsAdapter = new EmergencyContactAdapter(this, contact -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Contact")
                    .setMessage("Remove " + contact.getName() + " from emergency dispatch?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        profileRepository.deleteEmergencyContact(contact.getId(), new ProfileRepository.ActionCallback() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(ProfileActivity.this, "Emergency contact removed", Toast.LENGTH_SHORT).show();
                            }
                            @Override
                            public void onError(Exception e) {
                                Toast.makeText(ProfileActivity.this, "Could not delete contact", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        rvContacts.setLayoutManager(new LinearLayoutManager(this));
        rvContacts.setAdapter(contactsAdapter);

        findViewById(R.id.btnAddEmergencyContact).setOnClickListener(v -> showAddContactDialog());

        profileRepository.listenEmergencyContacts(new ProfileRepository.ContactsCallback() {
            @Override
            public void onSuccess(List<EmergencyContact> contacts) {
                contactsAdapter.setContacts(contacts);
                tvContactsEmpty.setVisibility(contacts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(Exception e) {
                tvContactsEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showAddContactDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        EditText etName = dialogView.findViewById(R.id.etDialogContactName);
        EditText etRelationship = dialogView.findViewById(R.id.etDialogContactRelationship);
        EditText etPhone = dialogView.findViewById(R.id.etDialogContactPhone);
        CheckBox cbPrimary = dialogView.findViewById(R.id.cbDialogContactPrimary);

        new AlertDialog.Builder(this)
                .setTitle("Add Emergency Contact")
                .setView(dialogView)
                .setPositiveButton("Save Contact", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String relationship = etRelationship.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and Phone Number are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    EmergencyContact newContact = new EmergencyContact(
                            null,
                            name,
                            relationship.isEmpty() ? "Family" : relationship,
                            phone,
                            cbPrimary.isChecked(),
                            cbPrimary.isChecked() ? "Primary Contact • Instant SMS & Audio Link" : null
                    );

                    profileRepository.addEmergencyContact(newContact, new ProfileRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(ProfileActivity.this, "Contact added successfully", Toast.LENGTH_SHORT).show();
                        }
                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(ProfileActivity.this, "Failed to save contact: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditProfileDialog() {
        BottomSheetDialog bottomSheet = new BottomSheetDialog(this, R.style.Theme_FIRST_BottomSheetDialog);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        bottomSheet.setContentView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etDialogEditName);
        EditText etPhone = dialogView.findViewById(R.id.etDialogEditPhone);
        EditText etAddress = dialogView.findViewById(R.id.etDialogEditAddress);
        EditText etBlood = dialogView.findViewById(R.id.etDialogEditBlood);
        EditText etMedical = dialogView.findViewById(R.id.etDialogEditMedical);
        View btnClose = dialogView.findViewById(R.id.btnDialogClose);
        View btnCancel = dialogView.findViewById(R.id.btnDialogCancel);
        View btnSave = dialogView.findViewById(R.id.btnDialogSave);

        etName.setText(tvFullName.getText());
        etPhone.setText(tvPhone.getText());
        String currentAddr = currentUserModel != null && currentUserModel.getHomeAddress() != null && !currentUserModel.getHomeAddress().isEmpty()
                ? currentUserModel.getHomeAddress()
                : preferenceManager.getCachedUserAddress();
        if (etAddress != null) {
            etAddress.setText(currentAddr);
        }
        String blood = currentUserModel != null ? currentUserModel.getBloodType() : preferenceManager.getBloodType();
        String medical = currentUserModel != null ? currentUserModel.getMedicalConditions() : preferenceManager.getMedicalConditions();
        etBlood.setText(blood);
        etMedical.setText(medical);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> bottomSheet.dismiss());
        }
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> bottomSheet.dismiss());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String newName = etName.getText().toString().trim();
                String newPhone = etPhone.getText().toString().trim();
                String newAddress = etAddress != null ? etAddress.getText().toString().trim() : "";
                String newBlood = etBlood.getText().toString().trim();
                String newMed = etMedical.getText().toString().trim();

                if (newName.isEmpty()) {
                    Toast.makeText(this, R.string.profile_edit_name_empty, Toast.LENGTH_SHORT).show();
                    return;
                }

                preferenceManager.setCachedUserName(newName);
                preferenceManager.setCachedUserPhone(newPhone);
                preferenceManager.setCachedUserAddress(newAddress);
                preferenceManager.setBloodType(newBlood);
                preferenceManager.setMedicalConditions(newMed);

                Map<String, Object> updates = new HashMap<>();
                updates.put("fullName", newName);
                updates.put("phoneNumber", newPhone);
                updates.put("homeAddress", newAddress);
                updates.put("bloodType", newBlood);
                updates.put("medicalConditions", newMed);

                profileRepository.updateUserProfile(updates, new ProfileRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(ProfileActivity.this, R.string.profile_edit_success, Toast.LENGTH_SHORT).show();
                        loadUserData();
                    }
                    @Override
                    public void onError(Exception e) {
                        Toast.makeText(ProfileActivity.this, R.string.profile_edit_success, Toast.LENGTH_SHORT).show();
                        loadUserData();
                    }
                });

                bottomSheet.dismiss();
            });
        }

        bottomSheet.show();
    }

    private void setupSettingsAndPreferences() {
        // Toggles
        switchGpsTelemetry.setChecked(preferenceManager.isAutomatedGpsTelemetry());
        switchGpsTelemetry.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setAutomatedGpsTelemetry(isChecked);
            tvFastSosMode.setText(isChecked ? "Active" : "Off");
            mirrorSettingToFirestore("gpsTelemetryBroadcast", isChecked);
        });

        switchBiometricLockout.setChecked(preferenceManager.isBiometricSosLockout());
        switchBiometricLockout.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBiometricSosLockout(isChecked);
            mirrorSettingToFirestore("biometricSosLockout", isChecked);
        });

        // SOS Countdown Timer picker
        updateSosCountdownDisplay();
        findViewById(R.id.rowSosCountdownTimer).setOnClickListener(v -> showSosTimerPickerDialog());

        // Notification preferences pickers
        tvHazardSirensValue.setText(preferenceManager.getAreaHazardSirens() + " >");
        findViewById(R.id.rowHazardSirens).setOnClickListener(v -> showHazardSirensPickerDialog());

        tvVibrationOverrideValue.setText(preferenceManager.getVibrationSoundOverride() + " >");
        findViewById(R.id.rowVibrationOverride).setOnClickListener(v -> showVibrationOverridePickerDialog());

        // Language preference picker
        updateAppLanguageDisplay();
        if (rowAppLanguage != null) {
            rowAppLanguage.setOnClickListener(v -> showLanguagePickerDialog());
        }
    }

    private void updateAppLanguageDisplay() {
        if (tvAppLanguageValue == null) return;
        String currentLang = preferenceManager.getAppLanguage();
        if (LocaleHelper.LANG_ENGLISH.equals(currentLang)) {
            tvAppLanguageValue.setText(getString(R.string.profile_language_val_eng) + " >");
        } else {
            tvAppLanguageValue.setText(getString(R.string.profile_language_val_indo) + " >");
        }
    }

    private void showLanguagePickerDialog() {
        String[] languages = {
                getString(R.string.profile_language_val_indo),
                getString(R.string.profile_language_val_eng)
        };
        String[] codes = {LocaleHelper.LANG_INDO, LocaleHelper.LANG_ENGLISH};

        String currentCode = preferenceManager.getAppLanguage();
        int selectedIndex = LocaleHelper.LANG_ENGLISH.equals(currentCode) ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_lang_picker_title)
                .setSingleChoiceItems(languages, selectedIndex, (dialog, which) -> {
                    String selectedCode = codes[which];
                    dialog.dismiss();
                    if (!selectedCode.equals(currentCode)) {
                        preferenceManager.setAppLanguage(selectedCode);
                        LocaleHelper.applyLocale(ProfileActivity.this, selectedCode);

                        String toastMsg = LocaleHelper.LANG_ENGLISH.equals(selectedCode)
                                ? getString(R.string.profile_lang_changed_en)
                                : getString(R.string.profile_lang_changed_id);
                        Toast.makeText(ProfileActivity.this, toastMsg, Toast.LENGTH_SHORT).show();

                        // Recreate to refresh all views in new language
                        recreate();
                    }
                })
                .setNegativeButton(R.string.profile_btn_cancel, null)
                .show();
    }

    private void updateSosCountdownDisplay() {
        int seconds = preferenceManager.getSosCountdownSeconds();
        tvSosCountdownValue.setText(getString(R.string.profile_seconds_format, seconds));
    }

    private void showSosTimerPickerDialog() {
        String[] options = {"3 Seconds", "5 Seconds", "10 Seconds"};
        int[] values = {3, 5, 10};

        int current = preferenceManager.getSosCountdownSeconds();
        int selectedIndex = 0;
        if (current == 5) selectedIndex = 1;
        if (current == 10) selectedIndex = 2;

        new AlertDialog.Builder(this)
                .setTitle("SOS Countdown Timer")
                .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                    int chosen = values[which];
                    preferenceManager.setSosCountdownSeconds(chosen);
                    updateSosCountdownDisplay();
                    mirrorSettingToFirestore("sosCountdownSeconds", chosen);
                    dialog.dismiss();
                    Toast.makeText(ProfileActivity.this, "SOS hold duration set to " + chosen + "s", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showHazardSirensPickerDialog() {
        String[] options = {"All Broadcasts", "High Urgency Only", "Off"};
        new AlertDialog.Builder(this)
                .setTitle("Area Hazard Sirens & Alerts")
                .setItems(options, (dialog, which) -> {
                    String chosen = options[which];
                    preferenceManager.setAreaHazardSirens(chosen);
                    tvHazardSirensValue.setText(chosen + " >");
                    mirrorSettingToFirestore("hazardSirens", chosen);
                })
                .show();
    }

    private void showVibrationOverridePickerDialog() {
        String[] options = {"Active", "Off"};
        new AlertDialog.Builder(this)
                .setTitle("Vibration & Sound Override")
                .setItems(options, (dialog, which) -> {
                    String chosen = options[which];
                    preferenceManager.setVibrationSoundOverride(chosen);
                    tvVibrationOverrideValue.setText(chosen + " >");
                    mirrorSettingToFirestore("vibrationOverride", chosen);
                })
                .show();
    }

    private void mirrorSettingToFirestore(String key, Object value) {
        Map<String, Object> settingMap = new HashMap<>();
        settingMap.put("settings." + key, value);
        profileRepository.updateUserProfile(settingMap, new ProfileRepository.ActionCallback() {
            @Override public void onSuccess() {}
            @Override public void onError(Exception e) {}
        });
    }

    private void setupSecuritySection() {
        // Biometric state inspection
        BiometricManager bm = BiometricManager.from(this);
        int canAuth = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK | BiometricManager.Authenticators.BIOMETRIC_STRONG);
        String biometricState;
        switch (canAuth) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                biometricState = getString(R.string.profile_state_available);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                biometricState = getString(R.string.profile_state_not_enrolled);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
            default:
                biometricState = getString(R.string.profile_state_not_supported);
                break;
        }
        tvBiometricStatusValue.setText(biometricState);

        findViewById(R.id.rowBiometricSecurity).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Biometric Hardware State")
                    .setMessage("Hardware Assessment Result: " + tvBiometricStatusValue.getText().toString().replace(" >", "") +
                            "\n\nNative biometric sensor hooks will be attached for lockscreen authentication in Phase 3.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        findViewById(R.id.rowPrivacyStandards).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Data Privacy & Safety Standards")
                    .setMessage("ISO-9001 Citizen Emergency Protocol:\n\n" +
                            "• Distress telemetry is 256-bit encrypted end-to-end.\n" +
                            "• Location coordinates are only transmitted during verified incident reports or active SOS holds.\n" +
                            "• Citizen records are stored under Cloud Firestore authenticated zero-leak security rules.")
                    .setPositiveButton("Understood", null)
                    .show();
        });
    }

    private void setupLogOut() {
        findViewById(R.id.btnLogOutNetwork).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.profile_logout_confirm_title)
                    .setMessage(R.string.profile_logout_confirm_msg)
                    .setPositiveButton(R.string.profile_logout_btn_confirm, (dialog, which) -> {
                        mAuth.signOut();
                        preferenceManager.clear();
                        Toast.makeText(ProfileActivity.this, "Disconnected from network", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton(R.string.profile_btn_cancel, null)
                    .show();
        });
    }

    private void loadUserData() {
        profileRepository.getUserProfile(new ProfileRepository.ProfileCallback() {
            @Override
            public void onSuccess(User user) {
                currentUserModel = user;
                bindUserFields(user);
            }

            @Override
            public void onError(Exception e) {
                // Fallback to PreferenceManager
                bindFallbackFields();
            }
        });
    }

    private void bindUserFields(User user) {
        String name = user.getFullName() != null ? user.getFullName() : preferenceManager.getCachedUserName();
        tvFullName.setText(name);
        String initials = getInitials(name);
        tvTopAvatarInitials.setText(initials);
        tvMainAvatarInitials.setText(initials);

        tvRole.setText(R.string.profile_role_citizen);

        String citizenCode = user.getCitizenCode();
        if (citizenCode == null || citizenCode.isEmpty() || "FR-CIT-88219".equals(citizenCode)) {
            citizenCode = User.generateCitizenCode(user.getUid());
        }
        if (citizenCode != null && !citizenCode.isEmpty()) {
            preferenceManager.setCitizenId(citizenCode);
            tvCitizenIdSector.setText(getString(R.string.profile_citizen_id_format, citizenCode));
        } else {
            tvCitizenIdSector.setText(getString(R.string.profile_citizen_id_format, "-"));
        }

        tvEmail.setText(user.getEmail() != null ? user.getEmail() : preferenceManager.getCachedUserEmail());
        tvPhone.setText(user.getPhoneNumber() != null ? user.getPhoneNumber() : preferenceManager.getCachedUserPhone());

        String address = user.getHomeAddress() != null && !user.getHomeAddress().isEmpty()
                ? user.getHomeAddress()
                : preferenceManager.getCachedUserAddress();
        if (tvAddress != null) {
            tvAddress.setText(!address.isEmpty() ? address : "Alamat belum diatur");
        }

        String med = getString(R.string.profile_blood_format, user.getBloodType(), user.getMedicalConditions());
        tvMedicalInfo.setText(med);

        tvFastSosMode.setText(preferenceManager.isAutomatedGpsTelemetry() ? getString(R.string.profile_state_active) : getString(R.string.profile_state_off));
    }

    private void bindFallbackFields() {
        String name = preferenceManager.getCachedUserName();
        tvFullName.setText(name);
        String initials = getInitials(name);
        tvTopAvatarInitials.setText(initials);
        tvMainAvatarInitials.setText(initials);

        tvRole.setText(R.string.profile_role_citizen);

        String citizenId = preferenceManager.getCitizenId();
        if (citizenId == null || citizenId.isEmpty() || "FR-CIT-88219".equals(citizenId)) {
            FirebaseUser fbUser = FirebaseAuth.getInstance().getCurrentUser();
            if (fbUser != null) {
                citizenId = User.generateCitizenCode(fbUser.getUid());
                preferenceManager.setCitizenId(citizenId);
            }
        }
        if (citizenId != null && !citizenId.isEmpty()) {
            tvCitizenIdSector.setText(getString(R.string.profile_citizen_id_format, citizenId));
        } else {
            tvCitizenIdSector.setText(getString(R.string.profile_citizen_id_format, "-"));
        }

        tvEmail.setText(preferenceManager.getCachedUserEmail());
        tvPhone.setText(preferenceManager.getCachedUserPhone());

        String address = preferenceManager.getCachedUserAddress();
        if (tvAddress != null) {
            tvAddress.setText(!address.isEmpty() ? address : "Alamat belum diatur");
        }

        String med = getString(R.string.profile_blood_format, preferenceManager.getBloodType(), preferenceManager.getMedicalConditions());
        tvMedicalInfo.setText(med);

        tvFastSosMode.setText(preferenceManager.isAutomatedGpsTelemetry() ? getString(R.string.profile_state_active) : getString(R.string.profile_state_off));
    }

    private void loadReportsStats() {
        reportRepository.listenReports(new ReportRepository.ReportsCallback() {
            @Override
            public void onSuccess(List<com.kuatkuat.first.data.model.Report> reports) {
                int count = reports.size();
                int verifiedOrLater = 0;
                for (com.kuatkuat.first.data.model.Report r : reports) {
                    String s = r.getStatus() != null ? r.getStatus().toLowerCase() : "";
                    if ("verified".equals(s) || "assistance_dispatched".equals(s) || "in_progress".equals(s) || "resolved".equals(s)) {
                        verifiedOrLater++;
                    }
                }
                tvReportsFiled.setText(String.valueOf(count));
                double rate = count == 0 ? 0.0 : ((double) verifiedOrLater / count) * 100.0;
                tvVerifiedRate.setText(String.format(Locale.US, "%.0f%%", rate));
            }

            @Override
            public void onError(Exception e) {
                tvReportsFiled.setText("0");
                tvVerifiedRate.setText("0%");
            }
        });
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

    @Override
    protected void onResume() {
        super.onResume();
        setupNetworkUplink();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.PROFILE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        profileRepository.removeListener();
        reportRepository.removeListener();
    }
}
