package com.kuatkuat.first.utils;

import com.google.firebase.Timestamp;
import com.kuatkuat.first.data.model.AppNotification;
import com.kuatkuat.first.data.model.EmergencyContact;
import com.kuatkuat.first.data.model.Report;

import java.util.ArrayList;
import java.util.Date;
import com.kuatkuat.first.data.model.ReportAssignment;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class SampleData {


    private static List<Report> cachedReports = null;
    private static List<ReportAssignment> cachedAssignments = null;

    public static synchronized void addSampleAssignment(String id, String agency, Map<String, Object> data) {
        if (cachedAssignments == null) {
            cachedAssignments = new ArrayList<>();
        }
        // Remove any existing assignment with same id (idempotent)
        cachedAssignments.removeIf(a -> a.getId() != null && a.getId().equals(id));
        // Extract fields safely
        String reportId = (String) data.getOrDefault("reportId", "");
        String status = (String) data.getOrDefault("status", "submitted");
        Timestamp created = (Timestamp) data.getOrDefault("createdAt", new Timestamp(new Date()));
        Timestamp updated = (Timestamp) data.getOrDefault("updatedAt", new Timestamp(new Date()));
        Boolean needsAmbulance = (Boolean) data.get("needsAmbulance");
        ReportAssignment assign = new ReportAssignment(id, reportId, agency, status, created, updated, needsAmbulance);
        cachedAssignments.add(assign);
    }

    public static synchronized List<ReportAssignment> getSampleAssignments() {
        if (cachedAssignments == null) {
            cachedAssignments = new ArrayList<>();
        }
        return new ArrayList<>(cachedAssignments);
    }

    public static synchronized void clearSampleAssignments() {
        if (cachedAssignments != null) {
            cachedAssignments.clear();
        }
    }


    public static synchronized void addSampleReport(Report report) {
        if (cachedReports == null) {
            getSampleReports();
        }
        cachedReports.add(0, report);
    }

    public static synchronized Report findSampleReport(String idOrCode) {
        if (cachedReports == null) {
            getSampleReports();
        }
        for (Report r : cachedReports) {
            if (idOrCode != null && (idOrCode.equals(r.getId()) || idOrCode.equalsIgnoreCase(r.getReportCode()))) {
                return r;
            }
        }
        return null;
    }

    public static synchronized List<Report> getSampleReports() {
        if (cachedReports != null) {
            return new ArrayList<>(cachedReports);
        }

        List<Report> list = new ArrayList<>();
        long now = System.currentTimeMillis();

        // 1. FR-9042
        list.add(new Report(
                "sample-rep-1",
                "FR-9042",
                "sample-user",
                "Traffic Accident: Dual Vehicle Collision",
                "traffic",
                1,
                "assistance_dispatched",
                "Market St & 4th Ave • Sector 4",
                "Sector 4",
                37.7749, -122.4194,
                "Dispatched: Paramedic Unit 12 & Engine 4 en route",
                "Paramedic Unit 12 & Engine 4",
                new Timestamp(new Date(now - 18 * 60 * 1000)),
                new Timestamp(new Date(now - 18 * 60 * 1000)),
                null,
                null,
                null
        ));

        // 2. FR-8891
        list.add(new Report(
                "sample-rep-2",
                "FR-8891",
                "sample-user",
                "Medical Emergency: Cardiac Triage",
                "medical",
                1,
                "in_progress",
                "742 Evergreen Terrace • Sector 2",
                "Sector 2",
                37.7833, -122.4167,
                "On Scene: Ambulance Bravo-2 attending civilian",
                "Ambulance Bravo-2",
                new Timestamp(new Date(now - 3 * 60 * 60 * 1000)),
                new Timestamp(new Date(now - 3 * 60 * 60 * 1000)),
                null,
                null,
                null
        ));

        // 3. FR-7640
        list.add(new Report(
                "sample-rep-3",
                "FR-7640",
                "sample-user",
                "Fire & Smoke: Electrical Substation",
                "fire",
                2,
                "resolved",
                "Mission District Industrial Park",
                "Sector 1",
                37.7599, -122.4148,
                "Debrief: Hazard contained. All 3 civilian units cleared safely without casualty.",
                "Engine 4",
                new Timestamp(new Date(now - 24 * 60 * 60 * 1000)),
                new Timestamp(new Date(now - 24 * 60 * 60 * 1000)),
                42,
                null,
                null
        ));

        // 4. FR-9105
        list.add(new Report(
                "sample-rep-4",
                "FR-9105",
                "sample-user",
                "Infrastructure: Gas Odor Detected",
                "infrastructure",
                2,
                "under_verification",
                "Pine & Montgomery St",
                "Sector 3",
                37.7915, -122.4038,
                "Awaiting atmospheric tele-sensor ping & utility operator cross dispatch confirmation.",
                null,
                new Timestamp(new Date(now - 5 * 60 * 1000)),
                new Timestamp(new Date(now - 5 * 60 * 1000)),
                null,
                2,
                null
        ));

        // 5. FR-7512
        list.add(new Report(
                "sample-rep-5",
                "FR-7512",
                "sample-user",
                "False Alarm: Suspicious Audio Flare",
                "other",
                3,
                "rejected",
                "1200 Market Street",
                "Sector 4",
                37.7785, -122.4150,
                "Acoustic Log #882",
                null,
                new Timestamp(new Date(now - 5 * 24 * 60 * 60 * 1000)),
                new Timestamp(new Date(now - 5 * 24 * 60 * 60 * 1000)),
                null,
                null,
                "Verified duplicate acoustic trigger from planned construction siren testing."
        ));

        cachedReports = list;
        return new ArrayList<>(cachedReports);
    }

    public static List<AppNotification> getSampleNotifications() {
        List<AppNotification> list = new ArrayList<>();
        long now = System.currentTimeMillis();

        // 1. Today (4m ago)
        list.add(new AppNotification(
                "notif-1",
                "sample-user",
                "status",
                "Emergency Broadcast",
                "Paramedic Unit 12 & Engine 4 dispatched to Market St & 4th Ave. Current ETA 3 minutes.",
                "Assistance Coordinated",
                "FR-9042",
                false,
                false,
                new Timestamp(new Date(now - 4 * 60 * 1000))
        ));

        // 2. Today (18m ago)
        list.add(new AppNotification(
                "notif-2",
                "sample-user",
                "ai",
                "AI Telemetry Assessment",
                "Visual evidence verified 98% collision confidence with active smoke warning. Priority 2 alert assigned.",
                "Verified",
                "FR-9042",
                false,
                false,
                new Timestamp(new Date(now - 18 * 60 * 1000))
        ));

        // 3. Today (22m ago)
        list.add(new AppNotification(
                "notif-3",
                "sample-user",
                "sos",
                "SOS Broadcast Confirmation",
                "Rapid GPS telemetry packet sent to Central Dispatcher Desk for Incident #FR-9042.",
                "Emergency SOS",
                "FR-9042",
                false,
                false,
                new Timestamp(new Date(now - 22 * 60 * 1000))
        ));

        // 4. Yesterday (20:15)
        long yesterdayEvening = now - 24 * 60 * 60 * 1000;
        list.add(new AppNotification(
                "notif-4",
                "sample-user",
                "status",
                "Incident Resolved • #FR-7640",
                "Engine 4 confirmed electrical fire neutralized and perimeter restored safe at Mission District.",
                "Resolved",
                "FR-7640",
                true,
                false,
                new Timestamp(new Date(yesterdayEvening))
        ));

        // 5. Yesterday (14:02)
        long yesterdayAfternoon = now - 30 * 60 * 60 * 1000;
        list.add(new AppNotification(
                "notif-5",
                "sample-user",
                "security",
                "Security Protocol Login Verification",
                "Biometric FaceID authenticated session from authorized device.",
                "Security",
                null,
                true,
                false,
                new Timestamp(new Date(yesterdayAfternoon))
        ));

        return list;
    }

    public static List<EmergencyContact> getSampleEmergencyContacts() {
        List<EmergencyContact> list = new ArrayList<>();
        list.add(new EmergencyContact(
                "contact-1",
                "Sarah Morgan",
                "Spouse",
                "+1 (555) 987-6543",
                true,
                "Primary Contact • Instant SMS & Audio Link"
        ));
        list.add(new EmergencyContact(
                "contact-2",
                "Dr. David Vance",
                "Primary Care",
                "+1 (555) 432-1098",
                false,
                "Medical Direct Telemetry Priority"
        ));
        return list;
    }
}
