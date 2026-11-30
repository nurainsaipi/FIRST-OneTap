import React, { useState } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import styles from './Settings.module.css';

export default function Settings() {
  const { isSuperAdmin } = useAuth();
  const { language, setLanguage, t } = useLanguage();

  // Settings states
  const [distributionRadius, setDistributionRadius] = useState(10); // 10 km
  const [escalationTime, setEscalationTime] = useState(60); // 60 detik
  const [soundEnabled, setSoundEnabled] = useState(true);
  const [browserNotifications, setBrowserNotifications] = useState(true);

  return (
    <div className={styles.page}>
      {/* Header */}
      <div className={styles.header}>
        <div>
          <h2 className={styles.title}>{t('settings.title')}</h2>
          <p className={styles.subTitle}>
            {t('settings.subTitle')}
          </p>
        </div>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => alert(t('settings.saveSuccess'))}
          style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}
        >
          <Icon name="save" size={15} />
          <span>{t('settings.saveBtn')}</span>
        </button>
      </div>

      <div className={styles.grid}>
        {/* Left Column: Operational Distribution & Escalation Rules */}
        <div className={styles.col}>
          {/* Card: Distribution & Escalation */}
          <div className={`card ${styles.cardBox}`}>
            <div className={styles.boxHeader}>
              <div>
                <h4>{t('settings.distRadiusTitle')}</h4>
                <p className="font-xs text-muted">{t('settings.distRadiusSub')}</p>
              </div>
              <span className="badge badge-gray font-xs">{t('settings.simulationBadge')}</span>
            </div>

            <div className={styles.settingItem}>
              <div className={styles.settingText}>
                <span className={styles.label}>{t('settings.initialRadius')}</span>
                <p className="font-xs text-muted">{t('settings.initialRadiusDesc')}</p>
              </div>
              <div className={styles.valPill}>{distributionRadius} km</div>
            </div>
            <input
              type="range"
              min="3"
              max="25"
              value={distributionRadius}
              onChange={(e) => setDistributionRadius(Number(e.target.value))}
              className={styles.slider}
              disabled={!isSuperAdmin}
            />
            <div className={styles.sliderTicks}>
              <span>3 km</span>
              <span>{t('settings.standardKm')}</span>
              <span>25 km</span>
            </div>

            <div className={styles.divider} />

            <div className={styles.settingItem}>
              <div className={styles.settingText}>
                <span className={styles.label}>{t('settings.escalationTime')}</span>
                <p className="font-xs text-muted">
                  {t('settings.escalationTimeDesc')}
                </p>
              </div>
              <div className={styles.valPill}>{escalationTime} {language === 'en' ? 'seconds' : 'detik'}</div>
            </div>
            <input
              type="range"
              min="30"
              max="180"
              step="10"
              value={escalationTime}
              onChange={(e) => setEscalationTime(Number(e.target.value))}
              className={styles.slider}
              disabled={!isSuperAdmin}
            />
            <div className={styles.sliderTicks}>
              <span>30 {language === 'en' ? 'sec' : 'detik'}</span>
              <span>{t('settings.standardSec')}</span>
              <span>180 {language === 'en' ? 'sec' : 'detik'}</span>
            </div>

            <div className={styles.simulationNote}>
              <span></span> <strong>{language === 'en' ? 'Technical Note:' : 'Catatan Teknis:'}</strong> {t('settings.simulationNote')}
            </div>
          </div>

          {/* Card: Notifications & Audio */}
          <div className={`card ${styles.cardBox}`}>
            <h4 className={styles.boxTitle}>{t('settings.notifTitle')}</h4>

            <div className={styles.toggleRow}>
              <div>
                <span className={styles.label}>{t('settings.notifSound')}</span>
                <p className="font-xs text-muted">{t('settings.notifSoundDesc')}</p>
              </div>
              <input
                type="checkbox"
                className={styles.toggle}
                checked={soundEnabled}
                onChange={(e) => setSoundEnabled(e.target.checked)}
              />
            </div>

            <div className={styles.divider} />

            <div className={styles.toggleRow}>
              <div>
                <span className={styles.label}>{t('settings.browserNotif')}</span>
                <p className="font-xs text-muted">{t('settings.browserNotifDesc')}</p>
              </div>
              <input
                type="checkbox"
                className={styles.toggle}
                checked={browserNotifications}
                onChange={(e) => {
                  setBrowserNotifications(e.target.checked);
                  if (e.target.checked && 'Notification' in window) {
                    Notification.requestPermission();
                  }
                }}
              />
            </div>
          </div>
        </div>

        {/* Right Column: Firebase Status & Display Preferences */}
        <div className={styles.col}>
          {/* Card: Firebase Status (No Secret Keys Exposed) */}
          <div className={`card ${styles.cardBox}`}>
            <div className={styles.boxHeader}>
              <div>
                <h4>{t('settings.firebaseTitle')}</h4>
                <p className="font-xs text-muted">{t('settings.firebaseSub')}</p>
              </div>
              <span className="badge badge-green font-xs">{t('settings.firebaseConnected')}</span>
            </div>

            <div className={styles.connList}>
              <div className={styles.connItem}>
                <span className="font-xs text-muted">{t('settings.projectId')}</span>
                <span className={styles.monoVal}>first-emergency-response</span>
              </div>
              <div className={styles.connItem}>
                <span className="font-xs text-muted">{t('settings.database')}</span>
                <span className="font-xs font-semibold text-primary">Cloud Firestore (Multi-Agency Sync)</span>
              </div>
              <div className={styles.connItem}>
                <span className="font-xs text-muted">{t('settings.auth')}</span>
                <span className="font-xs font-semibold text-primary">Firebase Authentication</span>
              </div>
              <div className={styles.connItem}>
                <span className="font-xs text-muted">{t('settings.mainCollections')}</span>
                <span className={styles.monoVal}>/reports, /report_assignments, /units</span>
              </div>
            </div>

            <div className={styles.securityNote} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
              <Icon name="lock" size={14} color="var(--accent-teal)" />
              <span>{t('settings.securityNote')}</span>
            </div>
          </div>

          {/* Card: Visual & Display Preferences */}
          <div className={`card ${styles.cardBox}`}>
            <h4 className={styles.boxTitle}>{t('settings.uiPrefTitle')}</h4>

            <div className={styles.prefList}>
              <div className={styles.connItem}>
                <div>
                  <span className={styles.label}>{t('settings.themeTitle')}</span>
                  <p className="font-xs text-muted">{t('settings.themeDesc')}</p>
                </div>
                <span className="badge badge-blue font-xs">{t('settings.themeActive')}</span>
              </div>

              <div className={styles.divider} />

              <div className={styles.connItem}>
                <div>
                  <span className={styles.label}>{t('settings.langTitle')}</span>
                  <p className="font-xs text-muted">{t('settings.langDesc')}</p>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  <select
                    className="input"
                    style={{
                      width: 'auto',
                      padding: '6px 12px',
                      background: 'var(--bg-input)',
                      color: '#fff',
                      borderColor: 'var(--border)',
                      fontSize: '0.8125rem',
                      fontWeight: 600,
                      cursor: 'pointer',
                    }}
                    value={language}
                    onChange={(e) => setLanguage(e.target.value)}
                    aria-label={t('settings.langTitle')}
                  >
                    <option value="id">{t('settings.langId')}</option>
                    <option value="en">{t('settings.langEn')}</option>
                  </select>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
