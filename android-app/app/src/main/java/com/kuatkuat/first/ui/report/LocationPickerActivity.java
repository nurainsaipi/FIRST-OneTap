package com.kuatkuat.first.ui.report;

import android.content.Intent;
import android.location.Address;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;

import com.kuatkuat.first.R;
import com.kuatkuat.first.ui.base.BaseActivity;
import com.kuatkuat.first.utils.LocationHelper;

import java.util.List;
import java.util.Locale;

public class LocationPickerActivity extends BaseActivity {

    public static final String EXTRA_LATITUDE = "extra_latitude";
    public static final String EXTRA_LONGITUDE = "extra_longitude";
    public static final String EXTRA_ADDRESS = "extra_address";
    public static final String EXTRA_ACCURACY = "extra_accuracy";
    public static final String EXTRA_NOTE = "extra_note";

    private MapView mapView;
    private View tvMapFallback;
    private View layoutPinMoveHint;
    private EditText etSearch;
    private TextView tvTopAccuracyChip;
    private TextView tvSheetAccuracyBadge;
    private TextView tvSheetAddressTitle;
    private TextView tvSheetAddressSubtitle;
    private TextView tvSheetLandmark;
    private TextView tvSheetCoordinates;
    private EditText etAccessNote;

    private MapLibreMap mapLibreMap;
    private LocationHelper locationHelper;

    private double currentLat = -6.2088;
    private double currentLng = 106.8456;
    private double currentAccuracy = 3.0;
    private String currentResolvedAddress = "Pusat Kota";
    private boolean isUserMoved = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapLibre.getInstance(this);
        setContentView(R.layout.activity_location_picker);

        locationHelper = new LocationHelper(this);

        initViews();
        initMap(savedInstanceState);
        setupSearch();
    }

    private void initViews() {
        mapView = findViewById(R.id.mapViewPicker);
        tvMapFallback = findViewById(R.id.tvPickerMapFallback);
        layoutPinMoveHint = findViewById(R.id.layoutPinMoveHint);
        etSearch = findViewById(R.id.etLocationSearch);
        tvTopAccuracyChip = findViewById(R.id.tvPickerAccuracyChip);
        tvSheetAccuracyBadge = findViewById(R.id.tvSheetAccuracyBadge);
        tvSheetAddressTitle = findViewById(R.id.tvSheetAddressTitle);
        tvSheetAddressSubtitle = findViewById(R.id.tvSheetAddressSubtitle);
        tvSheetLandmark = findViewById(R.id.tvSheetLandmark);
        tvSheetCoordinates = findViewById(R.id.tvSheetCoordinates);
        etAccessNote = findViewById(R.id.etPickerAccessNote);

        findViewById(R.id.btnPickerBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnPickerMyLocationFab).setOnClickListener(v -> moveToMyLocation());
        findViewById(R.id.btnPickerUseMyLocation).setOnClickListener(v -> moveToMyLocation());
        findViewById(R.id.btnPickerConfirmLocation).setOnClickListener(v -> confirmAndReturnLocation());
    }

    private void initMap(@Nullable Bundle savedInstanceState) {
        try {
            mapView.onCreate(savedInstanceState);
            mapView.getMapAsync(map -> {
                mapLibreMap = map;
                mapLibreMap.setStyle(new Style.Builder().fromUri("asset://osm_style.json"), style -> {
                    mapLibreMap.getUiSettings().setCompassEnabled(true);
                    mapLibreMap.getUiSettings().setAttributionEnabled(true);

                    // Initial camera position
                    double initialLat = getIntent().getDoubleExtra(EXTRA_LATITUDE, 0.0);
                    double initialLng = getIntent().getDoubleExtra(EXTRA_LONGITUDE, 0.0);

                    if (initialLat != 0.0 && initialLng != 0.0) {
                        currentLat = initialLat;
                        currentLng = initialLng;
                        mapLibreMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(currentLat, currentLng), 16.0));
                        reverseGeocodeCurrentCenter();
                    } else {
                        moveToMyLocation();
                    }

                    mapLibreMap.addOnCameraMoveStartedListener(reason -> {
                        if (reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) {
                            isUserMoved = true;
                            layoutPinMoveHint.setVisibility(View.GONE);
                        }
                    });

                    mapLibreMap.addOnCameraIdleListener(this::reverseGeocodeCurrentCenter);
                });
            });
        } catch (Exception e) {
            mapView.setVisibility(View.GONE);
            tvMapFallback.setVisibility(View.VISIBLE);
        }
    }

    private void setupSearch() {
        findViewById(R.id.btnPickerSearch).setOnClickListener(v -> executeSearch());
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                executeSearch();
                return true;
            }
            return false;
        });
    }

    private void executeSearch() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
        if (query.isEmpty()) return;

        locationHelper.forwardGeocode(query, addresses -> {
            if (isFinishing() || isDestroyed()) return;
            if (addresses != null && !addresses.isEmpty()) {
                Address first = addresses.get(0);
                currentLat = first.getLatitude();
                currentLng = first.getLongitude();
                if (mapLibreMap != null) {
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(currentLat, currentLng), 16.0));
                }
            } else {
                Toast.makeText(LocationPickerActivity.this, "Lokasi tidak ditemukan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void moveToMyLocation() {
        locationHelper.getCurrentLocation(location -> {
            if (isFinishing() || isDestroyed()) return;
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                currentAccuracy = location.getAccuracy();
                updateAccuracyUi(currentAccuracy);

                if (mapLibreMap != null) {
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(currentLat, currentLng), 17.0));
                }
            } else {
                Toast.makeText(LocationPickerActivity.this, "Gagal mendapatkan lokasi terkini", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void reverseGeocodeCurrentCenter() {
        if (mapLibreMap == null) return;
        CameraPosition cameraPosition = mapLibreMap.getCameraPosition();
        if (cameraPosition == null || cameraPosition.target == null) return;
        LatLng center = cameraPosition.target;
        currentLat = center.getLatitude();
        currentLng = center.getLongitude();

        locationHelper.reverseGeocode(currentLat, currentLng, (address, landmark) -> {
            if (isFinishing() || isDestroyed()) return;
            currentResolvedAddress = address;

            tvSheetAddressTitle.setText(address);
            tvSheetCoordinates.setText(getString(R.string.picker_coord_format, currentLat, currentLng));

            if (landmark != null && !landmark.trim().isEmpty() && !address.contains(landmark)) {
                tvSheetLandmark.setText(getString(R.string.picker_landmark_format, landmark));
                tvSheetLandmark.setVisibility(View.VISIBLE);
            } else {
                tvSheetLandmark.setVisibility(View.GONE);
            }
        });
    }

    private void updateAccuracyUi(double accuracy) {
        int accInt = (int) Math.round(accuracy);
        if (accuracy <= 20.0) {
            tvTopAccuracyChip.setText(getString(R.string.picker_accuracy_high, accInt));
            tvSheetAccuracyBadge.setText(R.string.picker_accuracy_high);
        } else if (accuracy <= 50.0) {
            tvTopAccuracyChip.setText(getString(R.string.picker_accuracy_medium, accInt));
            tvSheetAccuracyBadge.setText(R.string.picker_accuracy_medium);
        } else {
            tvTopAccuracyChip.setText(getString(R.string.picker_accuracy_low, accInt));
            tvSheetAccuracyBadge.setText(R.string.picker_accuracy_low);
        }
    }

    private void confirmAndReturnLocation() {
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_LATITUDE, currentLat);
        resultIntent.putExtra(EXTRA_LONGITUDE, currentLng);
        resultIntent.putExtra(EXTRA_ADDRESS, currentResolvedAddress);
        resultIntent.putExtra(EXTRA_ACCURACY, currentAccuracy);

        String note = etAccessNote.getText() != null ? etAccessNote.getText().toString().trim() : "";
        resultIntent.putExtra(EXTRA_NOTE, note);

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override public void onStart() { super.onStart(); if (mapView != null) mapView.onStart(); }
    @Override public void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override public void onPause() { if (mapView != null) mapView.onPause(); super.onPause(); }
    @Override public void onStop() { if (mapView != null) mapView.onStop(); super.onStop(); }
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }
    @Override public void onDestroy() { if (mapView != null) mapView.onDestroy(); super.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
}
