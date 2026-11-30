package com.kuatkuat.first.ui.report.wizard;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kuatkuat.first.R;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class Step3MediaFragment extends Fragment {

    private ReportDraftViewModel viewModel;
    private View btnAddMedia;
    private LinearLayout layoutThumbnailsContainer;
    private TextView tvMediaCounter;

    private Uri cameraTempUri = null;

    // ActivityResultLauncher for picking a photo from gallery (DEMO)
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    viewModel.addMediaUri(uri);
                }
            });

    // ActivityResultLauncher for video capture
    private final ActivityResultLauncher<Uri> captureVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.CaptureVideo(), success -> {
                if (success && cameraTempUri != null) {
                    viewModel.addMediaUri(cameraTempUri);
                }
            });

    // ActivityResultLauncher for taking a picture (camera only)
    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraTempUri != null) {
                    viewModel.addMediaUri(cameraTempUri);
                }
            });







    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wizard_step3, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ReportDraftViewModel.class);

        initViews(view);

        viewModel.getMediaUris().observe(getViewLifecycleOwner(), this::renderThumbnails);
    }

    private void initViews(View view) {
        btnAddMedia = view.findViewById(R.id.btnAddMedia);
        layoutThumbnailsContainer = view.findViewById(R.id.layoutThumbnailsContainer);
        tvMediaCounter = view.findViewById(R.id.tvMediaCounter);

        btnAddMedia.setOnClickListener(v -> showMediaSourceDialog());
    }

    private void showMediaSourceDialog() {
        List<Uri> current = viewModel.getMediaUris().getValue();
        if (current != null && current.size() >= 3) {
            Toast.makeText(requireContext(), "Maksimal 3 berkas lampiran", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] options = {
                "Ambil Foto dari Kamera",
                "Ambil Video dari Kamera",
                "Pilih Foto dari Galeri (DEMO)"
        };
        new AlertDialog.Builder(requireContext())
                .setTitle("Tambah Foto / Video Kejadian")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        launchCamera();
                    } else if (which == 1) {
                        launchVideo();
                    } else if (which == 2) {
                        launchGalleryDemo();
                    }
                })
                .show();
    }

    private void launchGalleryDemo() {
        pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void launchCamera() {
        try {
            File storageDir = requireContext().getExternalFilesDir("Pictures");
            if (storageDir == null) storageDir = requireContext().getCacheDir();
            File imageFile = File.createTempFile("FIRST_IMG_", ".jpg", storageDir);
            cameraTempUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", imageFile);
            takePictureLauncher.launch(cameraTempUri);
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Tidak dapat membuat file sementara: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void launchVideo() {
        try {
            File storageDir = requireContext().getExternalFilesDir("Movies");
            if (storageDir == null) storageDir = requireContext().getCacheDir();
            File videoFile = File.createTempFile("FIRST_VID_", ".mp4", storageDir);
            cameraTempUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", videoFile);
            captureVideoLauncher.launch(cameraTempUri);
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Tidak dapat membuat file sementara: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void renderThumbnails(List<Uri> uris) {
        layoutThumbnailsContainer.removeAllViews();
        int count = uris != null ? uris.size() : 0;
        tvMediaCounter.setText(count + "/3 Unggah");
        btnAddMedia.setVisibility(count >= 3 ? View.GONE : View.VISIBLE);

        if (uris == null || uris.isEmpty()) return;

        for (Uri uri : uris) {
            FrameLayout frame = new FrameLayout(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(100), dpToPx(100));
            lp.setMarginEnd(dpToPx(8));
            frame.setLayoutParams(lp);

            ImageView imgThumb = new ImageView(requireContext());
            imgThumb.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            imgThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgThumb.setBackgroundResource(R.drawable.bg_card_selectable);
            imgThumb.setClipToOutline(true);
            imgThumb.setImageURI(uri);
            frame.addView(imgThumb);

            // Remove button top right
            ImageView btnRemove = new ImageView(requireContext());
            FrameLayout.LayoutParams btnLp = new FrameLayout.LayoutParams(dpToPx(24), dpToPx(24));
            btnLp.setMargins(0, dpToPx(4), dpToPx(4), 0);
            btnLp.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
            btnRemove.setLayoutParams(btnLp);
            btnRemove.setBackgroundResource(R.drawable.bg_pill_dark);
            btnRemove.setImageResource(R.drawable.ic_close);
            btnRemove.setColorFilter(android.graphics.Color.WHITE);
            btnRemove.setPadding(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4));
            btnRemove.setOnClickListener(v -> viewModel.removeMediaUri(uri));
            frame.addView(btnRemove);

            layoutThumbnailsContainer.addView(frame);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
