package com.kuatkuat.first.ui.report.wizard;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kuatkuat.first.R;

import java.util.ArrayList;
import java.util.Locale;

public class Step2DescriptionFragment extends Fragment {

    private ReportDraftViewModel viewModel;
    private EditText etDescription;
    private FrameLayout btnMic;
    private LinearLayout layoutSpeechActive;
    private TextView tvPartialResult;
    private ImageView btnStopSpeech;
    private TextView tvCharCounter;
    private TextView tvDisclaimer;

    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;

    private final ActivityResultLauncher<String> requestAudioPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startSpeechToText();
                } else {
                    Toast.makeText(requireContext(), "Izin mikrofon diperlukan untuk pengenalan suara", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> speechFallbackLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String spoken = matches.get(0);
                        String current = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
                        if (!current.isEmpty()) {
                            etDescription.setText(current + " " + spoken);
                        } else {
                            etDescription.setText(spoken);
                        }
                        etDescription.setSelection(etDescription.getText().length());
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wizard_step2, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ReportDraftViewModel.class);

        initViews(view);
        setupTextWatcher();
        setupSpeechRecognizer();

        String existingDesc = viewModel.getDescription().getValue();
        if (existingDesc != null && !existingDesc.isEmpty()) {
            etDescription.setText(existingDesc);
            etDescription.setSelection(existingDesc.length());
        }
    }

    private void initViews(View view) {
        etDescription = view.findViewById(R.id.etWizardDescription);
        btnMic = view.findViewById(R.id.btnWizardMic);
        layoutSpeechActive = view.findViewById(R.id.layoutSpeechRecognitionActive);
        tvPartialResult = view.findViewById(R.id.tvSpeechPartialResult);
        btnStopSpeech = view.findViewById(R.id.btnStopSpeech);
        tvCharCounter = view.findViewById(R.id.tvDescCharCounter);
        tvDisclaimer = view.findViewById(R.id.tvSpeechDisclaimer);

        btnMic.setOnClickListener(v -> handleMicClick());
        btnStopSpeech.setOnClickListener(v -> stopSpeechToText());
    }

    private void setupTextWatcher() {
        etDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.toString().trim().length() : 0;
                viewModel.setDescription(s != null ? s.toString() : "");
                tvCharCounter.setText(len + "/10 karakter minimum");
                if (len >= 10) {
                    tvCharCounter.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_blue));
                } else {
                    tvCharCounter.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSpeechRecognizer() {
        btnMic.setVisibility(View.VISIBLE);
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            // SpeechRecognizer service is not bound directly; fallback intent will be used
            return;
        }

        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {}

                @Override
                public void onBeginningOfSpeech() {
                    layoutSpeechActive.setVisibility(View.VISIBLE);
                    tvPartialResult.setText(getString(R.string.wizard_listening));
                }

                @Override
                public void onRmsChanged(float rmsdB) {}

                @Override
                public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {
                    isListening = false;
                }

                @Override
                public void onError(int error) {
                    isListening = false;
                    layoutSpeechActive.setVisibility(View.GONE);
                }

                @Override
                public void onResults(Bundle results) {
                    isListening = false;
                    layoutSpeechActive.setVisibility(View.GONE);
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String spoken = matches.get(0);
                        String current = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
                        if (!current.isEmpty()) {
                            etDescription.setText(current + " " + spoken);
                        } else {
                            etDescription.setText(spoken);
                        }
                        etDescription.setSelection(etDescription.getText().length());
                    }
                }

                @Override
                public void onPartialResults(Bundle partialResults) {
                    ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        tvPartialResult.setText("Mendengarkan: \"" + matches.get(0) + "...\"");
                    }
                }

                @Override
                public void onEvent(int eventType, Bundle params) {}
            });
        } catch (Exception e) {
            speechRecognizer = null;
        }
    }

    private void handleMicClick() {
        if (isListening) {
            stopSpeechToText();
            return;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startSpeechToText();
        } else {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void startSpeechToText() {
        if (speechRecognizer == null) {
            launchSpeechFallbackIntent();
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

        try {
            speechRecognizer.startListening(intent);
            isListening = true;
            layoutSpeechActive.setVisibility(View.VISIBLE);
            tvPartialResult.setText(getString(R.string.wizard_listening));
        } catch (Exception e) {
            launchSpeechFallbackIntent();
        }
    }

    private void launchSpeechFallbackIntent() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bicara untuk mengisi deskripsi laporan...");
        try {
            speechFallbackLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "Layanan pengenalan suara tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopSpeechToText() {
        if (speechRecognizer != null && isListening) {
            speechRecognizer.stopListening();
        }
        isListening = false;
        layoutSpeechActive.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
    }
}
