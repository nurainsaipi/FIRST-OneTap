package com.kuatkuat.first.data.model;

import com.google.firebase.Timestamp;
import java.util.HashMap;
import java.util.Map;

public class AppNotification {
    private String id;
    private String userUid;
    private String type; // status, ai, sos, security
    private String title;
    private String body;
    private String statusLabel;
    private String reportCode;
    private boolean isRead;
    private boolean dismissed;
    private Timestamp createdAt;

    public AppNotification() {
        // Required for Firestore
    }

    public AppNotification(String id, String userUid, String type, String title, String body,
                           String statusLabel, String reportCode, boolean isRead, boolean dismissed,
                           Timestamp createdAt) {
        this.id = id;
        this.userUid = userUid;
        this.type = type;
        this.title = title;
        this.body = body;
        this.statusLabel = statusLabel;
        this.reportCode = reportCode;
        this.isRead = isRead;
        this.dismissed = dismissed;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserUid() { return userUid; }
    public void setUserUid(String userUid) { this.userUid = userUid; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }

    public String getReportCode() { return reportCode; }
    public void setReportCode(String reportCode) { this.reportCode = reportCode; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public boolean isDismissed() { return dismissed; }
    public void setDismissed(boolean dismissed) { this.dismissed = dismissed; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userUid", userUid);
        map.put("type", type);
        map.put("title", title);
        map.put("body", body);
        map.put("statusLabel", statusLabel);
        map.put("reportCode", reportCode);
        map.put("isRead", isRead);
        map.put("dismissed", dismissed);
        map.put("createdAt", createdAt);
        return map;
    }
}
