package com.kuatkuat.first.ui.tracking;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;

import com.google.firebase.Timestamp;
import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.data.repository.ReportRepository;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.home.HomeActivity;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.StatusMapper;
import com.kuatkuat.first.utils.TimeUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class ReportTrackingActivity extends BaseActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";

    private ProgressBar progressBar;
    private View layoutError;
    private TextView tvErrorMessage;
    private View layoutContent;

    private TextView tvReportCode;
    private TextView tvStatusPill;
    private TextView tvReportTitle;
    private TextView tvReportTime;
    private TextView tvReportAddress;
    private MapView mapViewLite;
    private View tvMapFallback;
    private MapLibreMap mapLibreMap;

    private TextView tvStepCounter;
    private LinearLayout layoutStep3AlertBox;
    private LinearLayout layoutRejectedBox;
    private TextView tvRejectedReason;
    private LinearLayout layoutAwaitingInfoBox;

    // Steps UI references
    private ImageView dotStep1, dotStep2, dotStep3, dotStep4, dotStep5, dotStep6;
    private View lineStep1, lineStep2, lineStep3, lineStep4, lineStep5;
    private TextView tvTimeStep1, tvTimeStep2, tvTimeStep3;
    private TextView tvBadgeStep3, tvBadgeStep4, tvBadgeStep5, tvBadgeStep6;

    private TextView tvDispatcherName;
    private TextView tvDispatcherRole;
    private TextView tvGuidanceText;

    private ReportRepository reportRepository;
    private String reportId;
    private Report currentReport;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapLibre.getInstance(this);
        setContentView(R.layout.activity_report_tracking);

        reportRepository = new ReportRepository();
        reportId = getIntent().getStringExtra(EXTRA_REPORT_ID);

        initViews(savedInstanceState);
        loadReportData();
    }

    private void initViews(@Nullable Bundle savedInstanceState) {
        progressBar = findViewById(R.id.progressTrackLoading);
        layoutError = findViewById(R.id.layoutTrackError);
        tvErrorMessage = findViewById(R.id.tvTrackErrorMessage);
        layoutContent = findViewById(R.id.layoutTrackContent);

        tvReportCode = findViewById(R.id.tvTrackReportCode);
        tvStatusPill = findViewById(R.id.tvTrackStatusPill);
        tvReportTitle = findViewById(R.id.tvTrackReportTitle);
        tvReportTime = findViewById(R.id.tvTrackReportTime);
        tvReportAddress = findViewById(R.id.tvTrackReportAddress);
        mapViewLite = findViewById(R.id.mapViewTrackLite);
        tvMapFallback = findViewById(R.id.tvTrackMapFallback);

        tvStepCounter = findViewById(R.id.tvTrackStepCounter);
        layoutStep3AlertBox = findViewById(R.id.layoutStep3AlertBox);
        layoutRejectedBox = findViewById(R.id.layoutRejectedBox);
        tvRejectedReason = findViewById(R.id.tvRejectedReason);
        layoutAwaitingInfoBox = findViewById(R.id.layoutAwaitingInfoBox);

        dotStep1 = findViewById(R.id.dotStep1);
        dotStep2 = findViewById(R.id.dotStep2);
        dotStep3 = findViewById(R.id.dotStep3);
        dotStep4 = findViewById(R.id.dotStep4);
        dotStep5 = findViewById(R.id.dotStep5);
        dotStep6 = findViewById(R.id.dotStep6);

        lineStep1 = findViewById(R.id.lineStep1);
        lineStep2 = findViewById(R.id.lineStep2);
        lineStep3 = findViewById(R.id.lineStep3);
        lineStep4 = findViewById(R.id.lineStep4);
        lineStep5 = findViewById(R.id.lineStep5);

        tvTimeStep1 = findViewById(R.id.tvTimeStep1);
        tvTimeStep2 = findViewById(R.id.tvTimeStep2);
        tvTimeStep3 = findViewById(R.id.tvTimeStep3);

        tvBadgeStep3 = findViewById(R.id.tvBadgeStep3);
        tvBadgeStep4 = findViewById(R.id.tvBadgeStep4);
        tvBadgeStep5 = findViewById(R.id.tvBadgeStep5);
        tvBadgeStep6 = findViewById(R.id.tvBadgeStep6);

        tvDispatcherName = findViewById(R.id.tvDispatcherName);
        tvDispatcherRole = findViewById(R.id.tvDispatcherRole);
        tvGuidanceText = findViewById(R.id.tvTrackGuidanceText);

        findViewById(R.id.btnTrackBack).setOnClickListener(v -> finish());

        try {
            mapViewLite.onCreate(savedInstanceState);
            mapViewLite.getMapAsync(map -> {
                mapLibreMap = map;
                mapLibreMap.setStyle(new Style.Builder().fromUri("asset://osm_style.json"), style -> {
                    mapLibreMap.getUiSettings().setAllGesturesEnabled(false);
                    mapLibreMap.getUiSettings().setCompassEnabled(false);
                    mapLibreMap.getUiSettings().setAttributionEnabled(true);
                    if (currentReport != null) {
                        updateMapMarker(currentReport.getLatitude(), currentReport.getLongitude());
                    }
                });
            });
        } catch (Exception e) {
            mapViewLite.setVisibility(View.GONE);
            tvMapFallback.setVisibility(View.VISIBLE);
        }

        findViewById(R.id.btnTrackCallDispatcher).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + AppConfig.DISPATCH_PHONE));
            startActivity(intent);
        });

        findViewById(R.id.btnTrackShare).setOnClickListener(v -> {
            if (currentReport == null) return;
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            String msg = "Pelacakan Laporan FIRST\nKode: " + currentReport.getReportCode() +
                    "\nStatus: " + currentReport.getStatus() +
                    "\nLokasi: " + currentReport.getLocationText();
            sendIntent.putExtra(Intent.EXTRA_TEXT, msg);
            startActivity(Intent.createChooser(sendIntent, "Bagikan Status Laporan"));
        });

        findViewById(R.id.btnTrackReturnHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void loadReportData() {
        if (reportId == null || reportId.trim().isEmpty()) {
            reportId = "sample-rep-1"; // Fallback to first sample
        }

        progressBar.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);

        reportRepository.listenReportById(reportId, new ReportRepository.SingleReportCallback() {
            @Override
            public void onSuccess(Report report) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                layoutContent.setVisibility(View.VISIBLE);
                renderReport(report);
            }

            @Override
            public void onError(Exception e) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                layoutError.setVisibility(View.VISIBLE);
                tvErrorMessage.setText("Gagal memuat status pelacakan: " + e.getMessage());
            }
        });
    }

    private void renderReport(Report report) {
        currentReport = report;

        tvReportCode.setText("#" + (report.getReportCode() != null ? report.getReportCode() : "FR-0000"));
        tvReportTitle.setText(report.getTitle() != null ? report.getTitle() : "Laporan Darurat");

        // Status pill via StatusMapper
        StatusMapper.StatusInfo info = StatusMapper.map(this, report.getStatus());
        tvStatusPill.setText(info.displayLabel);
        tvStatusPill.setBackgroundColor(info.pillBgColor);
        tvStatusPill.setTextColor(info.pillTextColor);

        // Report Time & Address
        String relTime = report.getCreatedAt() != null ? TimeUtils.formatRelative(report.getCreatedAt()) : "Baru saja";
        tvReportTime.setText("Dilaporkan: " + relTime);
        tvReportAddress.setText(report.getLocationText() != null ? report.getLocationText() : "Lokasi dilaporkan");

        updateMapMarker(report.getLatitude(), report.getLongitude());
        renderStepper(report);
        renderDispatcher(report);
        renderGuidance(report);
    }

    private void updateMapMarker(double lat, double lng) {
        if (mapLibreMap != null) {
            if (lat != 0.0 && lng != 0.0) {
                LatLng pos = new LatLng(lat, lng);
                mapLibreMap.clear();
                mapLibreMap.addMarker(new MarkerOptions().position(pos).title("TKP Laporan"));
                mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15.0));
                mapViewLite.setVisibility(View.VISIBLE);
                tvMapFallback.setVisibility(View.GONE);
            } else {
                mapLibreMap.clear();
                mapViewLite.setVisibility(View.GONE);
                tvMapFallback.setVisibility(View.VISIBLE);
            }
        }
    }

    private void renderStepper(Report report) {
        String status = report.getStatus() != null ? report.getStatus().toLowerCase() : "submitted";
        int activeStep = mapStatusToStep(status);
        tvStepCounter.setText("Langkah " + activeStep + " dari 6");

        // Special states
        if ("rejected".equals(status) || "dismissed".equals(status)) {
            layoutRejectedBox.setVisibility(View.VISIBLE);
            tvRejectedReason.setText(report.getRejectionReason() != null ? report.getRejectionReason() : "Laporan ditolak oleh dispatcher.");
        } else {
            layoutRejectedBox.setVisibility(View.GONE);
        }

        if ("awaiting_information".equals(status)) {
            layoutAwaitingInfoBox.setVisibility(View.VISIBLE);
        } else {
            layoutAwaitingInfoBox.setVisibility(View.GONE);
        }

        layoutStep3AlertBox.setVisibility(activeStep == 3 ? View.VISIBLE : View.GONE);

        // Stepper dots and lines
        int blueColor = ContextCompat.getColor(this, R.color.primary_blue);
        int grayColor = ContextCompat.getColor(this, R.color.text_muted);
        int grayLineColor = ContextCompat.getColor(this, R.color.surface_card_stroke);

        setStepVisual(dotStep1, lineStep1, tvTimeStep1, null, 1, activeStep, blueColor, grayColor, grayLineColor, report);
        setStepVisual(dotStep2, lineStep2, tvTimeStep2, null, 2, activeStep, blueColor, grayColor, grayLineColor, report);
        setStepVisual(dotStep3, lineStep3, tvTimeStep3, tvBadgeStep3, 3, activeStep, blueColor, grayColor, grayLineColor, report);
        setStepVisual(dotStep4, lineStep4, null, tvBadgeStep4, 4, activeStep, blueColor, grayColor, grayLineColor, report);
        setStepVisual(dotStep5, lineStep5, null, tvBadgeStep5, 5, activeStep, blueColor, grayColor, grayLineColor, report);
        setStepVisual(dotStep6, null, null, tvBadgeStep6, 6, activeStep, blueColor, grayColor, grayLineColor, report);
    }

    private int mapStatusToStep(String status) {
        switch (status) {
            case "submitted": return 1;
            case "taken":
            case "under_verification":
            case "triage_pending":
                return 2;
            case "verified": return 3;
            case "assistance_dispatched":
            case "coordinated":
                return 4;
            case "in_progress": return 5;
            case "resolved": return 6;
            default: return 1;
        }
    }

    private void setStepVisual(ImageView dot, @Nullable View line, @Nullable TextView tvTime,
                               @Nullable TextView tvBadge, int stepNumber, int activeStep,
                               int blueColor, int grayColor, int grayLineColor, Report report) {
        if (stepNumber < activeStep) {
            // Completed step
            dot.setImageResource(R.drawable.ic_security_check);
            dot.setColorFilter(blueColor);
            if (line != null) line.setBackgroundColor(blueColor);
            if (tvTime != null) {
                tvTime.setText(getStepTime(report, stepNumber));
            } else if (tvBadge != null) {
                tvBadge.setText(getStepTime(report, stepNumber));
                tvBadge.setTextColor(grayColor);
            }
        } else if (stepNumber == activeStep) {
            // Current active step
            dot.setImageResource(R.drawable.bg_indicator_active);
            dot.setColorFilter(blueColor);
            if (line != null) line.setBackgroundColor(grayLineColor);
            if (tvBadge != null) {
                tvBadge.setVisibility(View.VISIBLE);
                tvBadge.setText("Aktif");
                tvBadge.setTextColor(blueColor);
            }
            if (tvTime != null) {
                tvTime.setText(getStepTime(report, stepNumber));
            }
        } else {
            // Future step
            dot.setImageResource(R.drawable.bg_indicator_inactive);
            dot.setColorFilter(grayColor);
            if (line != null) line.setBackgroundColor(grayLineColor);
            if (tvBadge != null) {
                tvBadge.setVisibility(View.VISIBLE);
                tvBadge.setText(stepNumber == 6 ? "Tahap Akhir" : "Menunggu");
                tvBadge.setTextColor(grayColor);
            }
            if (tvTime != null) {
                tvTime.setText("-");
            }
        }
    }

    private String getStepTime(Report report, int stepNumber) {
        Map<String, Object> st = report.getStatusTimes();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm 'WIB'", Locale.US);

        if (st != null) {
            String key = stepNumber == 1 ? "submitted" :
                    stepNumber == 2 ? "under_verification" :
                            stepNumber == 3 ? "verified" :
                                    stepNumber == 4 ? "assistance_dispatched" :
                                            stepNumber == 5 ? "in_progress" : "resolved";
            Object val = st.get(key);
            if (val instanceof Timestamp) {
                return sdf.format(((Timestamp) val).toDate());
            } else if (val instanceof Date) {
                return sdf.format((Date) val);
            }
        }

        if (report.getCreatedAt() != null && stepNumber <= 2) {
            return sdf.format(report.getCreatedAt().toDate());
        }
        return "-";
    }

    private void renderDispatcher(Report report) {
        if (report.getAssignedUnitText() != null && !report.getAssignedUnitText().trim().isEmpty()) {
            tvDispatcherName.setText(report.getAssignedUnitText());
            tvDispatcherRole.setText("Unit Lapangan Terkoordinasi");
        } else {
            tvDispatcherName.setText(R.string.track_dispatcher_default);
            tvDispatcherRole.setText(R.string.track_dispatcher_sub);
        }
    }

    private void renderGuidance(Report report) {
        String cat = report.getCategory() != null ? report.getCategory().toLowerCase() : "";
        switch (cat) {
            case "traffic":
                tvGuidanceText.setText("Tetap berada di area aman atau trotoar. Jangan memindahkan kendaraan terlibat tabrakan kecuali mengancam keselamatan pengguna jalan lain.");
                break;
            case "medical":
                tvGuidanceText.setText("Periksa respon korban dan pastikan jalur pernapasan terbuka. Jangan berikan makanan atau minuman jika korban mengalami penurunan kesadaran.");
                break;
            case "fire":
                tvGuidanceText.setText("Evakuasi segera ke titik kumpul berlawanan arah hembusan angin. Hindari menghirup asap tebal dengan menggunakan kain basah.");
                break;
            case "crime":
                tvGuidanceText.setText("Utamakan perlindungan diri Anda. Jangan mencoba melawan pelaku secara fisik dan jangan menyentuh barang-barang di sekitar TKP.");
                break;
            case "disaster":
                tvGuidanceText.setText("Waspadai reruntuhan atau kabel listrik yang terputus. Bergeraklah ke tempat terbuka yang stabil.");
                break;
            default:
                tvGuidanceText.setText(R.string.track_guidance_generic);
                break;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapViewLite != null) mapViewLite.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        reportRepository.removeListener();
        if (mapLibreMap != null) mapLibreMap.clear();
        if (mapViewLite != null) mapViewLite.onDestroy();
    }

    @Override public void onStart() { super.onStart(); if (mapViewLite != null) mapViewLite.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapViewLite != null) mapViewLite.onResume(); }
    @Override public void onPause() { if (mapViewLite != null) mapViewLite.onPause(); super.onPause(); }
    @Override public void onStop() { if (mapViewLite != null) mapViewLite.onStop(); super.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapViewLite != null) mapViewLite.onLowMemory(); }
}
