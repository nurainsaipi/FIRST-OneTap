import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import {
  listenReports,
  CATEGORY_ICONS,
} from '../../services/firestoreService';
import {
  AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer
} from 'recharts';
import styles from './Dashboard.module.css';

function renderCategoryIcon(cat) {
  switch (cat) {
    case 'fire': return <Icon name="fire" size={14} />;
    case 'crime': return <Icon name="shield" size={14} />;
    case 'traffic': return <Icon name="traffic" size={14} />;
    case 'medical': return <Icon name="medical" size={14} />;
    case 'disaster': return <Icon name="disaster" size={14} />;
    default: return <Icon name="alert" size={14} />;
  }
}

export default function Dashboard() {
  const { agencyLabel, role } = useAuth();
  const { t, getCategoryLabel, getAgencyLabel, getStatusLabel, formatTimeAgo, language } = useLanguage();
  const navigate = useNavigate();
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const unsub = listenReports(
      role,
      (data) => {
        setReports(data);
        setLoading(false);
      },
      (err) => {
        console.error('Error listening to reports:', err);
        setLoading(false);
      }
    );
    return unsub;
  }, [role]);

  // Derived statistics
  const total = reports.length;
  const active = reports.filter(r => (r.status === 'in_progress' || r.status === 'claimed' || r.status === 'submitted') && r.status !== 'completed' && r.status !== 'resolved' && r.assignmentStatus !== 'completed').length;
  const completed = reports.filter(r => r.status === 'completed' || r.status === 'resolved' || r.assignmentStatus === 'completed').length;
  const sosCount = reports.filter(r => r.source === 'sos' || r.priority === 1).length;

  const displayedAgency = role === 'super_admin' ? 'Komando Terpadu FIRST' : ((role && getAgencyLabel(role)) || agencyLabel || 'Komando Terpadu FIRST');

  // Chart data (24h trend)
  const chartData = [
    { time: '08:00', masuk: 2, selesai: 1 },
    { time: '10:00', masuk: 5, selesai: 3 },
    { time: '12:00', masuk: 8, selesai: 6 },
    { time: '14:00', masuk: 6, selesai: 4 },
    { time: '16:00', masuk: 7, selesai: 5 },
    { time: language === 'en' ? 'Now' : 'Sekarang', masuk: active > 0 ? active : 2, selesai: completed > 0 ? completed : 6 },
  ];

  const renderCustomDot = (color) => (props) => {
    const { cx, cy, index } = props;
    if (index === chartData.length - 1) {
      return (
        <circle key={`dot-${index}-${color}`} cx={cx} cy={cy} r={4.5} fill={color} stroke="#090f1d" strokeWidth={2} />
      );
    }
    return null;
  };

  return (
    <div className={styles.page}>
      {/* Top Banner */}
      <div className={styles.header}>
        <div>
          <h2 className={styles.title}>{t('dashboard.title')}</h2>
          <p className={styles.subTitle}>
            {t('dashboard.subTitle')}
          </p>
        </div>
        <div className={styles.agencyBadge}>
          <span>{t('dashboard.authority')} <strong>{displayedAgency}</strong></span>
        </div>
      </div>

      {/* 4 Core Summary Cards */}
      <div className={styles.statsGrid}>
        <div className={styles.statCard}>
          <div className={styles.statTop}>
            <span className={styles.statLabel}>{t('dashboard.statTotal')}</span>
            <div className={`${styles.iconTile} ${styles.blue}`}>
              <Icon name="layers" size={18} />
            </div>
          </div>
          <div className={styles.statBottom}>
            <span className={styles.statNum}>{total}</span>
            <span className={styles.statSub}>{t('dashboard.statTotalSub')}</span>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={styles.statTop}>
            <span className={styles.statLabel}>{t('dashboard.statActive')}</span>
            <div className={`${styles.iconTile} ${styles.amber}`}>
              <Icon name="alert" size={18} />
            </div>
          </div>
          <div className={styles.statBottom}>
            <span className={styles.statNum} style={{ color: '#fbbf24' }}>{active}</span>
            <span className={styles.statSub}>{t('dashboard.statActiveSub')}</span>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={styles.statTop}>
            <span className={styles.statLabel}>{t('dashboard.statCompleted')}</span>
            <div className={`${styles.iconTile} ${styles.green}`}>
              <Icon name="check" size={18} />
            </div>
          </div>
          <div className={styles.statBottom}>
            <span className={styles.statNum} style={{ color: '#34d399' }}>{completed}</span>
            <span className={styles.statSub}>{t('dashboard.statCompletedSub')}</span>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={styles.statTop}>
            <span className={styles.statLabel}>{t('dashboard.statSos')}</span>
            <div className={`${styles.iconTile} ${styles.red}`}>
              <Icon name="zap" size={18} />
            </div>
          </div>
          <div className={styles.statBottom}>
            <span className={styles.statNum} style={{ color: '#f87171' }}>{sosCount}</span>
            <span className={styles.statSub}>{t('dashboard.statSosSub')}</span>
          </div>
        </div>
      </div>

      {/* Chart & Agency Distribution Summary */}
      <div className={styles.mainGrid}>
        {/* Left: Trend Chart */}
        <div className={styles.chartCard}>
          <div className={styles.chartHeader}>
            <div>
              <h3 className={styles.chartTitle}>{t('dashboard.chartTitle')}</h3>
              <p className={styles.chartSub}>{t('dashboard.chartSub')}</p>
            </div>
            <div className={styles.realtimeBadge}>
              <span className={styles.realtimeDot} />
              <span>REAL-TIME</span>
            </div>
          </div>

          <div className={styles.chartLegend}>
            <div className={styles.legendItem}>
              <span className={styles.legendDotBlue} />
              <span>{t('dashboard.chartIncoming')}</span>
            </div>
            <div className={styles.legendItem}>
              <span className={styles.legendDotGreen} />
              <span>{t('dashboard.chartResolved')}</span>
            </div>
          </div>

          <div className={styles.chartWrapper}>
            <ResponsiveContainer width="100%" height={260}>
              <AreaChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <defs>
                  <linearGradient id="colMasuk" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3B82F6" stopOpacity={0.35}/>
                    <stop offset="95%" stopColor="#3B82F6" stopOpacity={0.0}/>
                  </linearGradient>
                  <linearGradient id="colSelesai" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#10B981" stopOpacity={0.35}/>
                    <stop offset="95%" stopColor="#10B981" stopOpacity={0.0}/>
                  </linearGradient>
                </defs>
                <XAxis dataKey="time" stroke="#475569" fontSize={11} tickLine={false} axisLine={false} />
                <YAxis stroke="#475569" fontSize={11} tickLine={false} axisLine={false} domain={[0, 8]} ticks={[0, 2, 4, 6, 8]} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#1e293b', borderRadius: 8, color: '#fff', fontSize: 12 }}
                />
                <Area
                  type="monotone"
                  dataKey="masuk"
                  name={t('dashboard.chartIncoming')}
                  stroke="#3B82F6"
                  strokeWidth={2.5}
                  fill="url(#colMasuk)"
                  dot={renderCustomDot('#3B82F6')}
                  activeDot={{ r: 5, fill: '#3B82F6', stroke: '#0f172a', strokeWidth: 2 }}
                />
                <Area
                  type="monotone"
                  dataKey="selesai"
                  name={t('dashboard.chartResolved')}
                  stroke="#10B981"
                  strokeWidth={2.5}
                  fill="url(#colSelesai)"
                  dot={renderCustomDot('#10B981')}
                  activeDot={{ r: 5, fill: '#10B981', stroke: '#0f172a', strokeWidth: 2 }}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Right: Agency Assignment Overview */}
        <div className={styles.agencyCard}>
          <div className={styles.agencyHeader}>
            <h3 className={styles.agencyHeaderTitle}>{t('dashboard.agencyStatusTitle')}</h3>
            <p className={styles.agencyHeaderSub}>{t('dashboard.agencyStatusSub')}</p>
            <span className={styles.agencyCountBadge}>{t('dashboard.agencyCount')}</span>
          </div>

          <div className={styles.agencyList}>
            {/* Kepolisian */}
            <div className={styles.agencyBox}>
              <div className={styles.agencyBoxTop}>
                <div className={styles.agencyBoxLeft}>
                  <div className={`${styles.iconTile} ${styles.blue}`}>
                    <Icon name="shield" size={17} />
                  </div>
                  <span className={styles.agencyName}>{getAgencyLabel('police')}</span>
                </div>
                <div className={styles.statusActive}>
                  <span className={styles.statusDot} />
                  <span>{t('dashboard.activeStatus')}</span>
                </div>
              </div>
              <div className={styles.scopeTags}>
                <span className={styles.scopeTag}>{language === 'en' ? 'Crime' : 'Kejahatan'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Traffic Accident' : 'Laka Lantas'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Natural Disaster' : 'Bencana Alam'}</span>
              </div>
            </div>

            {/* Rumah Sakit / Medis */}
            <div className={styles.agencyBox}>
              <div className={styles.agencyBoxTop}>
                <div className={styles.agencyBoxLeft}>
                  <div className={`${styles.iconTile} ${styles.green}`}>
                    <Icon name="medical" size={17} />
                  </div>
                  <span className={styles.agencyName}>{language === 'en' ? 'Hospital / Medical' : 'Rumah Sakit / Medis'}</span>
                </div>
                <div className={styles.statusActive}>
                  <span className={styles.statusDot} />
                  <span>{t('dashboard.activeStatus')}</span>
                </div>
              </div>
              <div className={styles.scopeTags}>
                <span className={styles.scopeTag}>{language === 'en' ? 'Medical' : 'Medis'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Traffic Accident' : 'Laka Lantas'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Natural Disaster' : 'Bencana Alam'}</span>
              </div>
            </div>

            {/* Pemadam Kebakaran */}
            <div className={styles.agencyBox}>
              <div className={styles.agencyBoxTop}>
                <div className={styles.agencyBoxLeft}>
                  <div className={`${styles.iconTile} ${styles.orange}`}>
                    <Icon name="fire" size={17} />
                  </div>
                  <span className={styles.agencyName}>{getAgencyLabel('fire_department')}</span>
                </div>
                <div className={styles.statusActive}>
                  <span className={styles.statusDot} />
                  <span>{t('dashboard.activeStatus')}</span>
                </div>
              </div>
              <div className={styles.scopeTags}>
                <span className={styles.scopeTag}>{language === 'en' ? 'Fire' : 'Kebakaran'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Traffic Accident' : 'Laka Lantas'}</span>
                <span className={styles.scopeTag}>{language === 'en' ? 'Natural Disaster' : 'Bencana Alam'}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Recent Reports Table */}
      <div className={`card ${styles.tableCard}`}>
        <div className={styles.cardHeader}>
          <div>
            <h3>{t('dashboard.recentTitle')}</h3>
            <p className={styles.cardSub}>{language === 'en' ? 'Latest emergency reports requiring monitoring and response' : 'Laporan darurat terkini yang memerlukan pemantauan dan respon'}</p>
          </div>
          <button
            type="button"
            className="btn btn-primary btn-sm"
            onClick={() => navigate('/reports')}
          >
            {t('dashboard.viewAll')} →
          </button>
        </div>

        {loading ? (
          <div className={styles.emptyState}>
            <span className="spinner" />
            <p>{language === 'en' ? 'Loading reports...' : 'Memuat data laporan...'}</p>
          </div>
        ) : reports.length === 0 ? (
          <div className={styles.emptyState}>
            <p>{t('dashboard.noReports')}</p>
          </div>
        ) : (
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>{t('dashboard.tableId')}</th>
                  <th>{t('dashboard.tableCategory')}</th>
                  <th>{t('dashboard.tableLocation')}</th>
                  <th>{t('dashboard.tableTime')}</th>
                  <th>{t('dashboard.tableStatus')}</th>
                  <th>{t('dashboard.tableAction')}</th>
                </tr>
              </thead>
              <tbody>
                {reports.slice(0, 5).map((r) => (
                  <tr key={r.id}>
                    <td className={styles.codeCell}>
                      {r.source === 'sos' ? (
                        <span className="badge badge-red font-xs" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                          <Icon name="alert" size={12} /> SOS
                        </span>
                      ) : (
                        `#${r.id}`
                      )}
                    </td>
                    <td>
                      <span className="badge badge-blue" style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                        {renderCategoryIcon(r.category)}
                        <span>{getCategoryLabel(r.category)}</span>
                      </span>
                    </td>
                    <td className={styles.locCell}>
                      <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                        <Icon name="pin" size={13} color="var(--accent-teal)" />
                        {r.locationAddress || r.locationText || (language === 'en' ? 'Field Coordinates' : 'Koordinat Lapangan')}
                      </span>
                    </td>
                    <td className={styles.timeCell}>{formatTimeAgo(r.createdAt)}</td>
                    <td>
                      <span className={`badge ${
                        r.status === 'completed' || r.status === 'resolved' ? 'badge-green' :
                        r.status === 'in_progress' ? 'badge-teal' :
                        r.status === 'claimed' ? 'badge-blue' : 'badge-yellow'
                      }`}>
                        {getStatusLabel(r.status)}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => navigate(`/reports/${r.id}`)}
                      >
                        {t('dashboard.actionDetail')}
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
