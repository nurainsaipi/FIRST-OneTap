package com.kuatkuat.first.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONObject;

public class LocationHelper {

    private final Context context;
    private final FusedLocationProviderClient fusedLocationClient;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public interface LocationCallback {
        void onLocationResult(@Nullable Location location);
    }

    public interface ReverseGeocodeCallback {
        void onAddressResolved(@NonNull String address, @Nullable String landmark);
    }

    public interface ForwardGeocodeCallback {
        void onSearchResults(@NonNull List<Address> addresses);
    }

    public LocationHelper(Context context) {
        this.context = context.getApplicationContext();
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(this.context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public static Location createDefaultLocation() {
        Location def = new Location("default");
        def.setLatitude(-6.2088);
        def.setLongitude(106.8456);
        def.setAccuracy(25.0f);
        def.setTime(System.currentTimeMillis());
        return def;
    }

    public void getCurrentLocation(@NonNull LocationCallback callback) {
        if (!hasLocationPermission()) {
            fetchIpLocation(callback);
            return;
        }

        try {
            CancellationTokenSource cts = new CancellationTokenSource();
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            callback.onLocationResult(location);
                        } else {
                            // Fallback to last known location or IP
                            fallbackToLastLocation(callback);
                        }
                    })
                    .addOnFailureListener(e -> fallbackToLastLocation(callback));
        } catch (SecurityException se) {
            fallbackToLastLocation(callback);
        }
    }

    private void fallbackToLastLocation(@NonNull LocationCallback callback) {
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            callback.onLocationResult(location);
                        } else {
                            fallbackToNetworkOrIpLocation(callback);
                        }
                    })
                    .addOnFailureListener(e -> fallbackToNetworkOrIpLocation(callback));
        } catch (SecurityException se) {
            fallbackToNetworkOrIpLocation(callback);
        }
    }

    private void fallbackToNetworkOrIpLocation(@NonNull LocationCallback callback) {
        try {
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm != null && hasLocationPermission()) {
                Location netLoc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (netLoc != null) {
                    callback.onLocationResult(netLoc);
                    return;
                }
            }
        } catch (SecurityException ignored) {}

        fetchIpLocation(callback);
    }

    public void fetchIpLocation(@NonNull LocationCallback callback) {
        executorService.execute(() -> {
            Location loc = queryIpApi();
            if (loc != null) {
                mainHandler.post(() -> callback.onLocationResult(loc));
            } else {
                mainHandler.post(() -> callback.onLocationResult(createDefaultLocation()));
            }
        });
    }

    private Location queryIpApi() {
        String[] endpoints = new String[]{
                "http://ip-api.com/json/",
                "https://freeipapi.com/api/json"
        };
        for (String endpoint : endpoints) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.setRequestMethod("GET");
                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                    JSONObject json = new JSONObject(sb.toString());
                    double lat = 0.0;
                    double lon = 0.0;
                    if (json.has("lat")) lat = json.optDouble("lat", 0.0);
                    else if (json.has("latitude")) lat = json.optDouble("latitude", 0.0);
                    if (json.has("lon")) lon = json.optDouble("lon", 0.0);
                    else if (json.has("longitude")) lon = json.optDouble("longitude", 0.0);

                    if (lat != 0.0 && lon != 0.0) {
                        Location ipLoc = new Location("ip");
                        ipLoc.setLatitude(lat);
                        ipLoc.setLongitude(lon);
                        ipLoc.setAccuracy(50.0f);
                        ipLoc.setTime(System.currentTimeMillis());
                        return ipLoc;
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        return null;
    }

    public void reverseGeocode(double latitude, double longitude, @NonNull ReverseGeocodeCallback callback) {
        executorService.execute(() -> {
            String resolvedAddress = String.format(Locale.US, "%.5f, %.5f", latitude, longitude);
            String landmark = null;

            if (Geocoder.isPresent()) {
                try {
                    Geocoder geocoder = new Geocoder(context, new Locale("id", "ID"));
                    List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address addr = addresses.get(0);
                        if (addr.getMaxAddressLineIndex() >= 0 && addr.getAddressLine(0) != null) {
                            resolvedAddress = addr.getAddressLine(0);
                        }

                        // Determine landmark if available
                        if (addr.getFeatureName() != null && !resolvedAddress.contains(addr.getFeatureName())) {
                            landmark = addr.getFeatureName();
                        } else if (addr.getSubLocality() != null) {
                            landmark = addr.getSubLocality();
                        }
                    }
                } catch (Exception ignored) {}
            }

            final String finalAddress = resolvedAddress;
            final String finalLandmark = landmark;
            mainHandler.post(() -> callback.onAddressResolved(finalAddress, finalLandmark));
        });
    }

    public void forwardGeocode(String query, @NonNull ForwardGeocodeCallback callback) {
        executorService.execute(() -> {
            List<Address> results = Collections.emptyList();
            if (Geocoder.isPresent() && query != null && !query.trim().isEmpty()) {
                try {
                    Geocoder geocoder = new Geocoder(context, new Locale("id", "ID"));
                    List<Address> list = geocoder.getFromLocationName(query, 5);
                    if (list != null) {
                        results = list;
                    }
                } catch (Exception ignored) {}
            }

            final List<Address> finalResults = results;
            mainHandler.post(() -> callback.onSearchResults(finalResults));
        });
    }
}
