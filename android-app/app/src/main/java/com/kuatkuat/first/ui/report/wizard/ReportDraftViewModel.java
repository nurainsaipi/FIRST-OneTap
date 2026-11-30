package com.kuatkuat.first.ui.report.wizard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.kuatkuat.first.data.model.Report;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ReportDraftViewModel extends ViewModel {
    private static final String TAG = "FIRST_SUBMIT_DEBUG";


    private final MutableLiveData<String> category = new MutableLiveData<>("");
    private final MutableLiveData<String> categoryTitle = new MutableLiveData<>("");
    private final MutableLiveData<String> description = new MutableLiveData<>("");
    private final MutableLiveData<List<Uri>> mediaUris = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> address = new MutableLiveData<>("");
    private final MutableLiveData<Double> latitude = new MutableLiveData<>(null);
    private final MutableLiveData<Double> longitude = new MutableLiveData<>(null);
    private final MutableLiveData<Double> accuracyMeters = new MutableLiveData<>(null);
    private final MutableLiveData<String> locationNote = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> needsAmbulance = new MutableLiveData<>(false);

    public LiveData<String> getCategory() { return category; }
    public void setCategory(String cat, String title) {
        this.category.setValue(cat);
        this.categoryTitle.setValue(title);
    }

    public LiveData<String> getCategoryTitle() { return categoryTitle; }

    public LiveData<String> getDescription() { return description; }
    public void setDescription(String desc) { this.description.setValue(desc); }

    public LiveData<List<Uri>> getMediaUris() { return mediaUris; }
    public void addMediaUri(Uri uri) {
        List<Uri> current = mediaUris.getValue();
        if (current == null) current = new ArrayList<>();
        if (current.size() < 3 && uri != null && !current.contains(uri)) {
            current.add(uri);
            mediaUris.setValue(new ArrayList<>(current));
        }
    }
    public void removeMediaUri(Uri uri) {
        List<Uri> current = mediaUris.getValue();
        if (current != null) {
            current.remove(uri);
            mediaUris.setValue(new ArrayList<>(current));
        }
    }

    public LiveData<String> getAddress() { return address; }
    public LiveData<Double> getLatitude() { return latitude; }
    public LiveData<Double> getLongitude() { return longitude; }
    public LiveData<Double> getAccuracyMeters() { return accuracyMeters; }
    public LiveData<String> getLocationNote() { return locationNote; }

    public void setLocation(String addr, Double lat, Double lng, Double acc, String note) {
        this.address.setValue(addr != null ? addr : "");
        this.latitude.setValue(lat);
        this.longitude.setValue(lng);
        this.accuracyMeters.setValue(acc);
        this.locationNote.setValue(note != null ? note : "");
    }

    public LiveData<Boolean> getNeedsAmbulance() { return needsAmbulance; }
    public void setNeedsAmbulance(boolean val) { this.needsAmbulance.setValue(val); }

    public boolean isStep1Valid() {
        return category.getValue() != null && !category.getValue().trim().isEmpty();
    }

    public boolean isStep2Valid() {
        return description.getValue() != null && description.getValue().trim().length() >= 10;
    }

    public boolean isStep3Valid() {
        return true; // Optional
    }

    public boolean isStep4Valid() {
        boolean valid = latitude.getValue() != null && longitude.getValue() != null;
        Log.d(TAG, "isStep4Valid check: lat=" + latitude.getValue() + ", lng=" + longitude.getValue() + " => " + valid);
        return valid;
    }

    public boolean hasAnyData() {
        boolean hasCat = category.getValue() != null && !category.getValue().isEmpty();
        boolean hasDesc = description.getValue() != null && !description.getValue().isEmpty();
        boolean hasMedia = mediaUris.getValue() != null && !mediaUris.getValue().isEmpty();
        boolean hasLoc = latitude.getValue() != null;
        return hasCat || hasDesc || hasMedia || hasLoc;
    }

    public Report buildReportDraft() {
        return buildReportDraft(null);
    }

    public Report buildReportDraft(Context context) {
        Log.d(TAG, "buildReportDraft() start");
        Report report = new Report();
        String cat = category.getValue() != null ? category.getValue() : "other";
        String catLabel = categoryTitle.getValue() != null && !categoryTitle.getValue().isEmpty() ?
                categoryTitle.getValue() : "Laporan Darurat";
        report.setCategory(cat);
        report.setTitle(catLabel);
        report.setDescription(description.getValue() != null ? description.getValue().trim() : "");

        boolean amb = Boolean.TRUE.equals(needsAmbulance.getValue());
        report.setNeedsAmbulance(amb);
        report.setPriority(amb ? 1 : 2);

        String fullAddress = address.getValue() != null ? address.getValue() : "";
        String note = locationNote.getValue();
        if (note != null && !note.trim().isEmpty()) {
            fullAddress += " (Catatan: " + note.trim() + ")";
        }
        report.setLocationText(fullAddress);
        report.setLatitude(latitude.getValue() != null ? latitude.getValue() : 0.0);
        report.setLongitude(longitude.getValue() != null ? longitude.getValue() : 0.0);
        report.setLocationAccuracyMeters(accuracyMeters.getValue());

        List<Uri> media = mediaUris.getValue();
        report.setMediaCount(media != null ? media.size() : 0);
        report.setSource("form");

        if (media != null && !media.isEmpty() && context != null) {
            try {
                Uri firstUri = media.get(0);
                InputStream is = context.getContentResolver().openInputStream(firstUri);
                if (is != null) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeStream(is, null, options);
                    is.close();

                    int sampleSize = 1;
                    int maxDim = Math.max(options.outWidth, options.outHeight);
                    while (maxDim / sampleSize > 800) {
                        sampleSize *= 2;
                    }

                    options.inJustDecodeBounds = false;
                    options.inSampleSize = sampleSize;
                    is = context.getContentResolver().openInputStream(firstUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(is, null, options);
                    if (is != null) is.close();

                    if (bitmap != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
                        byte[] bytes = baos.toByteArray();
                        String base64 = Base64.encodeToString(bytes, Base64.NO_WRAP);
                        report.setImageUrl("data:image/jpeg;base64," + base64);
                        bitmap.recycle();
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error encoding image to base64", e);
            }
        }

        Log.d(TAG, "Report draft built: lat=" + report.getLatitude() + ", lng=" + report.getLongitude());
        return report;
    }
}
