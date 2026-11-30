import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import {
  getReportById,
  listenAssignments,
  claimAssignmentTransaction,
  updateAssignmentStatusAction,
  sendAgencyReminder,
  isReportForRole,
  CATEGORY_ICONS,
  ASSIGNMENT_STATUS_BADGE,
} from '../../services/firestoreService';
import styles from './ReportDetail.module.css';

export default function ReportDetail() {
  const { reportId } = useParams();
  const navigate = useNavigate();
  const { profile, role, isSuperAdmin } = useAuth();
  const { t, getCategoryLabel, getAgencyLabel, getStatusLabel, formatTimestamp, formatTimeAgo, language } = useLanguage();

  const [report, setReport] = useState(null);
  const [assignments, setAssignments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [rejectModalOpen, setRejectModalOpen] = useState(false);
  const [targetAssignment, setTargetAssignment] = useState(null);
  const [rejectionReason, setRejectionReason] = useState('');

  useEffect(() => {
    async function load() {
      const data = await getReportById(reportId || 'REP-89240');
      setReport(data);
      setLoading(false);
    }
    load();

    const unsub = listenAssignments(reportId || 'REP-89240', role, (data) => {
      setAssignments(data);
    });
    return unsub;
  }, [reportId, role]);

  // Handle Claim
  async function handleClaim(assign) {
    if (!profile?.uid) return;
    setActionLoading(true);
    try {
      await claimAssignmentTransaction(
        assign.id,
        profile.uid,
        profile.unitName || profile.displayName || (language === 'en' ? 'Field Unit' : 'Unit Lapangan')
      );
      alert(t('reportDetail.claimSuccess'));
    } catch (err) {
      alert(err.message);
    } finally {
      setActionLoading(false);
    }
  }

  // Handle Start Work (in_progress)
  async function handleStartWork(assign) {
    setActionLoading(true);
    try {
      await updateAssignmentStatusAction(assign.id, 'in_progress');
      alert(t('reportDetail.startSuccess'));
    } catch (err) {
      alert(err.message);
    } finally {
      setActionLoading(false);
    }
  }

  // Handle Complete
  async function handleComplete(assign) {
    setActionLoading(true);
    try {
      await updateAssignmentStatusAction(assign.id, 'completed');
      alert(language === 'en'
        ? 'Response completed. Report has been moved to History.'
        : 'Penanganan berhasil diselesaikan. Laporan telah dipindahkan ke Riwayat.');
      navigate('/reports');
    } catch (err) {
      alert(err.message);
    } finally {
      setActionLoading(false);
    }
  }

  // Handle Reject
  async function handleRejectSubmit() {
    if (!targetAssignment || !rejectionReason.trim()) {
      alert(t('reportDetail.rejectReasonRequired'));
      return;
    }
    setActionLoading(true);
    try {
      await updateAssignmentStatusAction(targetAssignment.id, 'rejected', {
        rejectionReason: rejectionReason.trim(),
      });
      alert(t('reportDetail.rejectSuccess'));
      setRejectModalOpen(false);
      setRejectionReason('');
    } catch (err) {
      alert(err.message);
    } finally {
      setActionLoading(false);
    }
  }

  // Handle Admin Send Reminder to Agency (e.g. Damkar)
  async function handleSendReminder(assign) {
    if (!report?.id || !assign?.id) return;
    setActionLoading(true);
    try {
      await sendAgencyReminder(
        assign.id,
        report.id,
        `Pengingat Prioritas dari Komando Terpadu: Mohon unit ${getAgencyLabel(assign.agency)} segera menindaklanjuti laporan #${report.id}.`
      );
      alert(language === 'en'
        ? `Reminder successfully sent to ${getAgencyLabel(assign.agency)} desktop!`
        : `Pengingat berhasil dikirimkan ke Desktop ${getAgencyLabel(assign.agency)}!`);
    } catch (err) {
      alert(err.message || 'Gagal mengirimkan pengingat.');
    } finally {
      setActionLoading(false);
    }
  }

  if (loading) {
    return (
      <div className={styles.loadingPage}>
        <span className="spinner" />
        <p>{t('reportDetail.loadingText')}</p>
      </div>
    );
  }

  // Unit Access Guard: Unit officers cannot access other units' reports
  if (report && role && role !== 'super_admin' && !isReportForRole(report, role)) {
    return (
      <div className={styles.loadingPage} style={{ textAlign: 'center', padding: '40px 20px' }}>
        <Icon name="shield" size={40} />
        <h3 style={{ marginTop: 16, color: '#f87171', fontSize: '1.25rem', fontWeight: 600 }}>
          {language === 'en' ? 'Access Restricted' : 'Akses Terbatas Unit'}
        </h3>
        <p style={{ color: '#94a3b8', maxWidth: 420, margin: '8px auto 0', fontSize: '0.875rem' }}>
          {language === 'en'
            ? `This incident is not assigned to ${getAgencyLabel(role) || role}. You do not have permission to view its details.`
            : `Laporan ini tidak ditujukan ke unit ${getAgencyLabel(role) || role}. Anda tidak memiliki wewenang untuk melihat detail insiden ini.`}
        </p>
        <button
          type="button"
          className="btn btn-secondary"
          style={{ marginTop: 24, padding: '8px 20px' }}
          onClick={() => navigate('/reports')}
        >
          {language === 'en' ? 'Back to Reports' : 'Kembali ke Daftar Laporan'}
        </button>
      </div>
    );
  }

  if (!report) {
    return (
      <div className={styles.loadingPage}>
        <h3>{t('reportDetail.notFoundTitle')}</h3>
        <p>{t('reportDetail.notFoundDesc')}</p>
        <button type="button" className="btn btn-primary" onClick={() => navigate('/reports')}>
          {t('reportDetail.backBtn')}
        </button>
      </div>
    );
  }

  return (
    <div className={styles.page}>
      {/* Back and Header */}
      <div className={styles.topNav}>
        <button type="button" className="btn btn-ghost btn-sm" onClick={() => navigate('/reports')}>
          ← {t('reportDetail.backBtn')}
        </button>
        <span className="font-xs text-muted">{t('reportDetail.reportIdLabel')} <strong>#{report.id}</strong></span>
      </div>

      <div className={styles.header}>
        <div className={styles.headerLeft}>
          <div className={styles.titleRow}>
            <h2 className={styles.title}>{language === 'en' ? `Report #${report.id}` : `Laporan #${report.id}`}</h2>
          </div>
          <p className={styles.subTitle}>
            {t('reportDetail.reportedAt')} {formatTimestamp(report.createdAt)} ({formatTimeAgo(report.createdAt)}) • {language === 'en' ? 'Source:' : 'Sumber:'} {report.source === 'sos' ? t('reportDetail.sourceSos') : t('reportDetail.sourceCitizen')}
          </p>
        </div>
      </div>

      {/* Main 2-Column Grid */}
      <div className={styles.mainGrid}>
        {/* Left Column: Incident Details, Location, and Evidence */}
        <div className={styles.leftCol}>
          {/* Card: Incident Description & Location */}
          <div className={`card ${styles.cardBox}`}>
            <h4 className={styles.cardHeading}>{t('reportDetail.infoSectionTitle')}</h4>

            <div className={styles.infoGroup}>
              <label>{t('reportDetail.descLabel')}</label>
              <p className={styles.descBox}>
                {report.description || t('reportDetail.descEmpty')}
              </p>
            </div>

            <div className={styles.infoGroup}>
              <label>{t('reportDetail.locationLabel')}</label>
              <p className={styles.locText} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                <Icon name="pin" size={15} color="var(--accent-teal)" />
                <span>{report.locationAddress || report.locationText || t('reportDetail.detectedLocation')}</span>
              </p>
              {(() => {
                const rawLat = report.locationLatitude ?? report.latitude;
                const rawLng = report.locationLongitude ?? report.longitude;
                const acc = report.locationAccuracyMeters;
                if (rawLat === undefined || rawLat === null || rawLng === undefined || rawLng === null) return null;
                const numLat = Number(rawLat);
                const numLng = Number(rawLng);
                if (isNaN(numLat) || isNaN(numLng) || (numLat === 0 && numLng === 0)) return null;
                return (
                  <div className={styles.coordsRow}>
                    <span>Lat: <code>{numLat.toFixed(5)}</code></span>
                    <span>Long: <code>{numLng.toFixed(5)}</code></span>
                    {acc ? (
                      <span>{t('reportDetail.gpsAccuracy')} <strong>±{Math.round(acc)} m</strong></span>
                    ) : null}
                  </div>
                );
              })()}
            </div>

            <div className={styles.infoGroup}>
              <label>{t('reportDetail.reporterLabel')}</label>
              <div className={styles.reporterBox}>
                <span>{language === 'en' ? 'Reporter:' : 'Pelapor:'} <strong>{report.reporterName || t('reportDetail.reporterNameDefault')}</strong></span>
                {report.reporterPhone && (
                  <span>{t('reportDetail.contactLabel')} <strong>{report.reporterPhone}</strong></span>
                )}
              </div>
            </div>
          </div>

          {/* Card: Visual Evidence & AI Assistant */}
          <div className={`card ${styles.cardBox}`}>
            <h4 className={styles.cardHeading}>{t('reportDetail.evidenceTitle')}</h4>

            {report.imageUrl || report.photoUrl || report.evidencePhoto ? (
              <div className={styles.photoContainer}>
                <div className={styles.photoBox}>
                  <span className={styles.photoWatermark} style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                    <Icon name="camera" size={13} /> {t('reportDetail.watermark')}
                  </span>
                  <img
                    src={report.imageUrl || report.photoUrl || report.evidencePhoto}
                    alt="Bukti Foto Lapangan"
                    className={styles.photoImg}
                  />
                </div>

                {/* AI Vision Information (DEMO) */}
                {report.aiAnalysis && (
                  <div className={styles.aiBox}>
                    <div className={styles.aiHeader}>
                      <span className={styles.aiTitle} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                        <Icon name="robot" size={15} />
                        <span>{t('reportDetail.aiTitle')}</span>
                      </span>
                      <span className="badge badge-gray font-xs">{t('reportDetail.demoBadge')}</span>
                    </div>
                    <p className="font-xs text-secondary" style={{ marginTop: 4 }}>
                      {t('reportDetail.aiDisclaimer')}
                    </p>
                    <div className={styles.aiMetrics}>
                      <span>{t('reportDetail.visualScore')} <strong className="text-teal">{report.aiAnalysis.confidence}%</strong></span>
                      <span>{t('reportDetail.visualTag')} <strong>{report.aiAnalysis.visualTag}</strong></span>
                    </div>
                    <p className={styles.aiNotes}>"{report.aiAnalysis.notes}"</p>
                  </div>
                )}
              </div>
            ) : report.hasPhoto || report.mediaCount > 0 ? (
              <div className={styles.photoContainer}>
                <div className={styles.photoBox}>
                  <span className={styles.photoWatermark} style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                    <Icon name="camera" size={13} /> {t('reportDetail.watermark')}
                  </span>
                  <div className={styles.photoMockContent}>
                    {t('reportDetail.photoPlaceholder')}
                  </div>
                </div>

                {/* AI Vision Information (DEMO) */}
                {report.aiAnalysis && (
                  <div className={styles.aiBox}>
                    <div className={styles.aiHeader}>
                      <span className={styles.aiTitle} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                        <Icon name="robot" size={15} />
                        <span>{t('reportDetail.aiTitle')}</span>
                      </span>
                      <span className="badge badge-gray font-xs">{t('reportDetail.demoBadge')}</span>
                    </div>
                    <p className="font-xs text-secondary" style={{ marginTop: 4 }}>
                      {t('reportDetail.aiDisclaimer')}
                    </p>
                    <div className={styles.aiMetrics}>
                      <span>{t('reportDetail.visualScore')} <strong className="text-teal">{report.aiAnalysis.confidence}%</strong></span>
                      <span>{t('reportDetail.visualTag')} <strong>{report.aiAnalysis.visualTag}</strong></span>
                    </div>
                    <p className={styles.aiNotes}>"{report.aiAnalysis.notes}"</p>
                  </div>
                )}
              </div>
            ) : (
              <div className={styles.noPhotoBox}>
                <p style={{ display: 'inline-flex', alignItems: 'center', gap: 6, justifyContent: 'center' }}>
                  <Icon name="camera" size={16} />
                  <span>{t('reportDetail.noPhotoText')}</span>
                </p>
                <span className="font-xs text-muted">{t('reportDetail.noPhotoSub')}</span>
              </div>
            )}
          </div>
        </div>

        {/* Right Column: Multi-Agency Assignment & Actions */}
        <div className={styles.rightCol}>
          <div className={`card ${styles.cardBox}`}>
            <div className={styles.cardHeadingRow}>
              <h4 className={styles.cardHeading}>
                {isSuperAdmin
                  ? (language === 'en' ? 'Agency Monitoring & Reminders' : 'Pemantauan & Pengingat Instansi')
                  : t('reportDetail.assignmentsTitle')}
              </h4>
              <span className={`badge ${isSuperAdmin ? 'badge-blue' : 'badge-teal'} font-xs`}>
                {isSuperAdmin
                  ? (language === 'en' ? 'COMMAND MONITORING' : 'MONITORING ADMIN')
                  : t('reportDetail.independentBadge')}
              </span>
            </div>
            <p className="font-xs text-muted" style={{ marginBottom: 14 }}>
              {isSuperAdmin
                ? (language === 'en'
                    ? 'Super Admin monitors incoming and completed reports. Send direct reminders to field units to expedite response.'
                    : 'Admin bertugas memantau laporan masuk dan laporan yang sudah terlaksana. Gunakan fitur reminder untuk mengingatkan pihak Damkar/instansi terkait.')
                : t('reportDetail.assignmentsDesc')}
            </p>

            <div className={styles.assignList}>
              {assignments.length === 0 ? (
                <div className={styles.emptyAssign}>
                  <p>{language === 'en' ? 'Loading agency assignments...' : 'Memuat penugasan instansi...'}</p>
                </div>
              ) : (
                assignments.map((assign) => {
                  const isMyAgency = !isSuperAdmin && assign.agency === role;
                  const canClaim = isMyAgency && assign.status === 'submitted';
                  const canStart = isMyAgency && assign.status === 'claimed';
                  const canComplete = isMyAgency && (assign.status === 'in_progress' || assign.status === 'claimed');
                  const canReject = isMyAgency && (assign.status === 'submitted' || assign.status === 'claimed');

                  return (
                    <div key={assign.id} className={styles.assignCard}>
                      {/* Priority Alert from Admin for Field Unit */}
                      {!isSuperAdmin && assign.reminderAt && (
                        <div style={{
                          marginBottom: 12,
                          padding: '10px 14px',
                          background: 'rgba(239, 68, 68, 0.15)',
                          border: '1px solid #ef4444',
                          borderRadius: 8,
                          color: '#fca5a5',
                          display: 'flex',
                          alignItems: 'flex-start',
                          gap: 8,
                        }}>
                          <Icon name="alert" size={16} color="#ef4444" />
                          <div>
                            <strong style={{ color: '#ffffff', fontSize: '0.8125rem', display: 'block' }}>
                              {language === 'en' ? '⚠️ High Priority Alert from Super Admin' : '⚠️ Peringatan Prioritas dari Komando Admin'}
                            </strong>
                            <p style={{ margin: '3px 0 0', fontSize: '0.75rem', color: '#fecaca', lineHeight: 1.4 }}>
                              {assign.reminderMessage || (language === 'en' ? 'Please prioritize and follow up on this emergency incident.' : 'Mohon prioritaskan penanganan laporan ini secepatnya.')} ({formatTimeAgo(assign.reminderAt)})
                            </p>
                          </div>
                        </div>
                      )}

                      <div className={styles.assignTop}>
                        <div className={styles.agencyTitleRow}>
                          <span className={styles.assignAgency} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
                            {assign.agency === 'police' && <Icon name="shield" size={15} color="#5b8cff" />}
                            {assign.agency === 'hospital' && <Icon name="medical" size={15} color="#34d399" />}
                            {assign.agency === 'fire_department' && <Icon name="fire" size={15} color="#fb923c" />}
                            <span>{getAgencyLabel(assign.agency)}</span>
                          </span>
                        </div>
                        <span className={`badge ${ASSIGNMENT_STATUS_BADGE[assign.status] || 'badge-gray'}`}>
                          {getStatusLabel(assign.status)}
                        </span>
                      </div>

                      <div className={styles.assignUnitInfo}>
                        <span>{t('reportDetail.unitAssigned')} <strong>{assign.assignedUnitName || t('reportDetail.notClaimed')}</strong></span>
                        {assign.claimedAt && (
                          <span className="font-xs text-muted">{t('reportDetail.claimedAtLabel')} {formatTimestamp(assign.claimedAt)}</span>
                        )}
                        {assign.startedAt && (
                          <span className="font-xs text-muted">{t('reportDetail.startedAtLabel')} {formatTimestamp(assign.startedAt)}</span>
                        )}
                        {assign.completedAt && (
                          <span className="font-xs text-green">{t('reportDetail.completedAtLabel')} {formatTimestamp(assign.completedAt)}</span>
                        )}
                        {assign.rejectedAt && (
                          <span className="font-xs text-red">{t('reportDetail.rejectedAtLabel')} {assign.rejectionReason || (language === 'en' ? 'Operational reason' : 'Alasan dinas')}</span>
                        )}
                      </div>

                      {/* Reminder status note for Super Admin */}
                      {isSuperAdmin && assign.reminderAt && (
                        <div style={{
                          marginTop: 10,
                          padding: '8px 12px',
                          background: 'rgba(245, 158, 11, 0.12)',
                          border: '1px solid rgba(245, 158, 11, 0.35)',
                          borderRadius: 8,
                          display: 'flex',
                          alignItems: 'center',
                          gap: 8,
                          fontSize: '0.75rem',
                          color: '#fbbf24'
                        }}>
                          <Icon name="alert" size={13} color="#fbbf24" />
                          <span>
                            {language === 'en'
                              ? `Reminder active on ${getAgencyLabel(assign.agency)} desktop (${formatTimeAgo(assign.reminderAt)})`
                              : `Reminder aktif di desktop ${getAgencyLabel(assign.agency)} (${formatTimeAgo(assign.reminderAt)})`}
                          </span>
                        </div>
                      )}

                      {/* Admin Reminder Button to Agency (Damkar, etc.) */}
                      {isSuperAdmin && assign.status !== 'completed' && assign.status !== 'rejected' && (
                        <div className={styles.actionBtnRow} style={{ marginTop: 14 }}>
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            style={{
                              background: 'linear-gradient(135deg, #f59e0b 0%, #ea580c 100%)',
                              border: 'none',
                              color: '#ffffff',
                              fontWeight: 700,
                              display: 'inline-flex',
                              alignItems: 'center',
                              gap: 6,
                              padding: '8px 16px',
                              borderRadius: 8,
                              boxShadow: '0 2px 10px rgba(245, 158, 11, 0.35)',
                              cursor: 'pointer',
                            }}
                            disabled={actionLoading}
                            onClick={() => handleSendReminder(assign)}
                          >
                            <Icon name="alert" size={14} color="#ffffff" />
                            <span>
                              {language === 'en'
                                ? `Send Reminder to ${getAgencyLabel(assign.agency)}`
                                : `Kirim Reminder ke ${getAgencyLabel(assign.agency)}`}
                            </span>
                          </button>
                        </div>
                      )}

                      {/* Action Buttons for Authorized Agency Unit (Damkar, Police, Hospital) */}
                      {isMyAgency && (
                        <div className={styles.actionBtnRow}>
                          {canClaim && (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              disabled={actionLoading}
                              onClick={() => handleClaim(assign)}
                            >
                              {t('reportDetail.claimBtn')}
                            </button>
                          )}
                          {canStart && (
                            <button
                              type="button"
                              className="btn btn-teal btn-sm"
                              disabled={actionLoading}
                              onClick={() => handleStartWork(assign)}
                            >
                              {t('reportDetail.startBtn')}
                            </button>
                          )}
                          {canComplete && (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              style={{ background: 'var(--success-green)' }}
                              disabled={actionLoading}
                              onClick={() => handleComplete(assign)}
                            >
                              ✓ {t('reportDetail.completeBtn')}
                            </button>
                          )}
                          {canReject && (
                            <button
                              type="button"
                              className="btn btn-ghost btn-sm"
                              style={{ color: 'var(--emergency-red)', borderColor: 'var(--emergency-red)' }}
                              disabled={actionLoading}
                              onClick={() => {
                                setTargetAssignment(assign);
                                setRejectModalOpen(true);
                              }}
                            >
                              {t('reportDetail.rejectBtn')}
                            </button>
                          )}
                        </div>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Rejection Modal */}
      {rejectModalOpen && (
        <div className={styles.modalOverlay} onClick={() => setRejectModalOpen(false)}>
          <div className={styles.modalContent} onClick={(e) => e.stopPropagation()}>
            <div className={styles.modalHeader}>
              <h4>{t('reportDetail.rejectModalTitle')}</h4>
              <button type="button" className={styles.closeBtn} onClick={() => setRejectModalOpen(false)}>✕</button>
            </div>
            <div className={styles.modalBody}>
              <p className="font-sm text-secondary">
                {t('reportDetail.rejectReasonPrompt')}
              </p>
              <textarea
                className="input"
                rows="4"
                placeholder={t('reportDetail.rejectPlaceholder')}
                value={rejectionReason}
                onChange={(e) => setRejectionReason(e.target.value)}
                style={{ marginTop: 8 }}
              />
            </div>
            <div className={styles.modalFooter}>
              <button type="button" className="btn btn-ghost" onClick={() => setRejectModalOpen(false)}>
                {t('reportDetail.cancelBtn')}
              </button>
              <button type="button" className="btn btn-danger" onClick={handleRejectSubmit}>
                {t('reportDetail.confirmRejectBtn')}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
