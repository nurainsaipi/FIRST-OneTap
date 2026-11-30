// React component for displaying report list with real Firestore data
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth, OFFICIAL_ROLES } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import {
  listenReports,
  CATEGORY_ICONS,
} from '../../services/firestoreService';
import styles from './ReportsList.module.css';

function renderCategoryIcon(cat) {
  switch (cat) {
    case 'fire': return <Icon name="fire" size={13} />;
    case 'crime': return <Icon name="shield" size={13} />;
    case 'traffic': return <Icon name="traffic" size={13} />;
    case 'medical': return <Icon name="medical" size={13} />;
    case 'disaster': return <Icon name="disaster" size={13} />;
    default: return <Icon name="alert" size={13} />;
  }
}

export default function ReportsList() {
  const { agencyLabel, role } = useAuth();
  const { t, getCategoryLabel, getAgencyLabel, getStatusLabel, formatTimeAgo, language } = useLanguage();
  const navigate = useNavigate();
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [categoryFilter, setCategoryFilter] = useState('all');
  const [statusFilter, setStatusFilter] = useState('all');
  const [search, setSearch] = useState('');

  useEffect(() => {
    const unsub = listenReports(
      role,
      (data) => {
        setReports(data);
        setLoading(false);
        setError(null);
      },
      (err) => {
        console.error('Error listening to reports:', err);
        setError(err);
        setLoading(false);
      }
    );
    return unsub;
  }, [role]);

  const displayedAgency = (role && getAgencyLabel(role)) || agencyLabel;

  const allCategories = [
    { id: 'all', label: t('categories.all'), icon: null },
    { id: 'fire', label: getCategoryLabel('fire'), icon: 'fire' },
    { id: 'crime', label: getCategoryLabel('crime'), icon: 'shield' },
    { id: 'traffic', label: getCategoryLabel('traffic'), icon: 'traffic' },
    { id: 'medical', label: getCategoryLabel('medical'), icon: 'medical' },
    { id: 'disaster', label: getCategoryLabel('disaster'), icon: 'disaster' },
  ];

  const allowedCategories = role && role !== 'super_admin'
    ? OFFICIAL_ROLES[role]?.categories || []
    : ['fire', 'crime', 'traffic', 'medical', 'disaster'];

  const categories = allCategories.filter(
    (c) => c.id === 'all' || allowedCategories.includes(c.id)
  );

  const statuses = [
    { id: 'all', label: t('statuses.all') },
    { id: 'submitted', label: getStatusLabel('submitted') },
    { id: 'claimed', label: getStatusLabel('claimed') },
    { id: 'in_progress', label: getStatusLabel('in_progress') },
    { id: 'completed', label: getStatusLabel('completed') },
    { id: 'rejected', label: getStatusLabel('rejected') },
  ];

  const filtered = reports.filter((r) => {
    const matchCat = categoryFilter === 'all' || r.category === categoryFilter;
    const isFinished =
      r.status === 'completed' ||
      r.status === 'resolved' ||
      r.status === 'rejected' ||
      r.assignmentStatus === 'completed' ||
      r.assignmentStatus === 'resolved' ||
      r.assignmentStatus === 'rejected';
    const matchStatus = statusFilter === 'all'
      ? !isFinished
      : r.status === statusFilter || r.assignmentStatus === statusFilter;
    const matchSearch =
      !search ||
      (r.id || '').toLowerCase().includes(search.toLowerCase()) ||
      (r.locationAddress || '').toLowerCase().includes(search.toLowerCase()) ||
      (getCategoryLabel(r.category) || '').toLowerCase().includes(search.toLowerCase()) ||
      (r.description || '').toLowerCase().includes(search.toLowerCase());
    return matchCat && matchStatus && matchSearch;
  });

  return (
    <div className={styles.page}>
      {/* Header */}
      <div className={styles.header}>
        <div>
          <h2 className={styles.title}>{t('reportsList.title')}</h2>
          <p className={styles.subTitle}>
            {t('reportsList.subTitle')} <strong>{displayedAgency}</strong>.
          </p>
        </div>
        <div className={styles.counterBadge}>
          <span>{filtered.length} {t('reportsList.filterCount')}</span>
        </div>
      </div>

      {/* Filter and Search Controls */}
      <div className={styles.controlsBar}>
        {/* Category Chips */}
        <div className={styles.chipsRow}>
          {categories.map((c) => (
            <button
              key={c.id}
              type="button"
              className={`${styles.chip} ${categoryFilter === c.id ? styles.chipActive : ''}`}
              onClick={() => setCategoryFilter(c.id)}
              style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}
            >
              {c.icon && <Icon name={c.icon} size={13} />}
              <span>{c.label}</span>
            </button>
          ))}
        </div>

        {/* Search & Status Row */}
        <div className={styles.searchRow}>
          <div className={styles.searchBox}>
            <input
              type="text"
              className="input"
              placeholder={t('reportsList.searchPlaceholder')}
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <div className={styles.statusSelectWrap}>
            <select
              className="input"
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              style={{ cursor: 'pointer' }}
            >
              {statuses.map((s) => (
                <option key={s.id} value={s.id}>{s.label}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Report Cards / List */}
      <div className={`card ${styles.listCard}`}>
        {loading ? (
          <div className={styles.emptyCenter}>
            <span className="spinner" />
            <p>{language === 'en' ? 'Loading incoming reports...' : 'Memuat laporan masuk...'}</p>
          </div>
        ) : error ? (
          <div className={styles.emptyCenter}>
            <span style={{ fontSize: '2rem' }}>⚠️</span>
            <h4>{language === 'en' ? 'Failed to load reports' : 'Gagal memuat laporan'}</h4>
            <p>{error.message || (language === 'en' ? 'An error occurred while connecting to Firestore.' : 'Terjadi kesalahan saat mengakses Firestore.')}</p>
          </div>
        ) : filtered.length === 0 ? (
          <div className={styles.emptyCenter}>
            <div style={{ marginBottom: 12 }}>
              <Icon name="inbox" size={36} color="var(--text-muted)" />
            </div>
            <h4>{t('reportsList.noReportsFound')}</h4>
            <p>{t('reportsList.emptySub')}</p>
          </div>
        ) : (
          <div className={styles.reportList}>
            {filtered.map((item) => {
              const needsVerification = item.mediaCount > 0 && !item.verified;
              const isSos = item.source === 'sos' || item.priority === 1;

              return (
                <div
                  key={item.id}
                  className={`${styles.reportItem} ${isSos ? styles.urgentItem : ''}`}
                  onClick={() => navigate(`/reports/${item.id}`)}
                >
                  <div className={styles.itemHeader}>
                    <div className={styles.itemTags}>
                      <span className={styles.itemCode}>#{item.id}</span>
                      <span className="badge badge-blue" style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                        {renderCategoryIcon(item.category)}
                        <span>{getCategoryLabel(item.category)}</span>
                      </span>
                      <span className={`badge ${
                        item.status === 'completed' || item.status === 'resolved' ? 'badge-green' :
                        item.status === 'in_progress' ? 'badge-teal' :
                        item.status === 'claimed' ? 'badge-blue' :
                        item.status === 'rejected' ? 'badge-red' : 'badge-yellow'
                      }`}>
                        {getStatusLabel(item.status)}
                      </span>
                      {needsVerification && (
                        <span className="badge badge-yellow" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                          <Icon name="camera" size={12} />
                          <span>{language === 'en' ? 'Photo Verification Required' : 'Perlu Verifikasi Foto'}</span>
                        </span>
                      )}
                      {item.needsAmbulance && (
                        <span className="badge badge-red" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                          <Icon name="medical" size={12} />
                          <span>{language === 'en' ? 'Ambulance Needed' : 'Butuh Ambulans'}</span>
                        </span>
                      )}
                      {item.reminderAt && (
                        <span className="badge badge-red" style={{ display: 'inline-flex', alignItems: 'center', gap: 4, background: 'rgba(239, 68, 68, 0.2)', border: '1px solid #ef4444', color: '#ff6b6b' }}>
                          <Icon name="alert" size={12} color="#ff6b6b" />
                          <span>{language === 'en' ? 'Admin Reminder Received' : 'Pengingat dari Admin'}</span>
                        </span>
                      )}
                    </div>
                    <span className={styles.itemTime}>{formatTimeAgo(item.createdAt)}</span>
                  </div>

                  <h3 className={styles.itemLocation}>
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                      <Icon name="pin" size={14} color="var(--accent-teal)" />
                      <span>{item.locationAddress || item.locationText || (language === 'en' ? 'Field Coordinates' : 'Koordinat Lapangan')}</span>
                    </span>
                  </h3>

                  <p className={styles.itemDesc}>
                    {item.description || (language === 'en' ? 'No additional description provided.' : 'Tidak ada deskripsi tambahan.')}
                  </p>

                  <div className={styles.itemFooter}>
                    <div className={styles.metaInfo}>
                      {item.locationAccuracyMeters && (
                        <span>{language === 'en' ? 'GPS Accuracy:' : 'Akurasi GPS:'} ±{Math.round(item.locationAccuracyMeters)}m</span>
                      )}
                      {item.mediaCount > 0 && (
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                          • <Icon name="camera" size={12} /> {item.mediaCount} {language === 'en' ? 'Evidence Photos' : 'Foto Bukti'}
                        </span>
                      )}
                    </div>
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      onClick={(e) => {
                        e.stopPropagation();
                        navigate(`/reports/${item.id}`);
                      }}
                    >
                      {language === 'en' ? 'Open Details & Actions →' : 'Buka Detail & Tindakan →'}
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
