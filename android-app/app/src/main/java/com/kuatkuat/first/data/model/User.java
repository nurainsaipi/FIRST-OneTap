package com.kuatkuat.first.data.model;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String countryCode;
    private String role;
    private long createdAt;
    private String citizenCode;
    private String bloodType;
    private String medicalConditions;
    private String sector;
    private String homeAddress;

    public User() {
        // Required for Firestore deserialization
    }

    public static String generateCitizenCode(String uid) {
        if (uid != null && !uid.trim().isEmpty()) {
            String clean = uid.trim();
            int len = Math.min(5, clean.length());
            return "FR-CIT-" + clean.substring(0, len).toUpperCase(Locale.US);
        }
        return "";
    }

    public User(String uid, String fullName, String email, String phoneNumber, String countryCode, String role, long createdAt) {
        this(uid, fullName, email, phoneNumber, countryCode, role, createdAt, "", "O+");
    }

    public User(String uid, String fullName, String email, String phoneNumber, String countryCode, String role, long createdAt, String homeAddress, String bloodType) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.countryCode = countryCode;
        this.role = role;
        this.createdAt = createdAt;
        this.citizenCode = generateCitizenCode(uid);
        this.homeAddress = homeAddress != null ? homeAddress : "";
        this.bloodType = bloodType != null && !bloodType.isEmpty() ? bloodType : "-";
        this.medicalConditions = "Tidak ada riwayat alergi";
        this.sector = "";
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getCitizenCode() {
        if (citizenCode == null || citizenCode.isEmpty() || "FR-CIT-88219".equals(citizenCode)) {
            citizenCode = generateCitizenCode(uid);
        }
        return citizenCode != null ? citizenCode : "";
    }

    public void setCitizenCode(String citizenCode) {
        this.citizenCode = citizenCode;
    }

    public String getBloodType() {
        return (bloodType != null && !bloodType.isEmpty()) ? bloodType : "-";
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public String getMedicalConditions() {
        return medicalConditions != null ? medicalConditions : "Tidak ada riwayat alergi";
    }

    public void setMedicalConditions(String medicalConditions) {
        this.medicalConditions = medicalConditions;
    }

    public String getHomeAddress() {
        return homeAddress != null ? homeAddress : "";
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public String getSector() {
        return sector != null ? sector : "";
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("fullName", fullName);
        map.put("email", email);
        map.put("phoneNumber", phoneNumber);
        map.put("countryCode", countryCode);
        map.put("role", role != null ? role : "citizen");
        map.put("createdAt", createdAt);
        map.put("citizenCode", getCitizenCode());
        map.put("bloodType", getBloodType());
        map.put("medicalConditions", getMedicalConditions());
        map.put("homeAddress", getHomeAddress());
        map.put("sector", getSector());
        return map;
    }
}
