package com.kuatkuat.first.ui.report.wizard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.core.content.ContextCompat;

import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.data.repository.ReportRepository;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.ui.tracking.ReportTrackingActivity;

public class ReportWizardActivity extends BaseActivity {
    private static final String TAG = "FIRST_SUBMIT_DEBUG";

    public static final String EXTRA_PRESELECTED_CATEGORY = "extra_preselected_category";
    public static final String EXTRA_START_STEP = "extra_start_step";

    private ReportDraftViewModel viewModel;
    private ReportRepository reportRepository;

    private TextView tvStepIndicator;
    private View progressSeg1, progressSeg2, progressSeg3, progressSeg4;
    private TextView btnPrev;
    private FrameLayout btnNext;
    private TextView tvNextText;

    private int currentStep = 1;
    private boolean isSubmitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_wizard);

        viewModel = new ViewModelProvider(this).get(ReportDraftViewModel.class);
        reportRepository = new ReportRepository();

        initViews();
        setupBackPress();
        handleIntentExtras();

        if (savedInstanceState == null) {
            int startStep = getIntent().getIntExtra(EXTRA_START_STEP, 1);
            showStep(startStep, false);
        }
    }

    private void initViews() {
        tvStepIndicator = findViewById(R.id.tvWizardStepIndicator);
        progressSeg1 = findViewById(R.id.progressSeg1);
        progressSeg2 = findViewById(R.id.progressSeg2);
        progressSeg3 = findViewById(R.id.progressSeg3);
        progressSeg4 = findViewById(R.id.progressSeg4);
        btnPrev = findViewById(R.id.btnWizardPrev);
        btnNext = findViewById(R.id.btnWizardNext);
        tvNextText = findViewById(R.id.tvWizardNextText);

        findViewById(R.id.btnWizardBack).setOnClickListener(v -> handleBackNavigation());
        btnPrev.setOnClickListener(v -> handleBackNavigation());

        btnNext.setOnClickListener(v -> {
            if (isSubmitting) return;
            handleNextStep();
        });
    }

    private void handleIntentExtras() {
        String preCat = getIntent().getStringExtra(EXTRA_PRESELECTED_CATEGORY);
        if (preCat != null && !preCat.isEmpty()) {
            String title = mapCategoryToLabel(preCat);
            viewModel.setCategory(preCat, title);
        }
    }

    private String mapCategoryToLabel(String cat) {
        switch (cat.toLowerCase()) {
            case "traffic": return getString(R.string.cat_traffic);
            case "medical": return getString(R.string.cat_medical);
            case "fire": return getString(R.string.cat_fire);
            case "crime": return getString(R.string.cat_crime);
            case "disaster": return getString(R.string.cat_disaster);
            case "other":
            default:
                return getString(R.string.cat_other);
        }
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    private void handleBackNavigation() {
        if (currentStep > 1) {
            showStep(currentStep - 1, true);
        } else {
            if (viewModel.hasAnyData()) {
                showDiscardDialog();
            } else {
                finish();
            }
        }
    }

    private void showDiscardDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.wizard_discard_title)
                .setMessage(R.string.wizard_discard_msg)
                .setPositiveButton(R.string.wizard_discard_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.wizard_discard_no, null)
                .show();
    }

    private void handleNextStep() {
        Log.d(TAG, "Next step button pressed, currentStep=" + currentStep);
        switch (currentStep) {
            case 1:
                if (!viewModel.isStep1Valid()) {
                    Toast.makeText(this, "Silakan pilih salah satu kategori insiden", Toast.LENGTH_SHORT).show();
                    return;
                }
                showStep(2, false);
                break;
            case 2:
                if (!viewModel.isStep2Valid()) {
                    Toast.makeText(this, "Deskripsi situasi minimal 10 karakter", Toast.LENGTH_SHORT).show();
                    return;
                }
                showStep(3, false);
                break;
            case 3:
                showStep(4, false);
                break;
            case 4:
                Log.d(TAG, "Submit button invoked from Step 4");
                if (!viewModel.isStep4Valid()) {
                    Toast.makeText(this, "Titik lokasi insiden wajib ditentukan", Toast.LENGTH_SHORT).show();
                    return;
                }
                submitFinalReport();
                break;
        }
    }

    private void showStep(int step, boolean isBackward) {
        currentStep = step;
        tvStepIndicator.setText(getString(R.string.wizard_step_format, currentStep));

        // Update 4 progress segments
        int activeColor = ContextCompat.getColor(this, R.color.primary_blue);
        int inactiveColor = ContextCompat.getColor(this, R.color.surface_card_stroke);

        progressSeg1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(step >= 1 ? activeColor : inactiveColor));
        progressSeg2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(step >= 2 ? activeColor : inactiveColor));
        progressSeg3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(step >= 3 ? activeColor : inactiveColor));
        progressSeg4.setBackgroundTintList(android.content.res.ColorStateList.valueOf(step >= 4 ? activeColor : inactiveColor));

        // Update button visibility & label
        btnPrev.setVisibility(currentStep > 1 ? View.VISIBLE : View.GONE);
        if (currentStep == 4) {
            tvNextText.setText(R.string.wizard_btn_submit);
        } else {
            tvNextText.setText(R.string.wizard_btn_next);
        }

        // Swap Fragment with slide transition (previous step is completely replaced)
        Fragment fragment;
        switch (step) {
            case 2: fragment = new Step2DescriptionFragment(); break;
            case 3: fragment = new Step3MediaFragment(); break;
            case 4: fragment = new Step4LocationFragment(); break;
            case 1:
            default:
                fragment = new Step1CategoryFragment();
                break;
        }

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        if (isBackward) {
            ft.setCustomAnimations(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        } else {
            ft.setCustomAnimations(R.anim.fragment_slide_in_right, R.anim.fragment_slide_out_left);
        }
        ft.replace(R.id.fragmentContainerWizard, fragment);
        ft.commit();
    }

    private void submitFinalReport() {
        Log.d(TAG, "submitFinalReport() start");
        isSubmitting = true;
        tvNextText.setText(R.string.wizard_btn_submitting);
        btnNext.setEnabled(false);

        Report draft = viewModel.buildReportDraft(this);
        Log.d(TAG, "Report draft built: title=" + draft.getTitle());
        reportRepository.submitReport(draft, new ReportRepository.SubmitCallback() {
            @Override
            public void onSuccess(Report report) {
                Log.d(TAG, "Report submit SUCCESS, id=" + report.getId());
                isSubmitting = false;
                Toast.makeText(ReportWizardActivity.this, "Laporan Darurat Berhasil Dikirim", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ReportWizardActivity.this, ReportTrackingActivity.class);
                intent.putExtra(ReportTrackingActivity.EXTRA_REPORT_ID, report.getId() != null ? report.getId() : report.getReportCode());
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Report submit ERROR", e);
                isSubmitting = false;
                tvNextText.setText(R.string.wizard_btn_submit);
                btnNext.setEnabled(true);
                Toast.makeText(ReportWizardActivity.this, "Gagal mengirim laporan: " + e.getMessage() + ". Silakan coba lagi.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
