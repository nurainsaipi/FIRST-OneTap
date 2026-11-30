import React, { createContext, useContext, useState, useEffect } from 'react';
import { translations } from '../utils/translations';

const LanguageContext = createContext(null);

const STORAGE_KEY = 'first_dashboard_lang';
const DEFAULT_LANG = 'id';

export function LanguageProvider({ children }) {
  const [language, setLanguageState] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      return saved === 'en' ? 'en' : DEFAULT_LANG;
    } catch {
      return DEFAULT_LANG;
    }
  });

  const setLanguage = (newLang) => {
    const valid = newLang === 'en' ? 'en' : 'id';
    setLanguageState(valid);
    try {
      localStorage.setItem(STORAGE_KEY, valid);
    } catch (e) {
      console.warn('Failed to save language preference:', e);
    }
  };

  // Translation helper: t('section.key')
  const t = (path, fallback = '') => {
    if (!path) return fallback;
    const keys = path.split('.');
    
    // Search in current language
    let current = translations[language];
    for (const key of keys) {
      if (current && typeof current === 'object' && key in current) {
        current = current[key];
      } else {
        current = undefined;
        break;
      }
    }
    if (typeof current === 'string') return current;

    // Fallback to Indonesian if missing in current language
    if (language !== 'id') {
      let defaultCurrent = translations.id;
      for (const key of keys) {
        if (defaultCurrent && typeof defaultCurrent === 'object' && key in defaultCurrent) {
          defaultCurrent = defaultCurrent[key];
        } else {
          defaultCurrent = undefined;
          break;
        }
      }
      if (typeof defaultCurrent === 'string') return defaultCurrent;
    }

    return fallback || path;
  };

  // Specific helpers
  const getCategoryLabel = (category) => {
    return t(`categories.${category}`, category || '');
  };

  const getAgencyLabel = (agency) => {
    return t(`agencies.${agency}`, agency || '');
  };

  const getStatusLabel = (status) => {
    return t(`statuses.${status}`, status || '');
  };

  const formatTimestamp = (ts) => {
    if (!ts) return '-';
    const d = ts.toDate ? ts.toDate() : new Date((ts.seconds || 0) * 1000);
    return d.toLocaleString(language === 'en' ? 'en-US' : 'id-ID', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const formatTimeAgo = (ts) => {
    if (!ts) return '';
    const d = ts.toDate ? ts.toDate() : new Date((ts.seconds || 0) * 1000);
    const diff = Math.floor((Date.now() - d.getTime()) / 1000);
    if (language === 'en') {
      if (diff < 60) return `${diff}s ago`;
      if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
      if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
      return `${Math.floor(diff / 86400)}d ago`;
    }
    if (diff < 60) return `${diff}d lalu`;
    if (diff < 3600) return `${Math.floor(diff / 60)}m lalu`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}j lalu`;
    return `${Math.floor(diff / 86400)}h lalu`;
  };

  return (
    <LanguageContext.Provider
      value={{
        language,
        setLanguage,
        t,
        getCategoryLabel,
        getAgencyLabel,
        getStatusLabel,
        formatTimestamp,
        formatTimeAgo,
        isId: language === 'id',
        isEn: language === 'en',
      }}
    >
      {children}
    </LanguageContext.Provider>
  );
}

export function useLanguage() {
  const ctx = useContext(LanguageContext);
  if (!ctx) {
    throw new Error('useLanguage must be used within a LanguageProvider');
  }
  return ctx;
}
