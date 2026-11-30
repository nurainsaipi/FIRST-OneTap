package com.kuatkuat.first.data.model;

import java.util.HashMap;
import java.util.Map;

public class EmergencyContact {
    private String id;
    private String name;
    private String relationship; // Spouse, Primary Care, Parent, Friend, etc.
    private String phone;
    private boolean isPrimary;
    private String note;

    public EmergencyContact() {
        // Required for Firestore
    }

    public EmergencyContact(String id, String name, String relationship, String phone, boolean isPrimary, String note) {
        this.id = id;
        this.name = name;
        this.relationship = relationship;
        this.phone = phone;
        this.isPrimary = isPrimary;
        this.note = note;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("relationship", relationship);
        map.put("phone", phone);
        map.put("isPrimary", isPrimary);
        map.put("note", note);
        return map;
    }
}
