package com.kuatkuat.first.ui.report;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.data.repository.ReportRepository;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.profile.ProfileActivity;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.BottomNavHelper;
import com.kuatkuat.first.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends BaseActivity {

    private RecyclerView rvReports;
    private ReportAdapter adapter;
    private ProgressBar progressLoading;
    private View layoutEmptyState;
    private TextView tvSampleDataTag;
    private EditText etSearch;

    // Stats
    private TextView tvActiveCount, tvResolvedCount, tvPrecisionPercent;
    private TextView tvAvatarInitials;

    // Status Chips
    private TextView chipAll, chipActive, chipCoordinated, chipInProgress;
    private String selectedStatus = "ALL";

    // Type Chips
    private TextView chipTypeAll, chipTypeTraffic, chipTypeMedical, chipTypeFire, chipTypeCrime;
    private String selectedType = "ALL";

    private final List<Report> allReports = new ArrayList<>();
    private ReportRepository reportRepository;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        reportRepository = new ReportRepository();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupRecyclerView();
        setupFilters();
        setupSearch();
        setupNewReportButton();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.REPORTS);

        loadReports();
    }

    private void initViews() {
        rvReports = findViewById(R.id.rvReportsList);
        progressLoading = findViewById(R.id.progressReportsLoading);
        layoutEmptyState = findViewById(R.id.layoutReportsEmptyState);
        tvSampleDataTag = findViewById(R.id.tvReportsSampleDataTag);
        etSearch = findViewById(R.id.etReportsSearch);

        tvActiveCount = findViewById(R.id.tvStatsActiveCount);
        tvResolvedCount = findViewById(R.id.tvStatsResolvedCount);
        tvPrecisionPercent = findViewById(R.id.tvStatsPrecisionPercent);
        tvAvatarInitials = findViewById(R.id.tvReportsAvatarInitials);

        chipAll = findViewById(R.id.chipStatusAll);
        chipActive = findViewById(R.id.chipStatusActive);
        chipCoordinated = findViewById(R.id.chipStatusCoordinated);
        chipInProgress = findViewById(R.id.chipStatusInProgress);

        chipTypeAll = findViewById(R.id.chipTypeAll);
        chipTypeTraffic = findViewById(R.id.chipTypeTraffic);
        chipTypeMedical = findViewById(R.id.chipTypeMedical);
        chipTypeFire = findViewById(R.id.chipTypeFire);
        chipTypeCrime = findViewById(R.id.chipTypeCrime);

        // Avatar click routes to profile
        findViewById(R.id.btnReportsTopAvatar).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Set initials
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
        adapter = new ReportAdapter(this);
        rvReports.setLayoutManager(new LinearLayoutManager(this));
        rvReports.setAdapter(adapter);
    }

    private void setupFilters() {
        chipAll.setOnClickListener(v -> selectStatus("ALL"));
        chipActive.setOnClickListener(v -> selectStatus("ACTIVE"));
        chipCoordinated.setOnClickListener(v -> selectStatus("COORDINATED"));
        chipInProgress.setOnClickListener(v -> selectStatus("IN_PROGRESS"));

        chipTypeAll.setOnClickListener(v -> selectType("ALL"));
        chipTypeTraffic.setOnClickListener(v -> selectType("TRAFFIC"));
        chipTypeMedical.setOnClickListener(v -> selectType("MEDICAL"));
        chipTypeFire.setOnClickListener(v -> selectType("FIRE"));
        chipTypeCrime.setOnClickListener(v -> selectType("CRIME"));

        findViewById(R.id.btnReportsFilter).setOnClickListener(v -> showCategoryFilterDialog());
    }

    private void selectStatus(String status) {
        selectedStatus = status;
        updateStatusChipStyles();
        applyFilters();
    }

    private void updateStatusChipStyles() {
        setChipStyle(chipAll, "ALL".equals(selectedStatus));
        setChipStyle(chipActive, "ACTIVE".equals(selectedStatus));
        setChipStyle(chipCoordinated, "COORDINATED".equals(selectedStatus));
        setChipStyle(chipInProgress, "IN_PROGRESS".equals(selectedStatus));
    }

    private void selectType(String type) {
        selectedType = type;
        setChipStyle(chipTypeAll, "ALL".equals(selectedType));
        setChipStyle(chipTypeTraffic, "TRAFFIC".equals(selectedType));
        setChipStyle(chipTypeMedical, "MEDICAL".equals(selectedType));
        setChipStyle(chipTypeFire, "FIRE".equals(selectedType));
        setChipStyle(chipTypeCrime, "CRIME".equals(selectedType));
        applyFilters();
    }

    private void setChipStyle(TextView chip, boolean isSelected) {
        if (isSelected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected);
            chip.setTextColor(Color.WHITE);
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            chip.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    private void showCategoryFilterDialog() {
        String[] types = {"All Categories", "Traffic", "Medical", "Fire & Smoke", "Crime", "Infrastructure", "Other"};
        new AlertDialog.Builder(this)
                .setTitle("Filter by Category")
                .setItems(types, (dialog, which) -> {
                    switch (which) {
                        case 0: selectType("ALL"); break;
                        case 1: selectType("TRAFFIC"); break;
                        case 2: selectType("MEDICAL"); break;
                        case 3: selectType("FIRE"); break;
                        case 4: selectType("CRIME"); break;
                        case 5: selectType("INFRASTRUCTURE"); break;
                        case 6: selectType("OTHER"); break;
                    }
                })
                .show();
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupNewReportButton() {
        findViewById(R.id.btnNewIncidentReport).setOnClickListener(v -> {
            Intent intent = new Intent(this, com.kuatkuat.first.ui.report.wizard.ReportWizardActivity.class);
            startActivity(intent);
        });
    }

    private void loadReports() {
        progressLoading.setVisibility(View.VISIBLE);
        reportRepository.listenReports(new ReportRepository.ReportsCallback() {
            @Override
            public void onSuccess(List<Report> reports) {
                progressLoading.setVisibility(View.GONE);
                allReports.clear();
                if (reports != null) {
                    allReports.addAll(reports);
                }
                updateStats();
                applyFilters();
            }

            @Override
            public void onError(Exception e) {
                progressLoading.setVisibility(View.GONE);
                applyFilters();
            }
        });
    }

    private void updateStats() {
        int active = 0;
        int resolved = 0;
        int verifiedOrLater = 0;
        int coordinated = 0;
        int inProgress = 0;

        for (Report r : allReports) {
            String s = r.getStatus() != null ? r.getStatus().toLowerCase() : "";
            if (r.isActive()) {
                active++;
            }
            if ("resolved".equals(s)) {
                resolved++;
            }
            if ("assistance_dispatched".equals(s) || "coordinated".equals(s)) {
                coordinated++;
            }
            if ("in_progress".equals(s)) {
                inProgress++;
            }
            if ("verified".equals(s) || "assistance_dispatched".equals(s) || "in_progress".equals(s) || "resolved".equals(s)) {
                verifiedOrLater++;
            }
        }

        tvActiveCount.setText(String.valueOf(active));
        tvResolvedCount.setText(String.valueOf(resolved));

        double precision = allReports.isEmpty() ? 100.0 : ((double) verifiedOrLater / allReports.size()) * 100.0;
        tvPrecisionPercent.setText(String.format(Locale.US, "%.1f%%", precision));

        chipAll.setText("ALL (" + allReports.size() + ")");
        chipActive.setText("ACTIVE (" + active + ")");
        chipCoordinated.setText("COORDINATED" + (coordinated > 0 ? " (" + coordinated + ")" : ""));
        chipInProgress.setText("IN PROGRESS" + (inProgress > 0 ? " (" + inProgress + ")" : ""));
    }

    private void applyFilters() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
        List<Report> filtered = new ArrayList<>();

        for (Report r : allReports) {
            String status = r.getStatus() != null ? r.getStatus().toLowerCase() : "";
            String category = r.getCategory() != null ? r.getCategory().toLowerCase() : "";

            // Status filter
            boolean statusMatch;
            switch (selectedStatus) {
                case "ACTIVE":
                    statusMatch = r.isActive();
                    break;
                case "COORDINATED":
                    statusMatch = "assistance_dispatched".equals(status) || "coordinated".equals(status);
                    break;
                case "IN_PROGRESS":
                    statusMatch = "in_progress".equals(status);
                    break;
                case "ALL":
                default:
                    statusMatch = true;
                    break;
            }
            if (!statusMatch) continue;

            // Type filter
            boolean typeMatch = "ALL".equals(selectedType) || category.equalsIgnoreCase(selectedType);
            if (!typeMatch) continue;

            // Search query filter (title, reportCode, locationText)
            if (!query.isEmpty()) {
                boolean matchesTitle = r.getTitle() != null && r.getTitle().toLowerCase().contains(query);
                boolean matchesCode = r.getReportCode() != null && r.getReportCode().toLowerCase().contains(query);
                boolean matchesLoc = r.getLocationText() != null && r.getLocationText().toLowerCase().contains(query);
                if (!matchesTitle && !matchesCode && !matchesLoc) {
                    continue;
                }
            }

            filtered.add(r);
        }

        adapter.setReports(filtered);
        layoutEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setup(this, BottomNavHelper.Tab.REPORTS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        reportRepository.removeListener();
    }
}
