package com.kuatkuat.first.data.model;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Report {
    private String id;
    private String reportCode;
    private String reporterUid;
    private String title;
    private String category; // traffic, medical, fire, crime, infrastructure, other
    private int priority; // 1, 2, 3
    private String status; // submitted, taken, under_verification, verified, assistance_dispatched, in_progress, resolved, awaiting_information, rejected
    private String locationText;
    private String sector;
    private double latitude;
    private double longitude;
    private String infoNote;
    private String assignedUnitText;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Integer durationMinutes;
    private Integer citizenAlertCount;
    private String rejectionReason;

    // Phase 3 Extended Fields
    private String description;
    private Boolean needsAmbulance;
    private Integer mediaCount;
    private Double locationAccuracyMeters;
    private String source; // "sos", "form"
    private Map<String, Object> statusTimes;
    private Boolean locationAvailable;
    private List<String> targetAgencies;
    private String imageUrl;

    public Report() {
        // Required for Firestore deserialization
    }

    public Report(String id, String reportCode, String reporterUid, String title, String category, int priority,
                  String status, String locationText, String sector, double latitude, double longitude,
                  String infoNote, String assignedUnitText, Timestamp createdAt, Timestamp updatedAt,
                  Integer durationMinutes, Integer citizenAlertCount, String rejectionReason) {
        this.id = id;
        this.reportCode = reportCode;
        this.reporterUid = reporterUid;
        this.title = title;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.locationText = locationText;
        this.sector = sector;
        this.latitude = latitude;
        this.longitude = longitude;
        this.infoNote = infoNote;
        this.assignedUnitText = assignedUnitText;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.durationMinutes = durationMinutes;
        this.citizenAlertCount = citizenAlertCount;
        this.rejectionReason = rejectionReason;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getReportCode() { return reportCode; }
    public void setReportCode(String reportCode) { this.reportCode = reportCode; }

    public String getReporterUid() { return reporterUid; }
    public void setReporterUid(String reporterUid) { this.reporterUid = reporterUid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLocationText() { return locationText; }
    public void setLocationText(String locationText) { this.locationText = locationText; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getInfoNote() { return infoNote; }
    public void setInfoNote(String infoNote) { this.infoNote = infoNote; }

    public String getAssignedUnitText() { return assignedUnitText; }
    public void setAssignedUnitText(String assignedUnitText) { this.assignedUnitText = assignedUnitText; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Integer getCitizenAlertCount() { return citizenAlertCount; }
    public void setCitizenAlertCount(Integer citizenAlertCount) { this.citizenAlertCount = citizenAlertCount; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getNeedsAmbulance() { return needsAmbulance; }
    public void setNeedsAmbulance(Boolean needsAmbulance) { this.needsAmbulance = needsAmbulance; }

    public Integer getMediaCount() { return mediaCount; }
    public void setMediaCount(Integer mediaCount) { this.mediaCount = mediaCount; }

    public Double getLocationAccuracyMeters() { return locationAccuracyMeters; }
    public void setLocationAccuracyMeters(Double locationAccuracyMeters) { this.locationAccuracyMeters = locationAccuracyMeters; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Map<String, Object> getStatusTimes() { return statusTimes; }
    public void setStatusTimes(Map<String, Object> statusTimes) { this.statusTimes = statusTimes; }

    public Boolean getLocationAvailable() { return locationAvailable; }
    public void setLocationAvailable(Boolean locationAvailable) { this.locationAvailable = locationAvailable; }

    public List<String> getTargetAgencies() { return targetAgencies; }
    public void setTargetAgencies(List<String> targetAgencies) { this.targetAgencies = targetAgencies; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isActive() {
        return status != null && !status.equalsIgnoreCase("resolved") && !status.equalsIgnoreCase("rejected");
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("reportCode", reportCode);
        map.put("reporterUid", reporterUid);
        map.put("title", title);
        map.put("category", category);
        map.put("priority", priority);
        map.put("status", status);
        map.put("locationText", locationText);
        map.put("sector", sector);
        map.put("latitude", latitude);
        map.put("longitude", longitude);
        map.put("infoNote", infoNote);
        map.put("assignedUnitText", assignedUnitText);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        map.put("durationMinutes", durationMinutes);
        map.put("citizenAlertCount", citizenAlertCount);
        map.put("rejectionReason", rejectionReason);
        map.put("description", description);
        map.put("needsAmbulance", needsAmbulance);
        map.put("mediaCount", mediaCount);
        map.put("locationAccuracyMeters", locationAccuracyMeters);
        map.put("source", source);
        map.put("statusTimes", statusTimes);
        map.put("locationAvailable", locationAvailable);
        if (targetAgencies != null) {
            map.put("targetAgencies", targetAgencies);
        }
        if (imageUrl != null && !imageUrl.isEmpty()) {
            map.put("imageUrl", imageUrl);
            map.put("photoUrl", imageUrl);
            map.put("hasPhoto", true);
        } else if (mediaCount != null && mediaCount > 0) {
            map.put("hasPhoto", true);
        }
        return map;
    }
}
