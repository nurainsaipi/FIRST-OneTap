import { createContext, useContext, useEffect, useState } from 'react';
import { onAuthStateChanged, signInWithEmailAndPassword, signOut } from 'firebase/auth';
import { doc, getDoc } from 'firebase/firestore';
import { auth, db } from '../firebase/firebase';

const AuthContext = createContext(null);

/* ─── 4 OFFICIAL ROLES ONLY ─── */
export const OFFICIAL_ROLES = {
  super_admin: {
    label: 'Super Admin',
    agency: 'all',
    agencyLabel: 'Komando Terpadu FIRST',
    categories: ['fire', 'crime', 'traffic', 'medical', 'disaster'],
  },
  police: {
    label: 'Kepolisian',
    agency: 'police',
    agencyLabel: 'Kepolisian RI',
    categories: ['crime', 'traffic', 'disaster'],
  },
  hospital: {
    label: 'Rumah Sakit',
    agency: 'hospital',
    agencyLabel: 'Rumah Sakit & Layanan Medis',
    categories: ['medical', 'traffic', 'disaster'],
  },
  fire_department: {
    label: 'Pemadam Kebakaran',
    agency: 'fire_department',
    agencyLabel: 'Dinas Pemadam Kebakaran',
    categories: ['fire', 'disaster'],
  },
};

/* ─── PRESET TEST USERS (FOR TESTING & DEMO) ─── */
// Kept for reference but not used in production authentication.
export const PRESET_USERS = {
  'admin@first.emergency.id': {
    password: 'Password123!',
    profile: {
      uid: 'officer-super-admin-01',
      email: 'admin@first.emergency.id',
      displayName: 'Super Admin FIRST',
      role: 'super_admin',
      agency: 'all',
      agencyLabel: 'Komando Terpadu FIRST',
      unitName: 'Command Center Pusat',
    },
  },
  'polisi@first.emergency.id': {
    password: 'Password123!',
    profile: {
      uid: 'officer-police-01',
      email: 'polisi@first.emergency.id',
      displayName: 'Petugas Kepolisian',
      role: 'police',
      agency: 'police',
      agencyLabel: 'Kepolisian RI',
      unitName: 'Unit Patroli Polsek',
    },
  },
  'rumahsakit@first.emergency.id': {
    password: 'Password123!',
    profile: {
      uid: 'officer-hospital-01',
      email: 'rumahsakit@first.emergency.id',
      displayName: 'Petugas Rumah Sakit',
      role: 'hospital',
      agency: 'hospital',
      agencyLabel: 'Rumah Sakit & Layanan Medis',
      unitName: 'Unit Ambulans IGD',
    },
  },
  'damkar@first.emergency.id': {
    password: 'Password123!',
    profile: {
      uid: 'officer-fire-01',
      email: 'damkar@first.emergency.id',
      displayName: 'Petugas Pemadam Kebakaran',
      role: 'fire_department',
      agency: 'fire_department',
      agencyLabel: 'Dinas Pemadam Kebakaran',
      unitName: 'Unit Damkar Regu 1',
    },
  },
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    // Check saved session in sessionStorage
    const saved = sessionStorage.getItem('first_officer_session');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        setUser({ uid: parsed.uid, email: parsed.email });
        setProfile(parsed);
        setLoading(false);
        return;
      } catch (e) {
        sessionStorage.removeItem('first_officer_session');
      }
    }

    if (!auth) {
      setLoading(false);
      return;
    }

    const unsub = onAuthStateChanged(auth, async (firebaseUser) => {
      if (firebaseUser) {
        setUser(firebaseUser);
        try {
          if (db) {
            // Profile is stored under /units/{uid} per spec
            const snap = await getDoc(doc(db, 'units', firebaseUser.uid));
            if (snap.exists()) {
              const data = snap.data();
              // Validate role against official roles (excluding super_admin fallback)
              if (!OFFICIAL_ROLES[data.role]) {
                // Invalid or unauthorized role
                await signOut(auth);
                setError('Akun tidak memiliki akses ke dashboard.');
                setUser(null);
                setProfile(null);
              } else {
                setProfile({ uid: firebaseUser.uid, ...data });
              }
            } else {
              // No profile document
              await signOut(auth);
              setError('Profil petugas tidak ditemukan.');
              setUser(null);
              setProfile(null);
            }
          } else {
            // No Firestore instance – cannot verify profile
            await signOut(auth);
            setError('Firestore tidak tersedia untuk verifikasi profil.');
            setUser(null);
            setProfile(null);
          }
        } catch (e) {
          console.warn('Unit profile fetch warning:', e);
          await signOut(auth);
          setError('Gagal mengambil profil petugas.');
          setUser(null);
          setProfile(null);
        }
      } else {
        if (!sessionStorage.getItem('first_officer_session')) {
          setUser(null);
          setProfile(null);
        }
      }
      setLoading(false);
    });

    return unsub;
  }, []);

  async function login(email, password) {
    setError('');
    setLoading(true);

    const clean = email.trim().toLowerCase();

    if (!auth) {
      setError('Firebase Auth belum siap.');
      setLoading(false);
      throw new Error('Firebase Auth belum siap.');
    }

    try {
      await signInWithEmailAndPassword(auth, clean, password);
      // onAuthStateChanged will handle profile loading and validation
    } catch (err) {
      let msg = 'Email atau password tidak valid.';
      if (err.code === 'auth/too-many-requests') {
        msg = 'Terlalu banyak percobaan login. Coba beberapa saat lagi.';
      }
      setError(msg);
      setLoading(false);
      throw new Error(msg);
    } finally {
      setLoading(false);
    }
  }

  async function logout() {
    sessionStorage.removeItem('first_officer_session');
    if (auth) {
      try {
        await signOut(auth);
      } catch (e) {}
    }
    setUser(null);
    setProfile(null);
  }

  // Exact 4 Official Role Flags
  const role = profile?.role || null;
  const isSuperAdmin = role === 'super_admin';
  const isPolice = role === 'police';
  const isHospital = role === 'hospital';
  const isFireDept = role === 'fire_department';

  // Categories authorized for this officer
  const myCategories = role ? OFFICIAL_ROLES[role]?.categories || [] : [];
  const currentAgency = role ? OFFICIAL_ROLES[role]?.agency || '' : '';
  const agencyLabel = role ? OFFICIAL_ROLES[role]?.agencyLabel || profile?.agencyLabel || 'FIRST' : '';

  return (
    <AuthContext.Provider
      value={{
        user,
        profile,
        loading,
        error,
        login,
        logout,
        // role flags and data
        role,
        currentAgency,
        agencyLabel,
        isSuperAdmin,
        isPolice,
        isHospital,
        isFireDept,
        myCategories,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
