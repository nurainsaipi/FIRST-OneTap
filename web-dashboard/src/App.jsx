import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import { LanguageProvider } from './contexts/LanguageContext';
import DashboardLayout from './layouts/DashboardLayout';

import Login from './pages/Login/Login';
import Dashboard from './pages/Dashboard/Dashboard';
import ReportsList from './pages/Reports/ReportsList';
import ReportDetail from './pages/Reports/ReportDetail';
import MapMonitoring from './pages/MapMonitoring/MapMonitoring';
import History from './pages/History/History';
import Accounts from './pages/Accounts/Accounts';
import Settings from './pages/Settings/Settings';

import './styles/globals.css';

export default function App() {
  return (
    <LanguageProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public login */}
            <Route path="/login" element={<Login />} />

            {/* Protected 7 Main Routes */}
            <Route path="/" element={<DashboardLayout />}>
              <Route index element={<Navigate to="/dashboard" replace />} />
              {/* 1. Dasbor */}
              <Route path="dashboard" element={<Dashboard />} />
              {/* 2. Laporan Masuk */}
              <Route path="reports" element={<ReportsList />} />
              {/* 3. Detail Laporan */}
              <Route path="reports/:reportId" element={<ReportDetail />} />
              {/* 4. Peta */}
              <Route path="map" element={<MapMonitoring />} />
              {/* 5. Riwayat */}
              <Route path="history" element={<History />} />
              {/* 6. Akun dan Unit */}
              <Route path="accounts" element={<Accounts />} />
              {/* 7. Pengaturan */}
              <Route path="settings" element={<Settings />} />
            </Route>

            {/* Fallback */}
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </LanguageProvider>
  );
}
