// Firestore Service Layer for FIRST Web Command Center
// Collections: reports, report_assignments, units
import {
  collection, doc, query, where, limit,
  getDocs, getDoc, onSnapshot, addDoc, updateDoc,
  runTransaction, serverTimestamp, documentId, increment
} from 'firebase/firestore';
import { db } from '../firebase/firebase';

/* ─── OFFICIAL 5 CATEGORIES ─── */
export const CATEGORY_LABEL = {
  fire:     'Kebakaran',
  crime:    'Kejahatan',
  traffic:  'Kecelakaan Lalu Lintas',
  medical:  'Medis',
  disaster: 'Bencana Alam',
};

export const CATEGORY_ICONS = {
  fire:     '🔥',
  crime:    '🛡️',
  traffic:  '🚗',
  medical:  '🏥',
  disaster: '🌊',
};

/* ─── DISTRIBUTION MATRIX (CANONICAL) ─── */
export const AGENCY_DISTRIBUTION = {
  fire:     ['fire_department'],
  crime:    ['police'],
  traffic:  ['police', 'hospital'],
  medical:  ['hospital'],
  disaster: ['police', 'hospital', 'fire_department'],
};

/* ─── ROLE JURISDICTION CHECK ─── */
export function isReportForRole(report, role) {
  if (!role || !report) return false;
  if (role === 'super_admin') return true;

  // 1. Verifikasi field targetAgencies jika dokumen memilikinya (alur form Task 1 / SOS)
  if (Array.isArray(report.targetAgencies) && report.targetAgencies.length > 0) {
    return report.targetAgencies.includes(role);
  }

  // 2. Pemetaan kanonikal resmi untuk data lama tanpa field targetAgencies:
  const cat = (report.category || '').toLowerCase();
  switch (cat) {
    case 'fire':
      return role === 'fire_department';
    case 'crime':
      return role === 'police';
    case 'traffic':
      return role === 'police' || role === 'hospital';
    case 'medical':
      return role === 'hospital';
    case 'disaster':
      return true; // Bencana alam (SOS) dapat melibatkan multi-unit jika ada penugasan
    default:
      return false;
  }
}

export const AGENCY_LABEL = {
  police:          'Kepolisian',
  hospital:        'Rumah Sakit',
  fire_department: 'Pemadam Kebakaran',
  super_admin:     'Komando Terpadu (Super Admin)',
};

/* ─── ASSIGNMENT STATUSES ─── */
export const ASSIGNMENT_STATUS = {
  submitted:   'Menunggu Unit',
  claimed:     'Diklaim',
  in_progress: 'Dalam Penanganan',
  completed:   'Selesai',
  rejected:    'Ditolak',
};

export const ASSIGNMENT_STATUS_BADGE = {
  submitted:   'badge-yellow',
  claimed:     'badge-blue',
  in_progress: 'badge-teal',
  completed:   'badge-green',
  rejected:    'badge-red',
};

/* ─── SAMPLE FALLBACK DATA (LABELED SIMULATION) ─── */
export const SAMPLE_REPORTS = [
  {
    id: 'REP-89240',
    category: 'traffic',
    priority: 1,
    status: 'in_progress',
    locationAddress: 'Jl. Jend. Sudirman Km. 4 (Depan FX Sudirman), Jakarta Pusat',
    locationLatitude: -6.2255,
    locationLongitude: 106.8042,
    locationAccuracyMeters: 4.2,
    description: 'Tabrakan ganda motor vs minibus di jalur cepat. Dua korban membutuhkan evakuasi medis dan pengaturan lalu lintas.',
    needsAmbulance: true,
    reporterName: 'Warga Terverifikasi',
    reporterPhone: '0812-3456-7890',
    mediaCount: 2,
    hasPhoto: true,
    source: 'citizen',
    createdAt: { seconds: Math.floor(Date.now() / 1000) - 240 },
    aiAnalysis: {
      isDemo: true,
      confidence: 96,
      visualTag: 'Kecelakaan Lalu Lintas Ringan-Sedang',
      notes: 'Terdeteksi 2 kendaraan roda dua dan serpihan jalan. Disarankan evakuasi medis segera.',
      manualVerificationRecommended: false,
    },
    assignments: [
      {
        id: 'ASG-89240-POL',
        agency: 'police',
        status: 'in_progress',
        assignedUnitUid: 'unit-pol-01',
        assignedUnitName: 'Patroli Sektor Tanah Abang',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 180 },
        startedAt: { seconds: Math.floor(Date.now() / 1000) - 120 },
      },
      {
        id: 'ASG-89240-HOS',
        agency: 'hospital',
        status: 'claimed',
        assignedUnitUid: 'unit-med-01',
        assignedUnitName: 'Ambulans IGD RS Cipto',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 150 },
      },
      {
        id: 'ASG-89240-FIR',
        agency: 'fire_department',
        status: 'submitted',
        assignedUnitUid: null,
        assignedUnitName: null,
      },
    ],
  },
  {
    id: 'REP-89244',
    category: 'fire',
    priority: 1,
    status: 'claimed',
    locationAddress: 'Jl. Kramat Raya No. 42 (Ruko Percetakan), Senen, Jakarta Pusat',
    locationLatitude: -6.1850,
    locationLongitude: 106.8450,
    locationAccuracyMeters: 5.0,
    description: 'Asap hitam tebal membumbung dari lantai 2 ruko percetakan. Bau kabel terbakar tercium menyengat.',
    needsAmbulance: false,
    reporterName: 'Saksi Mata Lapangan',
    reporterPhone: '0813-9876-5432',
    mediaCount: 1,
    hasPhoto: true,
    source: 'citizen',
    createdAt: { seconds: Math.floor(Date.now() / 1000) - 600 },
    aiAnalysis: {
      isDemo: true,
      confidence: 92,
      visualTag: 'Indikasi Asap Struktur Bangunan',
      notes: 'Pola visual asap pekat. Sesuai dengan kategori Kebakaran yang dilaporkan masyarakat.',
      manualVerificationRecommended: false,
    },
    assignments: [
      {
        id: 'ASG-89244-FIR',
        agency: 'fire_department',
        status: 'claimed',
        assignedUnitUid: 'unit-dam-01',
        assignedUnitName: 'Damkar Sektor Senen (Unit 02)',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 450 },
      },
    ],
  },
  {
    id: 'REP-89248',
    category: 'medical',
    priority: 1,
    status: 'submitted',
    locationAddress: 'Stasiun KRL Tebet (Peron 2), Tebet, Jakarta Selatan',
    locationLatitude: -6.2260,
    locationLongitude: 106.8580,
    locationAccuracyMeters: 3.0,
    description: 'Penumpang lansia mendadak tidak sadarkan diri di peron stasiun. Membutuhkan pertolongan pertama paramedis.',
    needsAmbulance: true,
    reporterName: 'Petugas Stasiun',
    reporterPhone: '0857-1122-3344',
    mediaCount: 0,
    hasPhoto: false,
    source: 'sos',
    createdAt: { seconds: Math.floor(Date.now() / 1000) - 900 },
    aiAnalysis: null,
    assignments: [
      {
        id: 'ASG-89248-HOS',
        agency: 'hospital',
        status: 'submitted',
        assignedUnitUid: null,
        assignedUnitName: null,
      },
    ],
  },
  {
    id: 'REP-89251',
    category: 'disaster',
    priority: 2,
    status: 'in_progress',
    locationAddress: 'Jl. Rasuna Said (Kuningan Timur), Setiabudi, Jakarta Selatan',
    locationLatitude: -6.2190,
    locationLongitude: 106.8310,
    locationAccuracyMeters: 6.5,
    description: 'Pohon beringin besar tumbang menimpa kabel listrik dan menghalangi 2 lajur jalan protokol pasca hujan lebat.',
    needsAmbulance: false,
    reporterName: 'Warga Pengguna Jalan',
    reporterPhone: '0821-4455-6677',
    mediaCount: 1,
    hasPhoto: true,
    source: 'citizen',
    createdAt: { seconds: Math.floor(Date.now() / 1000) - 1500 },
    aiAnalysis: {
      isDemo: true,
      confidence: 94,
      visualTag: 'Pohon Tumbang & Rintangan Jalan',
      notes: 'Bencana alam / cuaca ekstrem. Rintangan jalan besar.',
      manualVerificationRecommended: false,
    },
    assignments: [
      {
        id: 'ASG-89251-POL',
        agency: 'police',
        status: 'in_progress',
        assignedUnitUid: 'unit-pol-02',
        assignedUnitName: 'Polantas Pos Kuningan',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 1200 },
        startedAt: { seconds: Math.floor(Date.now() / 1000) - 1000 },
      },
      {
        id: 'ASG-89251-FIR',
        agency: 'fire_department',
        status: 'in_progress',
        assignedUnitUid: 'unit-dam-02',
        assignedUnitName: 'Damkar Unit Rescue Evakuasi Pohon',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 1100 },
        startedAt: { seconds: Math.floor(Date.now() / 1000) - 950 },
      },
      {
        id: 'ASG-89251-HOS',
        agency: 'hospital',
        status: 'completed',
        assignedUnitUid: 'unit-med-02',
        assignedUnitName: 'Ambulans Siaga Keliling',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 1300 },
        startedAt: { seconds: Math.floor(Date.now() / 1000) - 1100 },
        completedAt: { seconds: Math.floor(Date.now() / 1000) - 800 },
      },
    ],
  },
  {
    id: 'REP-89190',
    category: 'crime',
    priority: 2,
    status: 'completed',
    locationAddress: 'Jl. Mangga Dua Raya (Kompleks Ruko), Jakarta Utara',
    locationLatitude: -6.1360,
    locationLongitude: 106.8280,
    locationAccuracyMeters: 4.0,
    description: 'Pencurian sepeda motor di area parkir ruko berhasil digagalkan warga sekitar.',
    needsAmbulance: false,
    reporterName: 'Saksi Keamanan',
    reporterPhone: '0819-2233-4455',
    mediaCount: 0,
    hasPhoto: false,
    source: 'citizen',
    createdAt: { seconds: Math.floor(Date.now() / 1000) - 86400 },
    aiAnalysis: null,
    assignments: [
      {
        id: 'ASG-89190-POL',
        agency: 'police',
        status: 'completed',
        assignedUnitUid: 'unit-pol-03',
        assignedUnitName: 'Reskrim Polsek Pademangan',
        claimedAt: { seconds: Math.floor(Date.now() / 1000) - 86000 },
        startedAt: { seconds: Math.floor(Date.now() / 1000) - 85500 },
        completedAt: { seconds: Math.floor(Date.now() / 1000) - 82000 },
      },
    ],
  },
];

/* ─── REALTIME LISTENER FOR REPORTS BASED ON ROLE & ASSIGNMENTS ─── */
export function listenReports(role, onData, onError) {
  // If Firestore instance is not available, return an empty list and a no-op unsubscribe.
  if (!db) {
    console.warn('Firebase Firestore instance not available – returning empty report list.');
    if (typeof onData === 'function') onData([]);
    return () => {};
  }

  // Handle missing or invalid role
  if (!role) {
    if (typeof onData === 'function') onData([]);
    return () => {};
  }

  // Case 1: super_admin sees all reports synchronized with assignments
  if (role === 'super_admin') {
    try {
      const qReports = query(collection(db, 'reports'), limit(100));
      const qAssignments = query(collection(db, 'report_assignments'), limit(300));

      let latestReportDocs = [];
      let latestAssignmentDocs = [];
      let reportsLoaded = false;

      function emitSuperAdminReports() {
        if (!reportsLoaded) return;

        // Map assignments per reportId
        const assignmentMap = new Map();
        latestAssignmentDocs.forEach((d) => {
          const data = d.data();
          if (data && data.reportId) {
            if (!assignmentMap.has(data.reportId)) {
              assignmentMap.set(data.reportId, []);
            }
            assignmentMap.get(data.reportId).push({ id: d.id, ...data });
          }
        });

        const combined = latestReportDocs.map((d) => {
          const r = { id: d.id, ...d.data() };
          const asgs = assignmentMap.get(r.id) || [];

          let computedStatus = r.status || 'submitted';
          let assignmentStatus = undefined;

          if (asgs.length > 0) {
            const allCompleted = asgs.every(a => a.status === 'completed' || a.status === 'rejected');
            const anyCompleted = asgs.some(a => a.status === 'completed');
            const anyInProgress = asgs.some(a => a.status === 'in_progress');
            const anyClaimed = asgs.some(a => a.status === 'claimed');

            // Cek instansi utama berdasarkan kategori laporan
            const primaryAgency = r.category === 'fire'
              ? 'fire_department'
              : r.category === 'medical'
              ? 'hospital'
              : 'police';
            const primaryAsg = asgs.find(a => a.agency === primaryAgency);

            if (r.status === 'resolved' || r.status === 'completed' || allCompleted) {
              computedStatus = 'completed';
              assignmentStatus = 'completed';
            } else if (primaryAsg && (primaryAsg.status === 'completed' || primaryAsg.status === 'rejected')) {
              computedStatus = 'completed';
              assignmentStatus = primaryAsg.status;
            } else if (anyCompleted && asgs.length === 1) {
              computedStatus = 'completed';
              assignmentStatus = 'completed';
            } else if (anyInProgress || (primaryAsg && primaryAsg.status === 'in_progress')) {
              computedStatus = 'in_progress';
              assignmentStatus = 'in_progress';
            } else if (anyClaimed || (primaryAsg && primaryAsg.status === 'claimed')) {
              computedStatus = 'claimed';
              assignmentStatus = 'claimed';
            } else {
              computedStatus = asgs[0]?.status || r.status || 'submitted';
              assignmentStatus = asgs[0]?.status;
            }
          } else {
            if (r.status === 'resolved' || r.status === 'completed') {
              computedStatus = 'completed';
            }
          }

          return {
            ...r,
            status: computedStatus,
            assignmentStatus: assignmentStatus || computedStatus,
            assignments: asgs,
          };
        });

        combined.sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
        onData(combined);
      }

      const unsubReports = onSnapshot(
        qReports,
        (snap) => {
          latestReportDocs = snap.docs;
          reportsLoaded = true;
          emitSuperAdminReports();
        },
        (error) => {
          if (typeof onError === 'function') onError(error);
        }
      );

      const unsubAssignments = onSnapshot(
        qAssignments,
        (snap) => {
          latestAssignmentDocs = snap.docs;
          emitSuperAdminReports();
        },
        (err) => {
          console.warn('Super Admin assignments listener warning:', err);
        }
      );

      return () => {
        try { unsubReports(); } catch { /* noop */ }
        try { unsubAssignments(); } catch { /* noop */ }
      };
    } catch (err) {
      if (typeof onError === 'function') onError(err);
      return () => {};
    }
  }

  // Case 2: Unit roles ('police', 'hospital', 'fire_department')
  if (['police', 'hospital', 'fire_department'].includes(role)) {
    try {
      // 1. Query langsung ke koleksi 'reports' menggunakan filter targetAgencies (sesuai Firestore Security Rules)
      const qReports = query(
        collection(db, 'reports'),
        where('targetAgencies', 'array-contains', role),
        limit(100)
      );

      // 2. Query ke 'report_assignments' untuk mengambil status klaim, unit penanganan, dan reminder realtime
      const qAssignments = query(
        collection(db, 'report_assignments'),
        where('agency', '==', role),
        limit(300)
      );

      let latestReportDocs = [];
      let latestAssignmentDocs = [];
      let reportsLoaded = false;

      function emitUnitReports() {
        if (!reportsLoaded) return;

        // Petakan assignment per reportId
        const assignmentMap = new Map();
        latestAssignmentDocs.forEach((docSnap) => {
          const data = docSnap.data();
          if (data && data.reportId) {
            assignmentMap.set(data.reportId, { id: docSnap.id, ...data });
          }
        });

        const combined = [];
        latestReportDocs.forEach((docSnap) => {
          const r = { id: docSnap.id, ...docSnap.data() };
          // Pastikan yurisdiksi sesuai role
          if (isReportForRole(r, role)) {
            const asg = assignmentMap.get(r.id);
            const unitReport = {
              ...r,
              status: asg?.status || r.status || 'submitted',
              assignmentStatus: asg?.status,
              assignmentId: asg?.id,
              assignedUnitUid: asg?.assignedUnitUid || r.assignedUnitUid,
              assignedUnitName: asg?.assignedUnitName || r.assignedUnitName,
              reminderAt: asg?.reminderAt || r.lastReminderAt,
              reminderMessage: asg?.reminderMessage,
              reminderCount: asg?.reminderCount || 0,
            };
            combined.push(unitReport);
          }
        });

        // Urutkan berdasarkan waktu pembuatan terbaru
        combined.sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
        onData(combined);
      }

      const unsubReports = onSnapshot(
        qReports,
        (snap) => {
          latestReportDocs = snap.docs;
          reportsLoaded = true;
          emitUnitReports();
        },
        (reportsErr) => {
          if (typeof onError === 'function') {
            onError(reportsErr);
          } else {
            console.warn(`Firestore reports listener for ${role} error:`, reportsErr);
          }
        }
      );

      const unsubAssignments = onSnapshot(
        qAssignments,
        (snap) => {
          latestAssignmentDocs = snap.docs;
          emitUnitReports();
        },
        (assignErr) => {
          console.warn(`Firestore assignments listener for ${role} warning:`, assignErr);
        }
      );

      return () => {
        try { unsubReports(); } catch { /* noop */ }
        try { unsubAssignments(); } catch { /* noop */ }
      };
    } catch (err) {
      if (typeof onError === 'function') onError(err);
      return () => {};
    }
  }

  // Any other role / unknown
  console.warn('listenReports: role tidak dikenali:', role);
  if (typeof onData === 'function') onData([]);
  return () => {};
}

/* ─── GET SINGLE REPORT ─── */
export async function getReportById(reportId) {
  if (!db) {
    return SAMPLE_REPORTS.find(r => r.id === reportId) || null;
  }
  try {
    const snap = await getDoc(doc(db, 'reports', reportId));
    if (snap.exists()) {
      return { id: snap.id, ...snap.data() };
    }
    return SAMPLE_REPORTS.find(r => r.id === reportId) || null;
  } catch (err) {
    return SAMPLE_REPORTS.find(r => r.id === reportId) || null;
  }
}

/* ─── REALTIME ASSIGNMENTS BY REPORT ─── */
export function listenAssignments(reportId, role, callback) {
  // No dummy data fallback – return empty list on error or empty snapshot.
  if (!db) {
    console.warn('Firestore instance not available – returning empty assignments list.');
    callback([]);
    return () => {};
  }

  try {
    let q = query(
      collection(db, 'report_assignments'),
      where('reportId', '==', reportId)
    );
    // Apply agency filter unless the user is a super admin.
    if (role && role !== 'super_admin') {
      q = query(q, where('agency', '==', role));
    }
    return onSnapshot(
      q,
      (snap) => {
        if (snap.empty) {
          // No assignments for this report/agency – return empty array.
          callback([]);
          return;
        }
        callback(snap.docs.map(d => ({ id: d.id, ...d.data() })));
      },
      (err) => {
        console.warn('Assignments listener error:', err.message);
        callback([]);
      }
    );
  } catch (err) {
    console.warn('Exception setting up assignments listener:', err);
    callback([]);
    return () => {};
  }
}
  
/* ─── TRANSACTIONAL CLAIM ASSIGNMENT ─── */
export async function claimAssignmentTransaction(assignmentId, unitUid, unitName) {
  if (!db) {
    // Local simulation
    SAMPLE_REPORTS.forEach(r => {
      r.assignments?.forEach(a => {
        if (a.id === assignmentId) {
          a.status = 'claimed';
          a.assignedUnitUid = unitUid;
          a.assignedUnitName = unitName;
          a.claimedAt = { seconds: Math.floor(Date.now() / 1000) };
        }
      });
    });
    return;
  }

  const ref = doc(db, 'report_assignments', assignmentId);
  await runTransaction(db, async (tx) => {
    const snap = await tx.get(ref);
    if (!snap.exists()) throw new Error('Penugasan tidak ditemukan.');
    const data = snap.data();
    if (data.assignedUnitUid && data.assignedUnitUid !== unitUid) {
      throw new Error(`Penugasan sudah diklaim oleh unit ${data.assignedUnitName || 'lain'}.`);
    }
    tx.update(ref, {
      status: 'claimed',
      assignedUnitUid: unitUid,
      assignedUnitName: unitName,
      claimedAt: serverTimestamp(),
    });
  });

  // Sinkronkan dokumen induk ke status in_progress
  try {
    const snap = await getDoc(ref);
    if (snap.exists() && snap.data().reportId) {
      await updateDoc(doc(db, 'reports', snap.data().reportId), {
        status: 'in_progress',
        updatedAt: serverTimestamp(),
      });
    }
  } catch (err) {
    // Non-blocking
  }
}

/* ─── UPDATE ASSIGNMENT STATUS ─── */
export async function updateAssignmentStatusAction(assignmentId, newStatus, extra = {}) {
  if (!db) {
    SAMPLE_REPORTS.forEach(r => {
      r.assignments?.forEach(a => {
        if (a.id === assignmentId) {
          a.status = newStatus;
          if (newStatus === 'in_progress') a.startedAt = { seconds: Math.floor(Date.now() / 1000) };
          if (newStatus === 'completed') a.completedAt = { seconds: Math.floor(Date.now() / 1000) };
          if (newStatus === 'rejected') {
            a.rejectedAt = { seconds: Math.floor(Date.now() / 1000) };
            a.rejectionReason = extra.rejectionReason || 'Ditolak';
          }
        }
      });
    });
    return;
  }

  const ref = doc(db, 'report_assignments', assignmentId);
  const payload = {
    status: newStatus,
    ...extra,
  };
  if (newStatus === 'in_progress') payload.startedAt = serverTimestamp();
  if (newStatus === 'completed') payload.completedAt = serverTimestamp();
  if (newStatus === 'rejected') payload.rejectedAt = serverTimestamp();

  await updateDoc(ref, payload);

  // Sinkronisasi status induk dokumen reports jika seluruh penugasan selesai
  try {
    const snap = await getDoc(ref);
    if (snap.exists()) {
      const data = snap.data();
      const reportId = data.reportId;
      if (reportId) {
        const qAll = query(collection(db, 'report_assignments'), where('reportId', '==', reportId));
        const allSnap = await getDocs(qAll);
        let allFinished = true;
        let anyInProgress = false;
        allSnap.docs.forEach(d => {
          const st = d.id === assignmentId ? newStatus : d.data().status;
          if (st !== 'completed' && st !== 'rejected') {
            allFinished = false;
          }
          if (st === 'in_progress') {
            anyInProgress = true;
          }
        });

        const reportRef = doc(db, 'reports', reportId);
        if (allFinished || (newStatus === 'completed' && data.agency === 'fire_department')) {
          await updateDoc(reportRef, {
            status: 'resolved',
            updatedAt: serverTimestamp(),
          });
        } else if (anyInProgress || newStatus === 'in_progress') {
          await updateDoc(reportRef, {
            status: 'in_progress',
            updatedAt: serverTimestamp(),
          });
        }
      }
    }
  } catch (syncErr) {
    console.warn('Sync report status error:', syncErr);
  }
}

/* ─── SEND AGENCY REMINDER (ADMIN TO UNIT) ─── */
export async function sendAgencyReminder(assignmentId, reportId, message) {
  if (!db) {
    SAMPLE_REPORTS.forEach(r => {
      r.assignments?.forEach(a => {
        if (a.id === assignmentId) {
          a.reminderAt = { seconds: Math.floor(Date.now() / 1000) };
          a.reminderCount = (a.reminderCount || 0) + 1;
          a.reminderMessage = message || 'Pengingat dari Komando Terpadu.';
        }
      });
    });
    return;
  }

  const assignRef = doc(db, 'report_assignments', assignmentId);
  await updateDoc(assignRef, {
    reminderAt: serverTimestamp(),
    reminderCount: increment(1),
    reminderMessage: message || 'Peringatan dari Admin: Segera lakukan penanganan dan tindak lanjut laporan ini.',
    reminderFrom: 'Komando Terpadu (Admin)',
    updatedAt: serverTimestamp(),
  });

  if (reportId) {
    try {
      const reportRef = doc(db, 'reports', reportId);
      await updateDoc(reportRef, {
        hasActiveReminder: true,
        lastReminderAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } catch (err) {
      // Non-blocking
    }
  }
}

/* ─── FORMATTERS ─── */
export function formatTime(ts) {
  if (!ts) return '-';
  const d = ts.toDate ? ts.toDate() : new Date((ts.seconds || 0) * 1000);
  return d.toLocaleString('id-ID', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
}

export function timeAgo(ts) {
  if (!ts) return '';
  const d = ts.toDate ? ts.toDate() : new Date((ts.seconds || 0) * 1000);
  const diff = Math.floor((Date.now() - d.getTime()) / 1000);
  if (diff < 60) return `${diff}d lalu`;
  if (diff < 3600) return `${Math.floor(diff/60)}m lalu`;
  if (diff < 86400) return `${Math.floor(diff/3600)}j lalu`;
  return `${Math.floor(diff/86400)}h lalu`;
}
