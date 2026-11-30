import React, { useState, useEffect } from 'react';
import { useLanguage } from '../contexts/LanguageContext';
import Icon from '../components/Icon/Icon';
import styles from './Header.module.css';

export default function Header() {
  const { t, isEn } = useLanguage();
  const [timeStr, setTimeStr] = useState('');
  const [showNotifPanel, setShowNotifPanel] = useState(false);

  useEffect(() => {
    function updateClock() {
      const now = new Date();
      const h = String(now.getHours()).padStart(2, '0');
      const m = String(now.getMinutes()).padStart(2, '0');
      const s = String(now.getSeconds()).padStart(2, '0');
      setTimeStr(`${h}:${m}:${s} WIB`);
    }
    updateClock();
    const interval = setInterval(updateClock, 1000);

    return () => {
      clearInterval(interval);
    };
  }, []);

  const sampleNotifications = isEn
    ? [
        { id: 1, title: 'New Incoming Report', desc: 'Traffic Accident on Jl. Jend. Sudirman Km. 4', time: '4m ago', urgent: true },
        { id: 2, title: 'Report Claimed', desc: 'Senen Fire Dept claimed report #REP-89244', time: '10m ago', urgent: false },
        { id: 3, title: 'Response Completed', desc: 'Fallen tree incident in Kuningan resolved', time: '25m ago', urgent: false },
      ]
    : [
        { id: 1, title: 'Laporan Baru Masuk', desc: 'Kecelakaan Lalu Lintas di Jl. Jend. Sudirman Km. 4', time: '4m lalu', urgent: true },
        { id: 2, title: 'Laporan Diklaim', desc: 'Damkar Sektor Senen mengklaim laporan #REP-89244', time: '10m lalu', urgent: false },
        { id: 3, title: 'Penanganan Selesai', desc: 'Insiden pohon tumbang di Kuningan selesai ditangani', time: '25m lalu', urgent: false },
      ];

  return (
    <header className={styles.header}>
      {/* Left: Clock */}
      <div className={styles.left}>
        <div className={styles.clock}>
          <span className={styles.clockIcon} aria-hidden="true">
            <Icon name="clock" size={15} />
          </span>
          <span>{timeStr}</span>
        </div>
      </div>

      {/* Right: Notifications */}
      <div className={styles.right}>
        {/* Notification Bell Button */}
        <div className={styles.notifWrapper}>
          <button
            type="button"
            className={styles.iconBtn}
            onClick={() => setShowNotifPanel(!showNotifPanel)}
            title={t('header.notifTitle')}
            aria-label={t('header.notifTitle')}
          >
            <Icon name="bell" size={17} />
            <span className={styles.badgeCount}>3</span>
          </button>

          {/* Notification Dropdown Drawer */}
          {showNotifPanel && (
            <div className={styles.notifDropdown}>
              <div className={styles.notifHeader}>
                <h4>{t('header.notifTitle')}</h4>
                <button
                  type="button"
                  className={styles.closeBtn}
                  onClick={() => setShowNotifPanel(false)}
                >
                  ✕
                </button>
              </div>
              <div className={styles.notifList}>
                {sampleNotifications.map((n) => (
                  <div key={n.id} className={`${styles.notifItem} ${n.urgent ? styles.urgentNotif : ''}`}>
                    <span className={styles.notifTitle}>{n.title}</span>
                    <p className={styles.notifDesc}>{n.desc}</p>
                    <span className={styles.notifTime}>{n.time}</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
