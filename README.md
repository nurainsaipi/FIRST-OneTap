# FIRST - Fire, Incident, Response, Safety & Tracking



> An Integrated Emergency Reporting and Response Management System Based on Android & Web

FIRST is a real-time emergency management platform that connects citizens reporting emergencies with three emergency response agencies: **Police, Hospitals, and Fire Departments** - supported by a web-based Command Center for cross-agency coordination.

---

## Key Features

### Android App (Citizen Application)

- Emergency incident reporting based on multiple categories: Fire, Crime, Traffic Accidents, Medical Emergencies, and Disasters.
- **Emergency SOS** - a one-tap feature to instantly submit an emergency report with GPS location.
- Upload photo evidence directly using the device camera.
- Verified reporter verification.
- Real-time emergency report status tracking.

### Web Dashboard (Command Center)

- **Overview Dashboard** - statistics of active, completed, and rejected reports for each agency.
- **Incoming Reports** - real-time lists of reports relevant to each agency.
- **Report Details** - claim, start handling, complete, or reject assignments.
- **Monitoring Map** - visualization of active incident locations through an interactive map powered by Leaflet.
- **Report History** - archives of previously handled reports.
- **Independent Multi-Agency Management** - Police, Hospitals, and Fire Departments maintain their own response statuses for each report.
- **Super Admin** — monitors all reports across every agency.
- Bilingual User Interface (Indonesian / English).

---

## Technology Stack

| Component | Technology |
|---|---|
| Android App | Java, Android SDK, Firebase Authentication, Firestore |
| Web Dashboard | React 19, Vite 8, React Router 7 |
| Data Visualization | Recharts 3, Leaflet |
| Backend | Firebase Firestore (NoSQL, Real-time Database) |
| Authentication | Firebase Authentication |
| Security | Firestore Security Rules |

---

## Project Structure

```text
FIRST/
├── android-app/          # Citizen emergency reporting application
│   └── app/src/main/     # Java source code, XML layouts, and resources
├── web-dashboard/        # Web-based Command Center (React/Vite)
│   ├── src/
│   │   ├── pages/        # Dashboard, Reports, Map, History, Login
│   │   ├── services/     # firestoreService.js (Firestore listeners)
│   │   ├── contexts/     # AuthContext, LanguageContext
│   │   ├── components/   # Reusable UI components
│   │   └── firebase/     # Firebase configuration
│   └── package.json
├── documentation/        # Additional project documentation
├── firestore.rules       # Firestore Security Rules
└── .gitignore
```

---

## Setup & Installation

### Prerequisites

- Node.js ≥ 18
- Android Studio (Ladybug / 2024+)
- An active Firebase project

---

### Web Dashboard

```bash
# 1. Navigate to the web-dashboard directory
cd web-dashboard

# 2. Install dependencies
npm install

# 3. Create the environment configuration file
cp .env.example .env
# Add your Firebase project configuration

# 4. Start the development server
npm run dev

# 5. Build for production
npm run build
```

**Required `.env` Variables:**

```env
VITE_FIREBASE_API_KEY=
VITE_FIREBASE_AUTH_DOMAIN=
VITE_FIREBASE_PROJECT_ID=
VITE_FIREBASE_STORAGE_BUCKET=
VITE_FIREBASE_MESSAGING_SENDER_ID=
VITE_FIREBASE_APP_ID=
```

---

### Android App

1. Open the `android-app/` directory in **Android Studio**.
2. Make sure the `app/google-services.json` file is available from your Firebase Console configuration.
3. Sync the Gradle project.
4. Build and run the application on an emulator or a physical device (Android 7.0+).

---

## Firebase Setup

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Firebase Authentication** (Email/Password).
3. Enable **Cloud Firestore**.
4. Deploy the Firestore Security Rules from the `firestore.rules` file:
   - Open Firebase Console → Firestore Database → Rules.
   - Paste the contents of `firestore.rules`.
   - Click **Publish**.
5. Register both Android and Web applications in your Firebase project.
6. Download the `google-services.json` file for the Android application.
7. Copy the Web Firebase configuration into the `.env` file.

### Firestore Collection Structure

```text
reports/              # Emergency reports submitted by citizens
  └── {reportId}
        ├── category         # fire | crime | traffic | medical | disaster
        ├── targetAgencies   # Array: ["fire_department", "police", ...]
        ├── status           # pending | in_progress | completed | rejected
        └── location, description, photoUrl, timestamp, ...

report_assignments/   # Individual response status for each agency
  └── {assignmentId}
        ├── reportId
        ├── agencyRole       # police | hospital | fire_department
        └── status, claimedAt, completedAt, ...

units/                # Agency account profiles
  └── {uid}
        ├── role             # super_admin | police | hospital | fire_department
        └── name, createdAt, ...
```

---

## User Roles & Permissions

| Role | Access |
|---|---|
| `super_admin` | Monitors all emergency reports across all agencies. |
| `police` | Accesses crime and traffic-related reports. |
| `hospital` | Accesses medical and traffic-related reports. |
| `fire_department` | Accesses fire and disaster-related reports. |

---

## License

This project was developed for the **ITB Google Developer Group competition**.

All rights reserved by KuatKuat'Teams.

---

## Contributors

**KuatKuat'Teams**

## Team Members & Responsibilities

**Prepared by: KuatKuat'Teams**

| Name | Student ID | Role & Responsibilities |
|---|---|---|
| **Rizkha Ramadhani Hafifah** | CIT/2025 | IoT Development - responsible for IoT-related development and implementation. |
| **Nur’ain Muzdalifah Saipi** | CIT/2025 | Full-Stack Developer - responsible for Android application and Web Dashboard development, including system integration. |
| **Fina Maulida** | CIT/2025 | Data Management - responsible for data collection, organization, and analysis. |
| **Oca Arya Darma** | CIT/2025 | Product Ideation & UI/UX Design - responsible for feature development concepts, product ideas, and interface design. |

---


<p align="center">
  Developed for a safer community.
</p>
