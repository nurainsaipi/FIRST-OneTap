package com.kuatkuat.first.ui.sos;

import android.Manifest;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.data.repository.ReportRepository;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.tracking.ReportTrackingActivity;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.LocationHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SosConfirmActivity extends BaseActivity {

    private TextView tvSosGpsCoords;
    private TextView tvSosGpsAccuracy;
    private TextView tvSosBtnText;
    private View btnSosSubmitManual;
    private View btnSosCancel;
    private View btnSosCall112;
    private View btnSosTrackIncident;

    // Step Containers & Step Navigation
    private View layoutSosStep1Category;
    private View layoutSosStep2Agency;
    private View btnSosGoToStep2;
    private View btnSosBackToStep1;
    private View btnSosCancel2;
    private TextView tvSosStep2CategorySummary;

    // Category Views
    private View cardCatFire, cardCatCrime, cardCatTraffic, cardCatMedical, cardCatDisaster;
    private ImageView ivCatFireIcon, ivCatCrimeIcon, ivCatTrafficIcon, ivCatMedicalIcon, ivCatDisasterIcon;
    private TextView tvCatFireLabel, tvCatCrimeLabel, tvCatTrafficLabel, tvCatMedicalLabel, tvCatDisasterLabel;

    // Agency Views
    private View cardAgencyFire, cardAgencyPolice, cardAgencyHospital;
    private CheckBox cbAgencyFire, cbAgencyPolice, cbAgencyHospital;
    private TextView badgeRecFire, badgeRecPolice, badgeRecHospital;

    private LocationHelper locationHelper;
    private ReportRepository reportRepository;

    @Nullable
    private Location detectedLocation;
    private boolean isSubmitted = false;
    private String submittedReportId = null;

    // Selected state
    private String selectedCategory = "fire";
    private final Set<String> selectedAgencies = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sos_confirm);

        locationHelper = new LocationHelper(this);
        reportRepository = new ReportRepository();

        initViews();
        setupBackPress();
        setupCategoryListeners();
        setupAgencyListeners();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !locationHelper.hasLocationPermission()) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 2001);
        }

        fetchRealLocation();

        // Default: Kebakaran (rekomendasi: Damkar)
        selectCategory("fire");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 2001) {
            fetchRealLocation();
        }
    }

    private void initViews() {
        tvSosGpsCoords = findViewById(R.id.tvSosGpsCoords);
        tvSosGpsAccuracy = findViewById(R.id.tvSosGpsAccuracy);
        tvSosBtnText = findViewById(R.id.tvSosBtnText);
        btnSosSubmitManual = findViewById(R.id.btnSosSubmitManual);
        btnSosCancel = findViewById(R.id.btnSosCancel);
        btnSosCall112 = findViewById(R.id.btnSosCall112);
        btnSosTrackIncident = findViewById(R.id.btnSosTrackIncident);

        // Step Containers & Controls
        layoutSosStep1Category = findViewById(R.id.layoutSosStep1Category);
        layoutSosStep2Agency = findViewById(R.id.layoutSosStep2Agency);
        btnSosGoToStep2 = findViewById(R.id.btnSosGoToStep2);
        btnSosBackToStep1 = findViewById(R.id.btnSosBackToStep1);
        btnSosCancel2 = findViewById(R.id.btnSosCancel2);
        tvSosStep2CategorySummary = findViewById(R.id.tvSosStep2CategorySummary);

        if (btnSosGoToStep2 != null) {
            btnSosGoToStep2.setOnClickListener(v -> goToStep2());
        }
        if (btnSosBackToStep1 != null) {
            btnSosBackToStep1.setOnClickListener(v -> goToStep1());
        }
        if (btnSosCancel2 != null) {
            btnSosCancel2.setOnClickListener(v -> finish());
        }

        // Categories
        cardCatFire = findViewById(R.id.cardSosCatFire);
        cardCatCrime = findViewById(R.id.cardSosCatCrime);
        cardCatTraffic = findViewById(R.id.cardSosCatTraffic);
        cardCatMedical = findViewById(R.id.cardSosCatMedical);
        cardCatDisaster = findViewById(R.id.cardSosCatDisaster);

        ivCatFireIcon = findViewById(R.id.ivCatFireIcon);
        ivCatCrimeIcon = findViewById(R.id.ivCatCrimeIcon);
        ivCatTrafficIcon = findViewById(R.id.ivCatTrafficIcon);
        ivCatMedicalIcon = findViewById(R.id.ivCatMedicalIcon);
        ivCatDisasterIcon = findViewById(R.id.ivCatDisasterIcon);

        tvCatFireLabel = findViewById(R.id.tvCatFireLabel);
        tvCatCrimeLabel = findViewById(R.id.tvCatCrimeLabel);
        tvCatTrafficLabel = findViewById(R.id.tvCatTrafficLabel);
        tvCatMedicalLabel = findViewById(R.id.tvCatMedicalLabel);
        tvCatDisasterLabel = findViewById(R.id.tvCatDisasterLabel);

        // Agencies
        cardAgencyFire = findViewById(R.id.cardSosAgencyFire);
        cardAgencyPolice = findViewById(R.id.cardSosAgencyPolice);
        cardAgencyHospital = findViewById(R.id.cardSosAgencyHospital);

        cbAgencyFire = findViewById(R.id.cbSosAgencyFire);
        cbAgencyPolice = findViewById(R.id.cbSosAgencyPolice);
        cbAgencyHospital = findViewById(R.id.cbSosAgencyHospital);

        badgeRecFire = findViewById(R.id.badgeRecFire);
        badgeRecPolice = findViewById(R.id.badgeRecPolice);
        badgeRecHospital = findViewById(R.id.badgeRecHospital);

        btnSosCancel.setOnClickListener(v -> finish());

        btnSosSubmitManual.setOnClickListener(v -> {
            if (!isSubmitted) {
                triggerSosSubmission();
            }
        });

        btnSosCall112.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + AppConfig.DISPATCH_PHONE));
            startActivity(dialIntent);
        });

        btnSosTrackIncident.setOnClickListener(v -> {
            if (submittedReportId != null) {
                Intent trackIntent = new Intent(this, ReportTrackingActivity.class);
                trackIntent.putExtra(ReportTrackingActivity.EXTRA_REPORT_ID, submittedReportId);
                startActivity(trackIntent);
                finish();
            }
        });
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (layoutSosStep2Agency != null && layoutSosStep2Agency.getVisibility() == View.VISIBLE) {
                    goToStep1();
                } else {
                    finish();
                }
            }
        });
    }

    private void goToStep2() {
        if (layoutSosStep1Category != null) layoutSosStep1Category.setVisibility(View.GONE);
        if (layoutSosStep2Agency != null) {
            layoutSosStep2Agency.setVisibility(View.VISIBLE);
            layoutSosStep2Agency.scrollTo(0, 0);
        }
    }

    private void goToStep1() {
        if (layoutSosStep2Agency != null) layoutSosStep2Agency.setVisibility(View.GONE);
        if (layoutSosStep1Category != null) {
            layoutSosStep1Category.setVisibility(View.VISIBLE);
            layoutSosStep1Category.scrollTo(0, 0);
        }
    }

    private void setupCategoryListeners() {
        cardCatFire.setOnClickListener(v -> {
            selectCategory("fire");
            cardCatFire.postDelayed(this::goToStep2, 180);
        });
        cardCatCrime.setOnClickListener(v -> {
            selectCategory("crime");
            cardCatCrime.postDelayed(this::goToStep2, 180);
        });
        cardCatTraffic.setOnClickListener(v -> {
            selectCategory("traffic");
            cardCatTraffic.postDelayed(this::goToStep2, 180);
        });
        cardCatMedical.setOnClickListener(v -> {
            selectCategory("medical");
            cardCatMedical.postDelayed(this::goToStep2, 180);
        });
        cardCatDisaster.setOnClickListener(v -> {
            selectCategory("disaster");
            cardCatDisaster.postDelayed(this::goToStep2, 180);
        });
    }

    private void setupAgencyListeners() {
        cardAgencyFire.setOnClickListener(v -> toggleAgency("fire_department"));
        cardAgencyPolice.setOnClickListener(v -> toggleAgency("police"));
        cardAgencyHospital.setOnClickListener(v -> toggleAgency("hospital"));
    }

    private void selectCategory(String category) {
        selectedCategory = category;

        // Reset visual kategori
        resetCategoryCard(cardCatFire, tvCatFireLabel);
        resetCategoryCard(cardCatCrime, tvCatCrimeLabel);
        resetCategoryCard(cardCatTraffic, tvCatTrafficLabel);
        resetCategoryCard(cardCatMedical, tvCatMedicalLabel);
        resetCategoryCard(cardCatDisaster, tvCatDisasterLabel);

        // Highlight kategori terpilih
        switch (category) {
            case "fire":
                highlightCategoryCard(cardCatFire, tvCatFireLabel);
                break;
            case "crime":
                highlightCategoryCard(cardCatCrime, tvCatCrimeLabel);
                break;
            case "traffic":
                highlightCategoryCard(cardCatTraffic, tvCatTrafficLabel);
                break;
            case "medical":
                highlightCategoryCard(cardCatMedical, tvCatMedicalLabel);
                break;
            case "disaster":
                highlightCategoryCard(cardCatDisaster, tvCatDisasterLabel);
                break;
        }

        updateCategorySummary(category);
        applyRecommendations(category);
    }

    private void updateCategorySummary(String category) {
        if (tvSosStep2CategorySummary == null) return;
        String name;
        switch (category) {
            case "fire": name = "🔥 Kebakaran"; break;
            case "crime": name = "🛡️ Kejahatan"; break;
            case "traffic": name = "🚗 Kecelakaan"; break;
            case "medical": name = "❤️ Medis"; break;
            case "disaster": name = "🌊 Bencana Alam"; break;
            default: name = "Darurat"; break;
        }
        tvSosStep2CategorySummary.setText("Kejadian: " + name);
    }

    private void resetCategoryCard(View card, TextView label) {
        card.setBackgroundResource(R.drawable.bg_sos_card_big_unselected);
        label.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        label.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void highlightCategoryCard(View card, TextView label) {
        card.setBackgroundResource(R.drawable.bg_sos_card_big_selected);
        label.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
        label.setTypeface(null, android.graphics.Typeface.BOLD);
    }

    private void applyRecommendations(String category) {
        // Tentukan rekomendasi
        List<String> recommended = new ArrayList<>();
        switch (category) {
            case "fire":
                recommended.add("fire_department");
                break;
            case "crime":
                recommended.add("police");
                break;
            case "traffic":
                recommended.add("police");
                recommended.add("hospital");
                break;
            case "medical":
                recommended.add("hospital");
                break;
            case "disaster":
                recommended.add("fire_department");
                recommended.add("police");
                recommended.add("hospital");
                break;
        }

        // Update badge rekomendasi
        badgeRecFire.setVisibility(recommended.contains("fire_department") ? View.VISIBLE : View.GONE);
        badgeRecPolice.setVisibility(recommended.contains("police") ? View.VISIBLE : View.GONE);
        badgeRecHospital.setVisibility(recommended.contains("hospital") ? View.VISIBLE : View.GONE);

        // Otomatis centang rekomendasi sebagai nilai awal (pengguna bebas mengubah)
        selectedAgencies.clear();
        selectedAgencies.addAll(recommended);
        updateAgenciesUI();
    }

    private void toggleAgency(String agency) {
        if (selectedAgencies.contains(agency)) {
            selectedAgencies.remove(agency);
        } else {
            selectedAgencies.add(agency);
        }
        updateAgenciesUI();
    }

    private void updateAgenciesUI() {
        // Fire Department
        boolean fireActive = selectedAgencies.contains("fire_department");
        cbAgencyFire.setChecked(fireActive);
        cardAgencyFire.setBackgroundResource(fireActive ? R.drawable.bg_sos_agency_selected : R.drawable.bg_sos_option_unselected);

        // Police
        boolean policeActive = selectedAgencies.contains("police");
        cbAgencyPolice.setChecked(policeActive);
        cardAgencyPolice.setBackgroundResource(policeActive ? R.drawable.bg_sos_agency_selected : R.drawable.bg_sos_option_unselected);

        // Hospital
        boolean hospitalActive = selectedAgencies.contains("hospital");
        cbAgencyHospital.setChecked(hospitalActive);
        cardAgencyHospital.setBackgroundResource(hospitalActive ? R.drawable.bg_sos_agency_selected : R.drawable.bg_sos_option_unselected);

        // Validasi tombol submit (minimal 1 instansi harus dipilih)
        if (selectedAgencies.isEmpty()) {
            btnSosSubmitManual.setEnabled(false);
            btnSosSubmitManual.setAlpha(0.5f);
            tvSosBtnText.setText("PILIH MINIMAL 1 INSTANSI");
        } else {
            btnSosSubmitManual.setEnabled(true);
            btnSosSubmitManual.setAlpha(1.0f);
            tvSosBtnText.setText("KIRIM LAPORAN SOS (" + selectedAgencies.size() + " INSTANSI)");
        }
    }

    private void fetchRealLocation() {
        locationHelper.getCurrentLocation(location -> {
            if (isDestroyed() || isFinishing()) return;
            detectedLocation = location;
            if (location != null) {
                tvSosGpsCoords.setText(String.format(Locale.US, "Lat: %.4f, Long: %.4f",
                        location.getLatitude(), location.getLongitude()));
                float acc = location.getAccuracy();
                if (acc > 0 && acc <= 20.0f) {
                    tvSosGpsAccuracy.setText(getString(R.string.sos_gps_accuracy_high, (int) acc));
                } else if (acc > 20.0f) {
                    tvSosGpsAccuracy.setText(getString(R.string.sos_gps_accuracy_neutral, (int) acc));
                }
                tvSosGpsAccuracy.setVisibility(View.VISIBLE);
            } else {
                tvSosGpsCoords.setText(R.string.sos_gps_unavailable);
                tvSosGpsAccuracy.setVisibility(View.GONE);
            }
        });
    }

    private void triggerSosSubmission() {
        if (isSubmitted) return;

        if (selectedAgencies.isEmpty()) {
            Toast.makeText(this, "Silakan pilih minimal satu instansi penanganan darurat.", Toast.LENGTH_SHORT).show();
            return;
        }

        isSubmitted = true;
        tvSosBtnText.setText("MENGIRIM LAPORAN SOS...");
        btnSosSubmitManual.setEnabled(false);

        Location loc = detectedLocation != null ? detectedLocation : LocationHelper.createDefaultLocation();
        Double lat = loc.getLatitude();
        Double lng = loc.getLongitude();
        Double acc = (double) loc.getAccuracy();
        boolean locAvailable = true;

        List<String> targetAgenciesList = new ArrayList<>(selectedAgencies);

        reportRepository.submitSos(
                selectedCategory,
                targetAgenciesList,
                lat,
                lng,
                acc,
                locAvailable,
                new ReportRepository.SubmitCallback() {
                    @Override
                    public void onSuccess(Report report) {
                        if (isDestroyed() || isFinishing()) return;
                        submittedReportId = report.getId() != null ? report.getId() : report.getReportCode();
                        String code = report.getReportCode() != null ? report.getReportCode() : "SOS-ACK";

                        tvSosBtnText.setText("SOS TERKIRIM (" + code + ")");
                        btnSosTrackIncident.setVisibility(View.VISIBLE);
                        btnSosSubmitManual.setVisibility(View.GONE);
                        btnSosCancel.setVisibility(View.GONE);

                        Toast.makeText(SosConfirmActivity.this, "Sinyal SOS berhasil dikirimkan ke " + targetAgenciesList.size() + " instansi.", Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(Exception e) {
                        if (isDestroyed() || isFinishing()) return;
                        isSubmitted = false;
                        tvSosBtnText.setText("KIRIM LAPORAN SOS");
                        btnSosSubmitManual.setEnabled(true);
                        Toast.makeText(SosConfirmActivity.this, "Gagal mengirim SOS: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );
    }
}
