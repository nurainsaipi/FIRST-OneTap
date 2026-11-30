package com.kuatkuat.first.ui.report.wizard;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;

import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.report.LocationPickerActivity;
import com.kuatkuat.first.utils.LocationHelper;

import java.util.Locale;

public class Step4LocationFragment extends Fragment {
    private static final String TAG = "FIRST_SUBMIT_DEBUG";

    private ReportDraftViewModel viewModel;
    private LocationHelper locationHelper;

    private TextView tvAccuracyBadge;
    private TextView tvAddress;
    private TextView tvCoordinates;
    private MapView mapViewLite;
    private View tvMapFallback;
    private View btnChangeLocation;
    private SwitchCompat switchAmbulance;

    private MapLibreMap mapLibreMap;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if ((fine != null && fine) || (coarse != null && coarse)) {
                    detectCurrentLocation();
                } else {
                    tvAccuracyBadge.setText("Izin GPS Ditolak");
                    tvAddress.setText("Ketuk 'Ubah di Peta' untuk memilih titik manual.");
                }
            });

    private final ActivityResultLauncher<Intent> locationPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    double lat = data.getDoubleExtra(LocationPickerActivity.EXTRA_LATITUDE, 0.0);
                    double lng = data.getDoubleExtra(LocationPickerActivity.EXTRA_LONGITUDE, 0.0);
                    double acc = data.getDoubleExtra(LocationPickerActivity.EXTRA_ACCURACY, 10.0);
                    String addr = data.getStringExtra(LocationPickerActivity.EXTRA_ADDRESS);
                    String note = data.getStringExtra(LocationPickerActivity.EXTRA_NOTE);

                    viewModel.setLocation(addr, lat, lng, acc, note);
                    updateMapMarker(lat, lng);
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapLibre.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wizard_step4, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MapLibre.getInstance(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(ReportDraftViewModel.class);
        locationHelper = new LocationHelper(requireContext());

        initViews(view, savedInstanceState);
        observeViewModel();

        if (viewModel.getLatitude().getValue() == null) {
            checkPermissionsAndDetectLocation();
        }
    }

    private void initViews(View view, @Nullable Bundle savedInstanceState) {
        tvAccuracyBadge = view.findViewById(R.id.tvLocationAccuracyBadge);
        tvAddress = view.findViewById(R.id.tvWizardAddress);
        tvCoordinates = view.findViewById(R.id.tvWizardCoordinates);
        mapViewLite = view.findViewById(R.id.mapViewWizardLite);
        tvMapFallback = view.findViewById(R.id.tvWizardMapFallback);
        btnChangeLocation = view.findViewById(R.id.btnWizardChangeLocation);
        switchAmbulance = view.findViewById(R.id.switchNeedsAmbulance);

        try {
            mapViewLite.onCreate(savedInstanceState);
            mapViewLite.getMapAsync(map -> {
                mapLibreMap = map;
                mapLibreMap.setStyle(new Style.Builder().fromUri("asset://osm_style.json"), style -> {
                    mapLibreMap.getUiSettings().setAllGesturesEnabled(false);
                    mapLibreMap.getUiSettings().setCompassEnabled(false);
                    mapLibreMap.getUiSettings().setAttributionEnabled(true);

                    Double lat = viewModel.getLatitude().getValue();
                    Double lng = viewModel.getLongitude().getValue();
                    if (lat != null && lng != null) {
                        updateMapMarker(lat, lng);
                    }
                });
            });
        } catch (Exception e) {
            mapViewLite.setVisibility(View.GONE);
            tvMapFallback.setVisibility(View.VISIBLE);
        }

        btnChangeLocation.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LocationPickerActivity.class);
            Double lat = viewModel.getLatitude().getValue();
            Double lng = viewModel.getLongitude().getValue();
            if (lat != null && lng != null) {
                intent.putExtra(LocationPickerActivity.EXTRA_LATITUDE, lat);
                intent.putExtra(LocationPickerActivity.EXTRA_LONGITUDE, lng);
            }
            locationPickerLauncher.launch(intent);
        });

        switchAmbulance.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setNeedsAmbulance(isChecked));
    }

    private void observeViewModel() {
        viewModel.getAddress().observe(getViewLifecycleOwner(), addr -> {
            if (addr != null && !addr.isEmpty()) {
                tvAddress.setText(addr);
            }
        });

        viewModel.getAccuracyMeters().observe(getViewLifecycleOwner(), acc -> {
            if (acc != null) {
                if (acc <= 20.0) {
                    tvAccuracyBadge.setText(String.format(Locale.US, "GPS Akurat (±%dm)", Math.round(acc)));
                } else {
                    tvAccuracyBadge.setText(String.format(Locale.US, "GPS (±%dm)", Math.round(acc)));
                }
            }
        });

        viewModel.getLatitude().observe(getViewLifecycleOwner(), lat -> {
            Double lng = viewModel.getLongitude().getValue();
            if (lat != null && lng != null) {
                tvCoordinates.setVisibility(View.VISIBLE);
                tvCoordinates.setText(String.format(Locale.US, "Koordinat: %.5f, %.5f", lat, lng));
                updateMapMarker(lat, lng);
            }
        });

        viewModel.getNeedsAmbulance().observe(getViewLifecycleOwner(), needs -> {
            if (needs != null && switchAmbulance.isChecked() != needs) {
                switchAmbulance.setChecked(needs);
            }
        });
    }

    private void checkPermissionsAndDetectLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            detectCurrentLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void detectCurrentLocation() {
        tvAccuracyBadge.setText("Mencari GPS...");
        locationHelper.getCurrentLocation(location -> {
            if (!isAdded() || getContext() == null) return;
            if (location != null) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                double acc = location.getAccuracy();

                locationHelper.reverseGeocode(lat, lng, (address, landmark) -> {
                    if (!isAdded() || getContext() == null) return;
                    String fullAddr = address;
                    if (landmark != null && !fullAddr.contains(landmark)) {
                        fullAddr = landmark + ", " + fullAddr;
                    }
                    viewModel.setLocation(fullAddr, lat, lng, acc, "");
                });
            } else {
                tvAccuracyBadge.setText("GPS Tidak Aktif");
                tvAddress.setText("Tidak dapat mendeteksi koordinat. Silakan gunakan 'Ubah di Peta'.");
            }
        });
    }

    private void updateMapMarker(double lat, double lng) {
        if (mapLibreMap != null && lat != 0.0 && lng != 0.0) {
            LatLng pos = new LatLng(lat, lng);
            mapLibreMap.clear();
            mapLibreMap.addMarker(new MarkerOptions().position(pos).title("Lokasi Insiden"));
            mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15.0));
        }
    }

    @Override public void onStart() { super.onStart(); if (mapViewLite != null) mapViewLite.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapViewLite != null) mapViewLite.onResume(); }
    @Override public void onPause() { if (mapViewLite != null) mapViewLite.onPause(); super.onPause(); }
    @Override public void onStop() { if (mapViewLite != null) mapViewLite.onStop(); super.onStop(); }
    @Override public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapViewLite != null) mapViewLite.onSaveInstanceState(outState);
    }
    @Override public void onDestroy() { if (mapViewLite != null) mapViewLite.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapViewLite != null) mapViewLite.onLowMemory(); }
}
