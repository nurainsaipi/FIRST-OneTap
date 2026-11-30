import React from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useLanguage } from '../contexts/LanguageContext';
import Icon from '../components/Icon/Icon';
import logoImg from '../assets/logo.png';
import styles from './Sidebar.module.css';

export default function Sidebar() {
  const { profile, agencyLabel, role, logout } = useAuth();
  const { t, getAgencyLabel } = useLanguage();
  const location = useLocation();

  // Exactly 7 official menus with SVG outline icons matching reference
  const navItems = [
    { to: '/dashboard', label: t('nav.dashboard'), icon: 'dashboard' },
    { to: '/reports', label: t('nav.reports'), icon: 'inbox' },
    {
      to: location.pathname.startsWith('/reports/') ? location.pathname : '/reports/REP-89240',
      label: t('nav.reportDetail'),
      icon: 'report',
      activeMatch: '/reports/',
    },
    { to: '/map', label: t('nav.map'), icon: 'map' },
    { to: '/history', label: t('nav.history'), icon: 'history' },
    { to: '/accounts', label: t('nav.accounts'), icon: 'users' },
    { to: '/settings', label: t('nav.settings'), icon: 'settings' },
  ];

  const displayedAgency = (role && getAgencyLabel(role)) || agencyLabel;
  const displayedName = profile?.displayName || 'FIRST Administrator';
  const userAgency = role === 'super_admin' ? 'Komando Terpadu FIRST' : (displayedAgency || 'Komando Terpadu FIRST');
  const userInitial = displayedName.charAt(0).toUpperCase();

  return (
    <aside className={styles.sidebar}>
      {/* Brand Header */}
      <div className={styles.brand}>
        <div className={styles.logoRow}>
          <img src={logoImg} alt="FIRST Logo" style={{ width: 36, height: 36, objectFit: 'contain' }} />
          <div>
            <h1 className={styles.title}>FIRST</h1>
            <span className={styles.subTitle}>COMMAND CENTER</span>
          </div>
        </div>
      </div>

      {/* Exactly 7 Navigation Items */}
      <nav className={styles.nav}>
        {navItems.map((item) => {
          const isActive = item.activeMatch
            ? location.pathname.startsWith(item.activeMatch)
            : location.pathname === item.to;

          return (
            <NavLink
              key={item.to}
              to={item.to}
              className={`${styles.navItem} ${isActive ? styles.navItemActive : ''}`}
            >
              <span className={styles.icon} aria-hidden="true">
                <Icon name={item.icon} size={20} strokeWidth={isActive ? 2.2 : 1.8} />
              </span>
              <span className={styles.label}>{item.label}</span>
            </NavLink>
          );
        })}
      </nav>

      {/* Footer: User Profile & Logout (Pojok Kiri Bawah) */}
      <div className={styles.footer}>
        <div className={styles.userSection}>
          <div className={styles.avatar}>
            {userInitial}
          </div>
          <div className={styles.profileText}>
            <span className={styles.userName}>{displayedName}</span>
            <span className={styles.userAgency}>{userAgency}</span>
          </div>
          <button
            type="button"
            className={styles.logoutBtn}
            onClick={logout}
            title={t('header.logoutTitle')}
            aria-label={t('header.logout')}
          >
            <Icon name="logout" size={18} />
          </button>
        </div>
      </div>
    </aside>
  );
}
