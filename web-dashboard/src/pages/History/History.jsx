import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth, OFFICIAL_ROLES } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import {
  listenReports,
  CATEGORY_ICONS,
} from '../../services/firestoreService';
import styles from './History.module.css';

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

function getCategoryBadgeClass(cat, styles) {
  switch (cat) {
    case 'traffic': return styles.catTraffic;
    case 'fire': return styles.catFire;
    case 'crime': return styles.catCrime;
    case 'medical': return styles.catMedical;
    case 'disaster': return styles.catDisaster;
    default: return styles.catDefault;
  }
}

function getStatusBadgeClass(status, styles) {
  switch (status) {
    case 'completed':
    case 'resolved':
      return styles.statusCompleted;
    case 'rejected':
      return styles.statusRejected;
    case 'in_progress':
      return styles.statusInProgress;
    default:
      return styles.statusWaiting;
  }
}

function renderStatusIcon(status) {
  switch (status) {
    case 'completed':
    case 'resolved':
      return <Icon name="check" size={12} />;
    case 'rejected':
      return <Icon name="alert" size={12} />;
    default:
      return <Icon name="clock" size={12} />;
  }
}

export default function History() {
  const { role } = useAuth();
  const { t, getCategoryLabel, getAgencyLabel, getStatusLabel, formatTimestamp, language } = useLanguage();
  const navigate = useNavigate();
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [categoryFilter, setCategoryFilter] = useState('all');
  const [search, setSearch] = useState('');

  useEffect(() => {
    const unsub = listenReports(
      role,
      (data) => {
        setReports(data);
        setLoading(false);
      },
      (err) => {
        console.error('Error listening to reports in History:', err);
        setLoading(false);
      }
    );
    return unsub;
  }, [role]);

  // History includes completed, resolved, and rejected reports
  const historyList = reports.filter((r) => {
    const isHistory =
      r.status === 'completed' ||
      r.status === 'resolved' ||
      r.status === 'rejected' ||
      r.assignmentStatus === 'completed' ||
      r.assignmentStatus === 'resolved' ||
      r.assignmentStatus === 'rejected';
    const matchCat = categoryFilter === 'all' || r.category === categoryFilter;
    const matchSearch =
      !search ||
      r.id.toLowerCase().includes(search.toLowerCase()) ||
      (r.locationAddress || '').toLowerCase().includes(search.toLowerCase()) ||
      (r.description || '').toLowerCase().includes(search.toLowerCase());
    return isHistory && matchCat && matchSearch;
  });

  return (
    <div className={styles.page}>
      {/* Header */}
      <div className={styles.header}>
        <div className={styles.headerTitleWrap}>
          <div className={styles.titleRow}>
            <div className={styles.titleIconTile}>
              <Icon name="history" size={20} />
            </div>
            <h2 className={styles.title}>{t('history.title')}</h2>
          </div>
          <p className={styles.subTitle}>
            {t('history.subTitle')}
          </p>
        </div>
        <div className={styles.countBadge}>
          <span className={styles.countDot} />
          <span>{historyList.length} {language === 'en' ? 'Archived Records' : 'Arsip Riwayat'}</span>
        </div>
      </div>

      {/* Filter & Search Bar */}
      <div className={styles.filterBar}>
        <div className={styles.categoryChips}>
          {[
            { id: 'all', label: t('categories.all'), icon: null },
            { id: 'fire', label: getCategoryLabel('fire'), icon: 'fire' },
            { id: 'crime', label: getCategoryLabel('crime'), icon: 'shield' },
            { id: 'traffic', label: getCategoryLabel('traffic'), icon: 'traffic' },
            { id: 'medical', label: getCategoryLabel('medical'), icon: 'medical' },
            { id: 'disaster', label: getCategoryLabel('disaster'), icon: 'disaster' },
          ]
            .filter((c) => {
              if (c.id === 'all') return true;
              if (role && role !== 'super_admin') {
                return (OFFICIAL_ROLES[role]?.categories || []).includes(c.id);
              }
              return true;
            })
            .map((c) => (
            <button
              key={c.id}
              type="button"
              className={`${styles.chip} ${categoryFilter === c.id ? styles.chipActive : ''}`}
              onClick={() => setCategoryFilter(c.id)}
            >
              {c.icon && <Icon name={c.icon} size={14} />}
              <span>{c.label}</span>
            </button>
          ))}
        </div>

        <div className={styles.searchWrap}>
          <span className={styles.searchIcon} aria-hidden="true">
            <Icon name="search" size={16} />
          </span>
          <input
            type="text"
            className={styles.searchInput}
            placeholder={t('history.searchPlaceholder')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          {search && (
            <button
              type="button"
              className={styles.searchClearBtn}
              onClick={() => setSearch('')}
              title="Clear search"
            >
              ✕
            </button>
          )}
        </div>
      </div>

      {/* History Table Card */}
      <div className={`card ${styles.tableCard}`}>
        {loading ? (
          <div className={styles.centerBox}>
            <span className="spinner" />
            <p>{language === 'en' ? 'Loading history archive...' : 'Memuat arsip riwayat...'}</p>
          </div>
        ) : historyList.length === 0 ? (
          <div className={styles.centerBox}>
            <div className={styles.emptyIconWrap}>
              <Icon name="history" size={32} />
            </div>
            <h4 className={styles.emptyTitle}>{language === 'en' ? 'No Report History Found' : 'Belum Ada Riwayat Laporan'}</h4>
            <p className={styles.emptyDesc}>{t('history.noHistory')}</p>
          </div>
        ) : (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>{t('history.tableId')}</th>
                  <th>{t('history.tableCategory')}</th>
                  <th>{language === 'en' ? 'INCIDENT LOCATION' : 'LOKASI KEJADIAN'}</th>
                  <th>{t('history.tableFinalStatus')}</th>
                  <th>{language === 'en' ? 'REPORTED TIME' : 'WAKTU LAPOR'}</th>
                  <th>{language === 'en' ? 'AGENCY ASSIGNMENTS' : 'PENUGASAN INSTANSI'}</th>
                  <th>{language === 'en' ? 'ACTIONS' : 'DETAIL ARSIP'}</th>
                </tr>
              </thead>
              <tbody>
                {historyList.map((item) => (
                  <tr key={item.id}>
                    {/* ID Laporan */}
                    <td>
                      <div className={styles.idWrap}>
                        {item.source === 'sos' && (
                          <span className={styles.sosTag}>
                            <Icon name="alert" size={10} /> SOS
                          </span>
                        )}
                        <span className={styles.idText}>#{item.id}</span>
                      </div>
                    </td>

                    {/* Kategori */}
                    <td>
                      <span className={`${styles.catBadge} ${getCategoryBadgeClass(item.category, styles)}`}>
                        {renderCategoryIcon(item.category)}
                        <span>{getCategoryLabel(item.category)}</span>
                      </span>
                    </td>

                    {/* Lokasi Kejadian */}
                    <td className={styles.locCell}>
                      <div className={styles.locWrap} title={item.locationAddress || item.locationText || (language === 'en' ? 'Field Coordinates' : 'Koordinat Lapangan')}>
                        <Icon name="pin" size={14} color="var(--accent-teal)" />
                        <span className={styles.locText}>
                          {item.locationAddress || item.locationText || (language === 'en' ? 'Field Coordinates' : 'Koordinat Lapangan')}
                        </span>
                      </div>
                    </td>

                    {/* Status Akhir */}
                    <td>
                      <span className={`${styles.statusBadge} ${getStatusBadgeClass(item.status, styles)}`}>
                        {renderStatusIcon(item.status)}
                        <span>{getStatusLabel(item.status)}</span>
                      </span>
                    </td>

                    {/* Waktu Lapor */}
                    <td className={styles.timeCell}>
                      {formatTimestamp(item.createdAt)}
                    </td>

                    {/* Penugasan Instansi */}
                    <td>
                      <div className={styles.assignSummary}>
                        {item.assignments && item.assignments.length > 0 ? (
                          item.assignments.map((a) => (
                            <div key={a.id} className={styles.assignRow}>
                              <span className={styles.assignAgencyBadge}>
                                {a.agency === 'police' && <Icon name="shield" size={13} color="#5b8cff" />}
                                {a.agency === 'hospital' && <Icon name="medical" size={13} color="#34d399" />}
                                {a.agency === 'fire_department' && <Icon name="fire" size={13} color="#fb923c" />}
                                <span>{getAgencyLabel(a.agency)}:</span>
                              </span>
                              <span className={styles.assignStatusText}>{getStatusLabel(a.status)}</span>
                            </div>
                          ))
                        ) : item.assignmentStatus ? (
                          <div className={styles.assignRow}>
                            <span className={styles.assignAgencyBadge}>
                              {role === 'police' && <Icon name="shield" size={13} color="#5b8cff" />}
                              {role === 'hospital' && <Icon name="medical" size={13} color="#34d399" />}
                              {role === 'fire_department' && <Icon name="fire" size={13} color="#fb923c" />}
                              <span>{getAgencyLabel(role || 'fire_department')}:</span>
                            </span>
                            <span className={styles.assignStatusText}>{getStatusLabel(item.assignmentStatus)}</span>
                          </div>
                        ) : (
                          <span className={styles.closedTag}>
                            <span className={styles.closedDot} />
                            <span>{language === 'en' ? 'Archived & Closed' : 'Arsip Ditutup'}</span>
                          </span>
                        )}
                      </div>
                    </td>

                    {/* Aksi Detail */}
                    <td>
                      <button
                        type="button"
                        className={styles.viewBtn}
                        onClick={() => navigate(`/reports/${item.id}`)}
                      >
                        <span>{t('history.actionView')}</span>
                        <Icon name="report" size={13} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
