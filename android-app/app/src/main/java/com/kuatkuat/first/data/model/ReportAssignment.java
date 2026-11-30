package com.kuatkuat.first.data.model;

import com.google.firebase.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple POJO used only by SampleData to mimic Firestore "report_assignments" documents.
 */
public class ReportAssignment {
    private String id;
    private String reportId;
    private String agency;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Boolean needsAmbulance; // optional, only for hospital assignments

    public ReportAssignment() {}

    public ReportAssignment(String id,
                            String reportId,
                            String agency,
                            String status,
                            Timestamp createdAt,
                            Timestamp updatedAt,
                            Boolean needsAmbulance) {
        this.id = id;
        this.reportId = reportId;
        this.agency = agency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.needsAmbulance = needsAmbulance;
    }

    // Getters / Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getAgency() { return agency; }
    public void setAgency(String agency) { this.agency = agency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public Boolean getNeedsAmbulance() { return needsAmbulance; }
    public void setNeedsAmbulance(Boolean needsAmbulance) { this.needsAmbulance = needsAmbulance; }

    /** Convert to a map that mirrors the Firestore document structure. */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("reportId", reportId);
        map.put("agency", agency);
        map.put("status", status);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        if (needsAmbulance != null) {
            map.put("needsAmbulance", needsAmbulance);
        }
        return map;
    }
}
