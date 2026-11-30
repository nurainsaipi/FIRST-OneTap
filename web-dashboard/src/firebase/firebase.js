import { initializeApp, getApps, getApp } from "firebase/app";
import { getAuth } from "firebase/auth";
import { getFirestore } from "firebase/firestore";

const firebaseConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY || "AIzaSyCxL-iLy1giOcPcE9Jn3kteB4CSf1NuN1w",
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || "first-emergency-response.firebaseapp.com",
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID || "first-emergency-response",
  storageBucket: import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || "first-emergency-response.firebasestorage.app",
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || "425641152215",
  appId: import.meta.env.VITE_FIREBASE_APP_ID || "1:425641152215:web:9375adcfcf5a086534aa92",
  measurementId: import.meta.env.VITE_FIREBASE_MEASUREMENT_ID || "G-33V5RMNRYY",
};

let app;
let auth;
let db;

try {
  app = getApps().length === 0 ? initializeApp(firebaseConfig) : getApp();
  auth = getAuth(app);
  db = getFirestore(app);
} catch (error) {
  console.error("Firebase initialization failed:", error);
}

export { auth, db };
export default app;
