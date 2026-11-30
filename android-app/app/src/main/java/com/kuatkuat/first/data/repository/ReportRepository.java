package com.kuatkuat.first.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.kuatkuat.first.data.model.Report;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.SampleData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.util.Log;

public class ReportRepository {
    private static final String TAG = "FIRST_SUBMIT_DEBUG";
    private static final Map<String, Report> submittedReportsCache = new ConcurrentHashMap<>();

    public static void cacheSubmittedReport(Report report) {
        if (report == null) return;
        if (report.getId() != null && !report.getId().trim().isEmpty()) {
            submittedReportsCache.put(report.getId().trim(), report);
        }
        if (report.getReportCode() != null && !report.getReportCode().trim().isEmpty()) {
            submittedReportsCache.put(report.getReportCode().trim(), report);
        }
    }

    public static Report getCachedReport(String reportId) {
        if (reportId == null || reportId.trim().isEmpty()) return null;
        String key = reportId.trim();
        Report r = submittedReportsCache.get(key);
        if (r == null) {
            r = SampleData.findSampleReport(key);
        }
        return r;
    }

    public interface ReportsCallback {
        void onSuccess(List<Report> reports);
        void onError(Exception e);
    }

    public interface SubmitCallback {
        void onSuccess(Report report);
        void onError(Exception e);
    }

    public interface SingleReportCallback {
        void onSuccess(Report report);
        void onError(Exception e);
    }

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private ListenerRegistration listenerRegistration;
    private ListenerRegistration singleReportListener;

    public ReportRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    // ---------- Listen to all reports for current user ----------
    public void listenReports(ReportsCallback callback) {
        if (AppConfig.USE_SAMPLE_DATA) {
            callback.onSuccess(SampleData.getSampleReports());
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        listenerRegistration = db.collection("reports")
                .whereEqualTo("reporterUid", user.getUid())
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            callback.onError(e);
                            return;
                        }

                        List<Report> reports = new ArrayList<>();
                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                Report r = doc.toObject(Report.class);
                                r.setId(doc.getId());
                                reports.add(r);
                            }
                        }

                        // Client‑side sort by createdAt descending
                        Collections.sort(reports, (a, b) -> {
                            if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
                            return b.getCreatedAt().compareTo(a.getCreatedAt());
                        });

                        callback.onSuccess(reports);
                    }
                });
    }

    // ---------- Submit SOS (quick signal with category and target agencies) ----------
    public void submitSos(String category,
                          List<String> targetAgencies,
                          @Nullable Double latitude,
                          @Nullable Double longitude,
                          @Nullable Double accuracy,
                          boolean locationAvailable,
                          SubmitCallback callback) {
        if (targetAgencies == null || targetAgencies.isEmpty()) {
            callback.onError(new IllegalArgumentException("Minimal satu instansi harus dipilih untuk mengirim SOS."));
            return;
        }

        String safeCategory = (category != null && !category.trim().isEmpty())
                ? category.toLowerCase(Locale.US)
                : "disaster";

        String title = "Sinyal Darurat SOS: " + getCategoryDisplayName(safeCategory);

        if (AppConfig.USE_SAMPLE_DATA) {
            String id = "sample-sos-" + System.currentTimeMillis();
            String code = "FR-SOS" + String.valueOf(System.currentTimeMillis() % 1000);
            Timestamp now = new Timestamp(new Date());

            Report sos = new Report();
            sos.setId(id);
            sos.setReportCode(code);
            sos.setReporterUid("sample-user");
            sos.setTitle(title);
            sos.setSource("sos");
            sos.setCategory(safeCategory);
            sos.setPriority(1);
            sos.setStatus("submitted");
            sos.setTargetAgencies(targetAgencies);
            sos.setLatitude(latitude != null ? latitude : -6.2088);
            sos.setLongitude(longitude != null ? longitude : 106.8456);
            sos.setLocationAccuracyMeters(accuracy != null ? accuracy : 3.0);
            sos.setLocationAvailable(locationAvailable);
            sos.setLocationText("Koordinat GPS: " + (latitude != null ? String.format(Locale.US, "%.5f, %.5f", latitude, longitude) : "Pusat Kota"));
            sos.setCreatedAt(now);
            sos.setUpdatedAt(now);

            Map<String, Object> st = new HashMap<>();
            st.put("submitted", now);
            sos.setStatusTimes(st);

            SampleData.addSampleReport(sos);

            Map<String, Object> base = new HashMap<>();
            base.put("reportId", id);
            base.put("status", "submitted");
            base.put("createdAt", new Date());
            base.put("updatedAt", new Date());
            for (String agency : targetAgencies) {
                Map<String, Object> aMap = new HashMap<>(base);
                aMap.put("agency", agency);
                if ("hospital".equals(agency)) aMap.put("needsAmbulance", true);
                SampleData.addSampleAssignment(id + "_" + agency, agency, aMap);
            }

            callback.onSuccess(sos);
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        String uid = user != null ? user.getUid() : "anonymous";

        DocumentReference docRef = db.collection("reports").document();
        String code = "FR-" + docRef.getId().substring(0, Math.min(5, docRef.getId().length())).toUpperCase(Locale.US);

        Map<String, Object> data = new HashMap<>();
        data.put("reporterUid", uid);
        data.put("reportCode", code);
        data.put("title", title);
        data.put("source", "sos");
        data.put("category", safeCategory);
        data.put("priority", 1);
        data.put("status", "submitted");
        data.put("targetAgencies", targetAgencies);
        double finalLat = (latitude != null && (latitude != 0.0 || (longitude != null && longitude != 0.0))) ? latitude : -6.2088;
        double finalLng = (longitude != null && (longitude != 0.0 || (latitude != null && latitude != 0.0))) ? longitude : 106.8456;
        double finalAcc = accuracy != null ? accuracy : 15.0;
        String coordsText = String.format(Locale.US, "Lat: %.5f, Long: %.5f", finalLat, finalLng);

        data.put("latitude", finalLat);
        data.put("longitude", finalLng);
        data.put("locationLatitude", finalLat);
        data.put("locationLongitude", finalLng);
        data.put("locationAccuracyMeters", finalAcc);
        data.put("locationAvailable", true);
        data.put("locationText", coordsText);
        data.put("locationAddress", coordsText);
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());

        Map<String, Object> statusTimes = new HashMap<>();
        statusTimes.put("submitted", FieldValue.serverTimestamp());
        data.put("statusTimes", statusTimes);

        // Atomically write 1 report document and 1 assignment per selected agency
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.set(docRef, data);

        for (String agency : targetAgencies) {
            Map<String, Object> assignMap = new HashMap<>();
            assignMap.put("reportId", docRef.getId());
            assignMap.put("agency", agency);
            assignMap.put("status", "submitted");
            assignMap.put("createdAt", FieldValue.serverTimestamp());
            assignMap.put("updatedAt", FieldValue.serverTimestamp());
            if ("hospital".equals(agency)) {
                assignMap.put("needsAmbulance", true);
            }
            DocumentReference assignRef = db.collection("report_assignments").document(docRef.getId() + "_" + agency);
            batch.set(assignRef, assignMap);
        }

        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Report report = new Report();
                    report.setId(docRef.getId());
                    report.setReportCode(code);
                    report.setTitle(title);
                    report.setStatus("submitted");
                    report.setSource("sos");
                    report.setCategory(safeCategory);
                    report.setPriority(1);
                    report.setTargetAgencies(targetAgencies);
                    cacheSubmittedReport(report);
                    callback.onSuccess(report);
                })
                .addOnFailureListener(callback::onError);
    }

    @Deprecated
    public void submitSos(@Nullable Double latitude, @Nullable Double longitude,
                          @Nullable Double accuracy, boolean locationAvailable,
                          SubmitCallback callback) {
        submitSos("disaster", java.util.Arrays.asList("police", "hospital", "fire_department"),
                latitude, longitude, accuracy, locationAvailable, callback);
    }

    private String getCategoryDisplayName(String cat) {
        if (cat == null) return "Bencana / Darurat";
        switch (cat.toLowerCase(Locale.US)) {
            case "fire": return "Kebakaran";
            case "crime": return "Kejahatan";
            case "traffic": return "Kecelakaan Lalu Lintas";
            case "medical": return "Medis";
            case "disaster": return "Bencana Alam";
            default: return "Darurat";
        }
    }

    // ---------- Submit full report (wizard) ----------
    public void submitReport(Report draft, SubmitCallback callback) {
        Log.d(TAG, "submitReport called");
        try {
            Log.d(TAG, "AppConfig.USE_SAMPLE_DATA=" + AppConfig.USE_SAMPLE_DATA);
            FirebaseUser user = auth.getCurrentUser();
            boolean hasUser = user != null;
            Log.d(TAG, "FirebaseAuth currentUser exists=" + hasUser);
            if (AppConfig.USE_SAMPLE_DATA) {
                // existing sample data path (unchanged)
                String id = "sample-wiz-" + System.currentTimeMillis();
                String code = "FR-" + String.valueOf(System.currentTimeMillis() % 100000);
                Timestamp now = new Timestamp(new Date());

                draft.setId(id);
                draft.setReportCode(code);
                draft.setReporterUid("sample-user");
                draft.setStatus("submitted");
                draft.setSource("form");
                draft.setCreatedAt(now);
                draft.setUpdatedAt(now);

                Map<String, Object> st = new HashMap<>();
                st.put("submitted", now);
                draft.setStatusTimes(st);

                SampleData.addSampleReport(draft);
                // create dummy assignments for sample mode
                createSampleAssignments(draft);
                callback.onSuccess(draft);
                return;
            }

            String uid = hasUser ? user.getUid() : "anonymous";
            Log.d(TAG, "Using reporterUid=" + uid);

            DocumentReference docRef = db.collection("reports").document();
            String code = "FR-" + docRef.getId().substring(0, Math.min(5, docRef.getId().length())).toUpperCase(Locale.US);

            draft.setId(docRef.getId());
            draft.setReportCode(code);
            draft.setReporterUid(uid);
            draft.setStatus("submitted");
            draft.setSource("form");

            // Determine targetAgencies from category
            List<String> targetAgencies = resolveTargetAgencies(draft.getCategory());
            draft.setTargetAgencies(targetAgencies);
            Log.d(TAG, "targetAgencies for category=" + draft.getCategory() + " => " + targetAgencies);

            Map<String, Object> data = draft.toMap();
            data.put("reporterUid", uid);
            data.put("createdAt", FieldValue.serverTimestamp());
            data.put("updatedAt", FieldValue.serverTimestamp());

            Map<String, Object> statusTimes = new HashMap<>();
            statusTimes.put("submitted", FieldValue.serverTimestamp());
            data.put("statusTimes", statusTimes);

            // Write report and targeted assignments atomically.
            // If targetAgencies is empty (invalid/SOS-only category) only the report doc is written.
            com.google.firebase.firestore.WriteBatch batch = db.batch();
            batch.set(docRef, data);

            for (String agency : targetAgencies) {
                Map<String, Object> assignMap = new HashMap<>();
                assignMap.put("reportId", draft.getId());
                assignMap.put("agency", agency);
                assignMap.put("status", "submitted");
                assignMap.put("createdAt", FieldValue.serverTimestamp());
                assignMap.put("updatedAt", FieldValue.serverTimestamp());
                if ("hospital".equals(agency)) {
                    assignMap.put("needsAmbulance", draft.getNeedsAmbulance() != null ? draft.getNeedsAmbulance() : false);
                }
                DocumentReference assignRef = db.collection("report_assignments").document(draft.getId() + "_" + agency);
                batch.set(assignRef, assignMap);
            }

            Log.d(TAG, "WriteBatch commit starting");
            batch.commit()
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "WriteBatch commit SUCCESS");
                        cacheSubmittedReport(draft);
                        callback.onSuccess(draft);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "WriteBatch commit FAILED", e);
                        callback.onError(e);
                    });
        } catch (Exception ex) {
            Log.e(TAG, "Exception in submitReport", ex);
            callback.onError(ex);
        }
    }


    // ---------- Helper for creating dummy assignments in sample mode ----------
    private void createSampleAssignments(Report draft) {
        String baseId = draft.getId();
        List<String> targetAgencies = resolveTargetAgencies(draft.getCategory());
        Map<String, Object> base = new HashMap<>();
        base.put("reportId", baseId);
        base.put("status", "submitted");
        base.put("createdAt", new Date());
        base.put("updatedAt", new Date());

        for (String agency : targetAgencies) {
            Map<String, Object> assignMap = new HashMap<>(base);
            assignMap.put("agency", agency);
            if ("hospital".equals(agency)) {
                assignMap.put("needsAmbulance", draft.getNeedsAmbulance() != null ? draft.getNeedsAmbulance() : false);
            }
            SampleData.addSampleAssignment(baseId + "_" + agency, agency, assignMap);
        }
    }

    // ---------- Resolve target agencies based on report category ----------
    // Returns empty list for invalid or SOS-only categories — no assignment will be created.
    private List<String> resolveTargetAgencies(String category) {
        if (category == null) {
            Log.w(TAG, "resolveTargetAgencies: category is null, skipping assignment");
            return Collections.emptyList();
        }
        switch (category.toLowerCase(Locale.US)) {
            case "fire":    return java.util.Arrays.asList("fire_department");
            case "crime":   return java.util.Arrays.asList("police");
            case "traffic": return java.util.Arrays.asList("police", "hospital");
            case "medical": return java.util.Arrays.asList("hospital");
            default:
                Log.w(TAG, "resolveTargetAgencies: unrecognised or SOS-only category='" + category + "', skipping assignment");
                return Collections.emptyList();
        }
    }

    // ---------- Listen to a single report by its ID ----------
    public void listenReportById(String reportId, SingleReportCallback callback) {
        Report cached = getCachedReport(reportId);
        if (cached != null) {
            callback.onSuccess(cached);
        }

        if (AppConfig.USE_SAMPLE_DATA) {
            if (cached == null) {
                Report r = SampleData.findSampleReport(reportId);
                if (r != null) {
                    callback.onSuccess(r);
                } else {
                    callback.onError(new Exception("Report not found in sample store."));
                }
            }
            return;
        }

        singleReportListener = db.collection("reports").document(reportId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        Report local = getCachedReport(reportId);
                        if (local != null) {
                            Log.w(TAG, "Firestore listen permission or network issue, using cached report: " + e.getMessage());
                            return;
                        }
                        callback.onError(e);
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        Report r = snapshot.toObject(Report.class);
                        if (r != null) {
                            r.setId(snapshot.getId());
                            cacheSubmittedReport(r);
                            callback.onSuccess(r);
                        }
                    } else {
                        Report local = getCachedReport(reportId);
                        if (local != null) {
                            return;
                        }
                        callback.onError(new Exception("Report document does not exist."));
                    }
                });
    }

    // ---------- Cleanup listeners ----------
    public void removeListener() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
        if (singleReportListener != null) {
            singleReportListener.remove();
            singleReportListener = null;
        }
    }
}
