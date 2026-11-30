import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import logoImg from '../../assets/first_logo.png';
import '../../styles/globals.css';
import styles from './Login.module.css';

// Static network nodes for the left panel SVG overlay
const NODES = [
  { cx: '18%', cy: '22%', r: 5, fill: '#1e60f9' },
  { cx: '52%', cy: '38%', r: 7, fill: '#1e60f9' },  // centre hub
  { cx: '78%', cy: '18%', r: 5, fill: '#10b981' },
  { cx: '72%', cy: '62%', r: 5, fill: '#3b82f6' },
  { cx: '30%', cy: '70%', r: 5, fill: '#f59e0b' },
  { cx: '88%', cy: '50%', r: 4, fill: '#10b981' },
];

const LINES = [
  { x1: '18%', y1: '22%', x2: '52%', y2: '38%' },
  { x1: '52%', y1: '38%', x2: '78%', y2: '18%' },
  { x1: '52%', y1: '38%', x2: '72%', y2: '62%' },
  { x1: '52%', y1: '38%', x2: '30%', y2: '70%' },
  { x1: '72%', y1: '62%', x2: '88%', y2: '50%' },
  { x1: '30%', y1: '70%', x2: '18%', y2: '22%' },
];

export default function Login() {
  const { login, loading, error, user, profile } = useAuth();
  const { t, language } = useLanguage();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [localError, setLocalError] = useState('');
  const [remember, setRemember] = useState(false);

  if (user && profile) return <Navigate to="/dashboard" replace />;

  async function handleSubmit(e) {
    e.preventDefault();
    setLocalError('');
    if (!email || !password) {
      setLocalError(t('login.emptyFieldsError'));
      return;
    }
    setSubmitting(true);
    try {
      await login(email, password);
    } catch (err) {
      setLocalError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  function handleQuickFill(presetEmail) {
    setEmail(presetEmail);
    setPassword('Password123!');
  }

  const quickAccounts = [
    { label: 'Super Admin', email: 'admin@first.emergency.id', color: '#1e60f9' },
    { label: language === 'en' ? 'Police' : 'Kepolisian', email: 'polisi@first.emergency.id', color: '#3b82f6' },
    { label: language === 'en' ? 'Hospital' : 'Rumah Sakit', email: 'rumahsakit@first.emergency.id', color: '#10b981' },
    { label: 'Damkar', email: 'damkar@first.emergency.id', color: '#f59e0b' },
  ];

  return (
    <div className={styles.root}>

      {/* ───── LEFT PANEL ───── */}
      <div className={styles.left}>

        {/* Network SVG overlay */}
        <svg className={styles.networkSvg} viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
          {LINES.map((l, i) => (
            <line
              key={i}
              x1={l.x1} y1={l.y1} x2={l.x2} y2={l.y2}
              stroke="rgba(255,255,255,0.35)"
              strokeWidth="0.3"
              strokeDasharray="2 1.5"
            />
          ))}
          {NODES.map((n, i) => (
            <circle key={i} cx={n.cx} cy={n.cy} r={n.r * 0.3} fill={n.fill} opacity="0.9" />
          ))}
        </svg>

        {/* Brand — top left */}
        <div className={styles.brand}>
          <img src={logoImg} alt="FIRST" className={styles.brandLogo} />
          <div>
            <div className={styles.brandName}>FIRST</div>
            <div className={styles.brandSub}>Command Center</div>
          </div>
        </div>

        {/* Centre spacer */}
        <div className={styles.leftCenter} />

        {/* Bottom — headline + status */}
        <div className={styles.leftBottom}>
          <h1 className={styles.headline}>
            Satu layar.<br />
            Tiga instansi.<br />
            Respons dalam hitungan detik.
          </h1>
          <p className={styles.headlineSub}>
            Pantau laporan darurat, kerahkan unit terdekat, dan koordinasikan lapangan secara real-time.
          </p>

        </div>

      </div>

      {/* ───── RIGHT PANEL ───── */}
      <div className={styles.right}>
        <div className={styles.form}>

          <div className={styles.formHeader}>
            <h2>{t('login.loginTitle')}</h2>
            <p className={styles.formSub}>{t('login.loginSub')}</p>
          </div>

          {(localError || error) && (
            <div className={styles.errorBox}>
              <span>⚠</span> {localError || error}
            </div>
          )}

          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
            {/* Email */}
            <div className={styles.field}>
              <label>{t('login.emailLabel')}</label>
              <div className={styles.inputWrap}>
                <span className={styles.inputIcon}>✉</span>
                <input
                  className="input"
                  type="email"
                  placeholder="damkar@first.emergency.id"
                  value={email}
                  onChange={e => setEmail(e.target.value)}
                  autoComplete="email"
                />
              </div>
            </div>

            {/* Password */}
            <div className={styles.field}>
              <label>{t('login.passwordLabel')}</label>
              <div className={styles.inputWrap}>
                <span className={styles.inputIcon}>🔒</span>
                <div className={styles.pwdWrap} style={{ flex: 1 }}>
                  <input
                    className="input"
                    style={{ width: '100%', paddingLeft: '40px' }}
                    type={showPwd ? 'text' : 'password'}
                    placeholder="••••••••••"
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                    autoComplete="current-password"
                  />
                  <button
                    type="button"
                    className={styles.eyeBtn}
                    onClick={() => setShowPwd(v => !v)}
                    aria-label={showPwd ? t('login.hidePwd') : t('login.showPwd')}
                  >
                    {showPwd
                      ? <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
                      : <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                    }
                  </button>
                </div>
              </div>
            </div>

            {/* Remember + Forgot */}
            <div className={styles.rememberRow}>
              <label className={styles.rememberLabel}>
                <input
                  type="checkbox"
                  checked={remember}
                  onChange={e => setRemember(e.target.checked)}
                />
                Ingat perangkat ini
              </label>
              <a href="#" className={styles.forgotLink}>Lupa password?</a>
            </div>

            <button
              type="submit"
              className={`btn btn-primary btn-lg ${styles.submitBtn}`}
              disabled={submitting || loading}
            >
              {submitting ? <span className="spinner" /> : null}
              {submitting ? t('login.verifying') : `${t('login.submitBtn')} →`}
            </button>
          </form>

          {/* Quick access grid */}
          <div className={styles.divider}>AKSES CEPAT (DEMO)</div>

          <div className={styles.quickGrid}>
            {quickAccounts.map(acc => (
              <button
                key={acc.email}
                type="button"
                className={styles.quickBtn}
                onClick={() => handleQuickFill(acc.email)}
              >
                <span className={styles.quickDot} style={{ background: acc.color }} />
                {acc.label}
              </button>
            ))}
          </div>

          {/* Security footer */}
          <div className={styles.footerSecurity}>
            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0110 0v4"/></svg>
            Koneksi terenkripsi · Akses hanya untuk petugas berwenang
          </div>

        </div>
      </div>

    </div>
  );
}
