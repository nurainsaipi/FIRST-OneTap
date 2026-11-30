import React, { useState } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import styles from './Accounts.module.css';

export default function Accounts() {
  const { profile, role, isSuperAdmin, agencyLabel } = useAuth();
  const { t, getAgencyLabel, language } = useLanguage();
  const [search, setSearch] = useState('');
  const [filterAgency, setFilterAgency] = useState('all');
  const [showAddModal, setShowAddModal] = useState(false);

  // Official accounts list adhering strictly to the 4 official roles
  const [accountsList, setAccountsList] = useState([
    {
      uid: 'unit-adm-01',
      displayName: 'Super Admin FIRST',
      email: 'admin@first.emergency.id',
      agency: 'super_admin',
      agencyLabel: 'Komando Terpadu FIRST',
      role: 'super_admin',
      unitName: 'Command Center Pusat',
      status: 'active',
      lastActive: language === 'en' ? 'Active now' : 'Aktif saat ini',
    },
    {
      uid: 'unit-pol-01',
      displayName: 'Patroli Sektor Tanah Abang',
      email: 'polisi@first.emergency.id',
      agency: 'police',
      agencyLabel: 'Kepolisian RI',
      role: 'police',
      unitName: 'Unit Patroli Polsek',
      status: 'active',
      lastActive: '12m lalu',
    },
    {
      uid: 'unit-med-01',
      displayName: 'Ambulans IGD RS Cipto',
      email: 'rumahsakit@first.emergency.id',
      agency: 'hospital',
      agencyLabel: 'Rumah Sakit & Medis',
      role: 'hospital',
      unitName: 'Ambulans Gawat Darurat',
      status: 'active',
      lastActive: '25m lalu',
    },
    {
      uid: 'unit-dam-01',
      displayName: 'Damkar Sektor Senen (Unit 02)',
      email: 'damkar@first.emergency.id',
      agency: 'fire_department',
      agencyLabel: 'Dinas Pemadam Kebakaran',
      role: 'fire_department',
      unitName: 'Armada Quick Response Damkar',
      status: 'active',
      lastActive: '40m lalu',
    },
  ]);

  // Form State for Adding Account
  const [newEmail, setNewEmail] = useState('');
  const [newName, setNewName] = useState('');
  const [newAgency, setNewAgency] = useState('police');
  const [newUnit, setNewUnit] = useState('');

  const filtered = accountsList.filter((a) => {
    // If not super admin, only view own agency's accounts
    if (!isSuperAdmin && a.role !== role) return false;

    const matchAgency = filterAgency === 'all' || a.agency === filterAgency;
    const matchSearch =
      !search ||
      a.displayName.toLowerCase().includes(search.toLowerCase()) ||
      a.email.toLowerCase().includes(search.toLowerCase()) ||
      a.unitName.toLowerCase().includes(search.toLowerCase());
    return matchAgency && matchSearch;
  });

  function handleCreateAccount(e) {
    e.preventDefault();
    if (!newName || !newEmail || !newUnit) {
      alert(language === 'en' ? 'Please complete all form fields.' : 'Mohon lengkapi semua kolom formulir.');
      return;
    }

    const agencyLabels = {
      police: getAgencyLabel('police'),
      hospital: getAgencyLabel('hospital'),
      fire_department: getAgencyLabel('fire_department'),
      super_admin: getAgencyLabel('super_admin'),
    };

    const newAcc = {
      uid: `unit-${Date.now()}`,
      displayName: newName,
      email: newEmail,
      agency: newAgency,
      agencyLabel: agencyLabels[newAgency],
      role: newAgency,
      unitName: newUnit,
      status: 'active',
      lastActive: language === 'en' ? 'Recently registered' : 'Baru didaftarkan',
    };

    setAccountsList([newAcc, ...accountsList]);
    setShowAddModal(false);
    setNewName('');
    setNewEmail('');
    setNewUnit('');
    alert(language === 'en' ? 'Officer unit account registered successfully.' : 'Akun petugas & unit berhasil ditambahkan.');
  }

  const displayedAgency = (role && getAgencyLabel(role)) || agencyLabel;

  return (
    <div className={styles.page}>
      {/* Header */}
      <div className={styles.header}>
        <div>
          <h2 className={styles.title}>{t('accounts.title')}</h2>
          <p className={styles.subTitle}>
            {t('accounts.subTitle')}
          </p>
        </div>
        {isSuperAdmin && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setShowAddModal(true)}
          >
            {t('accounts.addUnitBtn')}
          </button>
        )}
      </div>

      {/* Role Notice */}
      {!isSuperAdmin && (
        <div className={styles.roleNotice}>
          <span>ℹ️</span> {language === 'en'
            ? <>You are logged in with <strong>{displayedAgency}</strong> permissions. You can only view units of your agency. Full account management is managed by Super Admin.</>
            : <>Anda masuk dengan hak akses <strong>{displayedAgency}</strong>. Anda hanya dapat melihat informasi unit instansi Anda. Pengelolaan akun penuh dilakukan oleh Super Admin.</>
          }
        </div>
      )}

      {/* Filter and Search */}
      <div className={styles.filterRow}>
        {isSuperAdmin && (
          <div className={styles.agencyChips}>
            {[
              { id: 'all', label: language === 'en' ? 'All Agencies' : 'Semua Instansi', icon: null },
              { id: 'police', label: getAgencyLabel('police'), icon: 'shield' },
              { id: 'hospital', label: getAgencyLabel('hospital'), icon: 'medical' },
              { id: 'fire_department', label: getAgencyLabel('fire_department'), icon: 'fire' },
              { id: 'super_admin', label: getAgencyLabel('super_admin'), icon: 'users' },
            ].map((ag) => (
              <button
                key={ag.id}
                type="button"
                className={`${styles.chip} ${filterAgency === ag.id ? styles.chipActive : ''}`}
                onClick={() => setFilterAgency(ag.id)}
                style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}
              >
                {ag.icon && <Icon name={ag.icon} size={14} />}
                <span>{ag.label}</span>
              </button>
            ))}
          </div>
        )}

        <div className={styles.searchBox}>
          <input
            type="text"
            className="input"
            placeholder={t('accounts.searchPlaceholder')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      {/* Accounts Table Card */}
      <div className={`card ${styles.tableCard}`}>
        <div className={styles.tableWrap}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>{language === 'en' ? 'OFFICER / COMMANDER' : 'NAMA PETUGAS'}</th>
                <th>{language === 'en' ? 'OFFICIAL AGENCY' : 'INSTANSI RESMI'}</th>
                <th>{language === 'en' ? 'FIELD UNIT NAME' : 'NAMA UNIT LAPANGAN'}</th>
                <th>{language === 'en' ? 'SYSTEM ROLE' : 'ROLE SISTEM'}</th>
                <th>{language === 'en' ? 'ACCOUNT STATUS' : 'STATUS AKUN'}</th>
                <th>{language === 'en' ? 'LAST ACTIVITY' : 'AKTIVITAS TERAKHIR'}</th>
                {isSuperAdmin && <th>{language === 'en' ? 'ACTIONS' : 'AKSI'}</th>}
              </tr>
            </thead>
            <tbody>
              {filtered.map((item) => (
                <tr key={item.uid}>
                  <td>
                    <div className={styles.userCell}>
                      <div className={styles.avatar}>
                        {item.displayName.charAt(0)}
                      </div>
                      <div>
                        <span className={styles.userName}>{item.displayName}</span>
                        <span className={styles.userEmail}>{item.email}</span>
                      </div>
                    </div>
                  </td>
                  <td>
                    <span className={styles.agencyText}>{getAgencyLabel(item.agency) || item.agencyLabel}</span>
                  </td>
                  <td>
                    <span className="font-semibold text-primary">{item.unitName}</span>
                  </td>
                  <td>
                    <span className={`badge ${
                      item.role === 'super_admin' ? 'badge-purple' :
                      item.role === 'police' ? 'badge-blue' :
                      item.role === 'hospital' ? 'badge-teal' : 'badge-red'
                    }`}>
                      {getAgencyLabel(item.role)}
                    </span>
                  </td>
                  <td>
                    <span className="badge badge-green font-xs">
                      {language === 'en' ? 'Active' : 'Aktif'}
                    </span>
                  </td>
                  <td>
                    <span className="font-xs text-muted">{item.lastActive}</span>
                  </td>
                  {isSuperAdmin && (
                    <td>
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => alert(language === 'en' ? `Account status for ${item.displayName} verified.` : `Status akun ${item.displayName} terverifikasi.`)}
                      >
                        {language === 'en' ? 'Manage' : 'Kelola'}
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add Account Modal (Super Admin) */}
      {showAddModal && (
        <div className={styles.modalOverlay} onClick={() => setShowAddModal(false)}>
          <div className={styles.modalContent} onClick={(e) => e.stopPropagation()}>
            <div className={styles.modalHeader}>
              <h4>{language === 'en' ? 'Register New Officer & Unit Account' : 'Daftarkan Akun Petugas & Unit Baru'}</h4>
              <button type="button" className={styles.closeBtn} onClick={() => setShowAddModal(false)}>✕</button>
            </div>
            <form onSubmit={handleCreateAccount} className={styles.modalForm}>
              <div className={styles.field}>
                <label>{language === 'en' ? 'Officer / Commander Name' : 'Nama Petugas / Komandan'}</label>
                <input
                  type="text"
                  className="input"
                  placeholder={language === 'en' ? 'e.g. Officer Smith / Dr. Sarah' : 'Contoh: Bripka Hendra / dr. Sarah'}
                  value={newName}
                  onChange={(e) => setNewName(e.target.value)}
                  required
                />
              </div>

              <div className={styles.field}>
                <label>{language === 'en' ? 'Official Agency Email' : 'Email Dinas Resmi'}</label>
                <input
                  type="email"
                  className="input"
                  placeholder="officer@agency.gov"
                  value={newEmail}
                  onChange={(e) => setNewEmail(e.target.value)}
                  required
                />
              </div>

              <div className={styles.field}>
                <label>{language === 'en' ? 'Agency & Access Role' : 'Instansi & Hak Akses'}</label>
                <select
                  className="input"
                  value={newAgency}
                  onChange={(e) => setNewAgency(e.target.value)}
                >
                  <option value="police">{getAgencyLabel('police')} (`police`)</option>
                  <option value="hospital">{getAgencyLabel('hospital')} (`hospital`)</option>
                  <option value="fire_department">{getAgencyLabel('fire_department')} (`fire_department`)</option>
                  <option value="super_admin">{getAgencyLabel('super_admin')} (`super_admin`)</option>
                </select>
              </div>

              <div className={styles.field}>
                <label>{language === 'en' ? 'Operational Unit Name' : 'Nama Unit Operasional'}</label>
                <input
                  type="text"
                  className="input"
                  placeholder={language === 'en' ? 'e.g. Sector 1 Patrol Unit / ICU Ambulance' : 'Contoh: Unit Patroli Polsek / Ambulans IGD'}
                  value={newUnit}
                  onChange={(e) => setNewUnit(e.target.value)}
                  required
                />
              </div>

              <div className={styles.modalActions}>
                <button type="button" className="btn btn-ghost" onClick={() => setShowAddModal(false)}>
                  {t('reportDetail.cancelBtn')}
                </button>
                <button type="submit" className="btn btn-primary">
                  {language === 'en' ? 'Save Officer Account' : 'Simpan Akun Petugas'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
