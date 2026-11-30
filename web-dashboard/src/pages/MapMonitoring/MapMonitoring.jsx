import React, { useState, useEffect, useRef, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth, OFFICIAL_ROLES } from '../../contexts/AuthContext';
import { useLanguage } from '../../contexts/LanguageContext';
import Icon from '../../components/Icon/Icon';
import {
  listenReports,
  CATEGORY_ICONS,
} from '../../services/firestoreService';
import styles from './MapMonitoring.module.css';

// Dark navy/silver map style consistent with FIRST dashboard theme
const DARK_MAP_STYLE = [
  { elementType: 'geometry', stylers: [{ color: '#0d152a' }] },
  { elementType: 'labels.text.stroke', stylers: [{ color: '#0d152a' }] },
  { elementType: 'labels.text.fill', stylers: [{ color: '#7488a6' }] },
  {
    featureType: 'administrative.locality',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#cbd5e1' }],
  },
  {
    featureType: 'poi',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#64748b' }],
  },
  {
    featureType: 'poi.park',
    elementType: 'geometry',
    stylers: [{ color: '#0b2028' }],
  },
  {
    featureType: 'poi.park',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#34d399' }],
  },
  {
    featureType: 'road',
    elementType: 'geometry',
    stylers: [{ color: '#1e293b' }],
  },
  {
    featureType: 'road',
    elementType: 'geometry.stroke',
    stylers: [{ color: '#162035' }],
  },
  {
    featureType: 'road',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#94a3b8' }],
  },
  {
    featureType: 'road.highway',
    elementType: 'geometry',
    stylers: [{ color: '#253452' }],
  },
  {
    featureType: 'road.highway',
    elementType: 'geometry.stroke',
    stylers: [{ color: '#1a253c' }],
  },
  {
    featureType: 'road.highway',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#cbd5e1' }],
  },
  {
    featureType: 'transit',
    elementType: 'geometry',
    stylers: [{ color: '#1e293b' }],
  },
  {
    featureType: 'transit.station',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#38bdf8' }],
  },
  {
    featureType: 'water',
    elementType: 'geometry',
    stylers: [{ color: '#070c1a' }],
  },
  {
    featureType: 'water',
    elementType: 'labels.text.fill',
    stylers: [{ color: '#38bdf8' }],
  },
  {
    featureType: 'water',
    elementType: 'labels.text.stroke',
    stylers: [{ color: '#070c1a' }],
  },
];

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

// Validate GPS coordinates strictly
function getValidCoordinates(rep) {
  if (!rep) return null;
  const lat = rep.locationLatitude ?? rep.latitude;
  const lng = rep.locationLongitude ?? rep.longitude;

  if (
    typeof lat === 'number' &&
    typeof lng === 'number' &&
    Number.isFinite(lat) &&
    Number.isFinite(lng) &&
    lat >= -90 &&
    lat <= 90 &&
    lng >= -180 &&
    lng <= 180
  ) {
    return { lat, lng };
  }
  return null;
}

// Marker pin generator based on category colors:
// fire: red/orange, crime: blue, traffic: amber, medical: green, disaster: purple
function getMarkerIcon(category, isSelected) {
  let color = '#3b82f6'; // default crime/blue
  switch (category) {
    case 'fire':
      color = '#f97316'; // red/orange
      break;
    case 'crime':
      color = '#3b82f6'; // blue
      break;
    case 'traffic':
      color = '#f59e0b'; // amber
      break;
    case 'medical':
      color = '#10b981'; // green
      break;
    case 'disaster':
      color = '#a855f7'; // purple
      break;
    default:
      color = '#ef4444';
  }

  const width = isSelected ? 34 : 26;
  const height = isSelected ? 44 : 34;
  const strokeWidth = isSelected ? 2 : 1.5;
  const circleRadius = isSelected ? 4.5 : 3.5;

  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}" viewBox="0 0 24 32">
    <path fill="${color}" stroke="#ffffff" stroke-width="${strokeWidth}" d="M12 0C5.37 0 0 5.37 0 12c0 8.5 12 20 12 20s12-11.5 12-20c0-6.63-5.37-12-12-12z"/>
    <circle cx="12" cy="11" r="${circleRadius}" fill="#ffffff"/>
  </svg>`;

  return {
    url: 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg),
    scaledSize: new window.google.maps.Size(width, height),
    anchor: new window.google.maps.Point(width / 2, height),
  };
}

// Global script loader helper to prevent duplicate script tags
function loadGoogleMaps(apiKey) {
  if (window.google && window.google.maps) {
    return Promise.resolve(window.google.maps);
  }

  const existingScript = document.getElementById('google-maps-script');
  if (existingScript) {
    return new Promise((resolve, reject) => {
      if (window.google && window.google.maps) {
        resolve(window.google.maps);
        return;
      }
      existingScript.addEventListener('load', () => resolve(window.google.maps));
      existingScript.addEventListener('error', (err) => reject(err));
    });
  }

  return new Promise((resolve, reject) => {
    const script = document.createElement('script');
    script.id = 'google-maps-script';
    script.src = `https://maps.googleapis.com/maps/api/js?key=${apiKey}`;
    script.async = true;
    script.defer = true;
    script.onload = () => resolve(window.google.maps);
    script.onerror = (e) => reject(new Error('Failed to load Google Maps script'));
    document.head.appendChild(script);
  });
}

export default function MapMonitoring() {
  const { role } = useAuth();
  const { t, getCategoryLabel, getStatusLabel, formatTimeAgo, language } = useLanguage();
  const navigate = useNavigate();

  const [reports, setReports] = useState([]);
  const [selectedIncident, setSelectedIncident] = useState(null);
  const [categoryFilter, setCategoryFilter] = useState('all');
  const [statusFilter, setStatusFilter] = useState('all');

  // Google Maps State: 'loading' | 'ready' | 'error' | 'missing_key'
  const [mapStatus, setMapStatus] = useState('loading');
  const [mapErrorMsg, setMapErrorMsg] = useState('');

  const mapContainerRef = useRef(null);
  const mapInstanceRef = useRef(null);
  const markersRef = useRef([]);

  // 1. Listen to Firestore reports in real time
  useEffect(() => {
    const unsub = listenReports(
      role,
      (data) => {
        setReports(data);
        if (data.length > 0 && !selectedIncident) {
          setSelectedIncident(data[0]);
        }
      },
      (err) => {
        console.error('Error listening to reports in MapMonitoring:', err);
      }
    );
    return unsub;
  }, [role]);

  // 2. Filter reports by category and status
  const filtered = useMemo(() => {
    return reports.filter((r) => {
      const matchCat = categoryFilter === 'all' || r.category === categoryFilter;
      const matchStatus = statusFilter === 'all' || r.status === statusFilter;
      return matchCat && matchStatus;
    });
  }, [reports, categoryFilter, statusFilter]);

  // Extract reports with verified valid coordinates
  const validReports = useMemo(() => {
    return filtered
      .map((rep) => ({ rep, coords: getValidCoordinates(rep) }))
      .filter((item) => item.coords !== null);
  }, [filtered]);

  // 3. Initialize Google Maps once
  useEffect(() => {
    const apiKey = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
    if (!apiKey) {
      setMapStatus('missing_key');
      return;
    }

    let isMounted = true;

    // Listen for Google Maps auth failure
    window.gm_authFailure = () => {
      if (isMounted) {
        setMapStatus('error');
        setMapErrorMsg('Google Maps API Key Authentication Failure (Billing or API Key restriction)');
      }
    };

    loadGoogleMaps(apiKey)
      .then((googleMaps) => {
        if (!isMounted || !mapContainerRef.current) return;

        // Create Map instance if not created yet
        if (!mapInstanceRef.current) {
          const map = new googleMaps.Map(mapContainerRef.current, {
            center: { lat: -6.2088, lng: 106.8456 },
            zoom: 12,
            styles: DARK_MAP_STYLE,
            disableDefaultUI: true,
            zoomControl: true,
            mapTypeControl: false,
            streetViewControl: false,
            fullscreenControl: false,
            backgroundColor: '#0d152a',
          });
          mapInstanceRef.current = map;
        }

        setMapStatus('ready');
      })
      .catch((err) => {
        if (!isMounted) return;
        setMapStatus('error');
        setMapErrorMsg(err?.message || 'Gagal memuat Google Maps API');
      });

    return () => {
      isMounted = false;
    };
  }, []);

  // 4. Synchronize markers when map is ready or filtered reports change
  useEffect(() => {
    if (mapStatus !== 'ready' || !mapInstanceRef.current || !window.google?.maps) {
      return;
    }

    // Clean up previous markers and their listeners
    markersRef.current.forEach(({ marker, listener }) => {
      if (listener && window.google?.maps?.event) {
        window.google.maps.event.removeListener(listener);
      }
      marker.setMap(null);
    });
    markersRef.current = [];

    // Create markers for reports with valid coordinates only
    const newMarkers = [];
    validReports.forEach(({ rep, coords }) => {
      const isSelected = selectedIncident?.id === rep.id;
      const marker = new window.google.maps.Marker({
        position: coords,
        map: mapInstanceRef.current,
        title: `#${rep.id} - ${rep.locationAddress || rep.locationText || 'Insiden'}`,
        icon: getMarkerIcon(rep.category, isSelected),
        zIndex: isSelected ? 999 : 10,
      });

      const listener = marker.addListener('click', () => {
        setSelectedIncident(rep);
        mapInstanceRef.current.panTo(coords);
      });

      newMarkers.push({ id: rep.id, marker, listener, coords, category: rep.category });
    });

    markersRef.current = newMarkers;

    return () => {
      newMarkers.forEach(({ marker, listener }) => {
        if (listener && window.google?.maps?.event) {
          window.google.maps.event.removeListener(listener);
        }
        marker.setMap(null);
      });
    };
  }, [mapStatus, validReports]);

  // 5. Update marker styles & pan when selectedIncident changes
  useEffect(() => {
    if (!selectedIncident || !mapInstanceRef.current || !window.google?.maps) return;

    markersRef.current.forEach(({ id, marker, category, coords }) => {
      const isSelected = id === selectedIncident.id;
      marker.setIcon(getMarkerIcon(category, isSelected));
      marker.setZIndex(isSelected ? 999 : 10);
      if (isSelected) {
        mapInstanceRef.current.panTo(coords);
      }
    });
  }, [selectedIncident]);

  const selectedCoords = getValidCoordinates(selectedIncident);

  return (
    <div className={styles.mapPage}>
      {/* Map Canvas */}
      <div className={styles.mapCanvas}>
        {/* Real Google Map Container */}
        <div ref={mapContainerRef} className={styles.googleMapContainer} />

        {/* Status Overlays */}
        {mapStatus === 'loading' && (
          <div className={styles.mapStatusOverlay}>
            <span className="spinner" />
            <p style={{ marginTop: 10, color: '#94a3b8', fontSize: '0.875rem' }}>
              {language === 'en' ? 'Loading Google Maps...' : 'Memuat Google Maps...'}
            </p>
          </div>
        )}

        {mapStatus === 'missing_key' && (
          <div className={styles.mapStatusOverlay}>
            <div className={styles.statusAlert}>
              <Icon name="alert" size={24} color="#f59e0b" />
              <h4>{language === 'en' ? 'Google Maps API Key Missing' : 'Google Maps API Key Belum Dikonfigurasi'}</h4>
              <p>
                {language === 'en'
                  ? 'VITE_GOOGLE_MAPS_API_KEY is not defined in .env. Please check your configuration.'
                  : 'Variabel VITE_GOOGLE_MAPS_API_KEY tidak ditemukan pada file .env.'}
              </p>
            </div>
          </div>
        )}

        {mapStatus === 'error' && (
          <div className={styles.mapStatusOverlay}>
            <div className={styles.statusAlert}>
              <Icon name="alert" size={24} color="#ef4444" />
              <h4>{language === 'en' ? 'Failed to Load Google Maps' : 'Gagal Memuat Google Maps'}</h4>
              <p>{mapErrorMsg || (language === 'en' ? 'Please check your internet connection and API Key restrictions.' : 'Periksa koneksi internet dan izin API Key Google Cloud Anda.')}</p>
            </div>
          </div>
        )}

        {/* Overlay Notice when No Valid GPS Reports */}
        {mapStatus === 'ready' && validReports.length === 0 && (
          <div className={styles.emptyGpsNotice}>
            <Icon name="pin" size={16} color="var(--accent-teal)" />
            <span>
              {reports.length === 0
                ? (language === 'en' ? 'No emergency reports available.' : 'Belum ada laporan darurat.')
                : filtered.length === 0
                ? (language === 'en' ? 'No reports match the current filter.' : 'Tidak ada laporan yang sesuai dengan filter.')
                : (language === 'en' ? 'Reports available, but none contain valid GPS coordinates.' : 'Laporan tersedia, namun tidak memiliki koordinat GPS valid.')}
            </span>
          </div>
        )}

        {/* Top Control Overlay */}
        <div className={styles.tacticalHeader}>
          <div className={styles.hudBadge}>
            <span className={styles.dotPulse} />
            <span>{t('map.hudTitle')}</span>
          </div>

          <div className={styles.filterGroup}>
            <select
              className="input font-xs"
              style={{ padding: '6px 10px', background: 'rgba(9, 15, 36, 0.9)', color: '#fff', width: 'auto', borderRadius: 8, border: '1px solid #1e293b' }}
              value={categoryFilter}
              onChange={(e) => setCategoryFilter(e.target.value)}
            >
              <option value="all">{t('categories.all')}</option>
              {(!role || role === 'super_admin' || (OFFICIAL_ROLES[role]?.categories || []).includes('fire')) && (
                <option value="fire">{getCategoryLabel('fire')}</option>
              )}
              {(!role || role === 'super_admin' || (OFFICIAL_ROLES[role]?.categories || []).includes('crime')) && (
                <option value="crime">{getCategoryLabel('crime')}</option>
              )}
              {(!role || role === 'super_admin' || (OFFICIAL_ROLES[role]?.categories || []).includes('traffic')) && (
                <option value="traffic">{getCategoryLabel('traffic')}</option>
              )}
              {(!role || role === 'super_admin' || (OFFICIAL_ROLES[role]?.categories || []).includes('medical')) && (
                <option value="medical">{getCategoryLabel('medical')}</option>
              )}
              {(!role || role === 'super_admin' || (OFFICIAL_ROLES[role]?.categories || []).includes('disaster')) && (
                <option value="disaster">{getCategoryLabel('disaster')}</option>
              )}
            </select>

            <select
              className="input font-xs"
              style={{ padding: '6px 10px', background: 'rgba(9, 15, 36, 0.9)', color: '#fff', width: 'auto', borderRadius: 8, border: '1px solid #1e293b' }}
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="all">{t('statuses.all')}</option>
              <option value="submitted">{getStatusLabel('submitted')}</option>
              <option value="claimed">{getStatusLabel('claimed')}</option>
              <option value="in_progress">{getStatusLabel('in_progress')}</option>
              <option value="completed">{getStatusLabel('completed')}</option>
            </select>
          </div>
        </div>

        {/* Map Footer Note */}
        <div className={styles.mapFooter}>
          <span>
            {language === 'en'
              ? `Active GPS Coordinates: ${validReports.length} of ${filtered.length} reports`
              : `Koordinat GPS Aktif: ${validReports.length} dari ${filtered.length} laporan`}
          </span>
          <span className="badge badge-gray font-xs">
            Google Maps JavaScript API
          </span>
        </div>
      </div>

      {/* Side Detail Panel */}
      <aside className={`card ${styles.sidePanel}`}>
        <div className={styles.panelHeader}>
          <h3>{language === 'en' ? 'Selected Point Details' : 'Detail Titik Terpilih'}</h3>
          <span className="badge badge-blue font-xs">{language === 'en' ? 'Interactive Map' : 'Peta Interaktif'}</span>
        </div>

        {selectedIncident ? (
          <div className={styles.incidentDetails}>
            <div className={styles.detailRow}>
              <span className={styles.code}>#{selectedIncident.id}</span>
              <span className="badge badge-blue font-xs" style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                {renderCategoryIcon(selectedIncident.category)}
                <span>{getCategoryLabel(selectedIncident.category)}</span>
              </span>
            </div>

            <h4 className={styles.detailAddress} style={{ display: 'inline-flex', alignItems: 'center', gap: 6 }}>
              <Icon name="pin" size={15} color="var(--accent-teal)" />
              <span>{selectedIncident.locationAddress || selectedIncident.locationText || (language === 'en' ? 'Field Coordinates' : 'Koordinat Lapangan')}</span>
            </h4>

            {selectedCoords ? (
              <p className="font-xs text-muted" style={{ fontFamily: 'monospace' }}>
                {language === 'en' ? 'Coordinates:' : 'Koordinat:'} {selectedCoords.lat.toFixed(5)}, {selectedCoords.lng.toFixed(5)}
              </p>
            ) : (
              <p className="font-xs text-muted" style={{ fontStyle: 'italic' }}>
                {language === 'en' ? 'No GPS coordinates recorded' : 'Koordinat GPS tidak terekam'}
              </p>
            )}

            <div className={styles.statusBox}>
              <span className="font-xs text-muted">Status:</span>
              <span className={`badge ${
                selectedIncident.status === 'completed' || selectedIncident.status === 'resolved' ? 'badge-green' :
                selectedIncident.status === 'in_progress' ? 'badge-teal' :
                selectedIncident.status === 'claimed' ? 'badge-blue' : 'badge-yellow'
              }`}>
                {getStatusLabel(selectedIncident.status)}
              </span>
            </div>

            <div className={styles.descBox}>
              <span className="font-xs text-muted">{language === 'en' ? 'Description:' : 'Keterangan:'}</span>
              <p className="font-sm text-primary" style={{ marginTop: 2 }}>
                {selectedIncident.description || (language === 'en' ? 'No detailed description.' : 'Tidak ada deskripsi rinci.')}
              </p>
            </div>

            <div className={styles.metaRow}>
              <span>{language === 'en' ? 'Time:' : 'Waktu:'} {formatTimeAgo(selectedIncident.createdAt)}</span>
              {selectedIncident.needsAmbulance && (
                <span className="text-red font-semibold" style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                  <Icon name="medical" size={13} />
                  <span>{language === 'en' ? 'Ambulance Needed' : 'Butuh Ambulans'}</span>
                </span>
              )}
            </div>

            <button
              type="button"
              className="btn btn-primary"
              style={{ marginTop: 12, justifyContent: 'center' }}
              onClick={() => navigate(`/reports/${selectedIncident.id}`)}
            >
              {language === 'en' ? 'Open Full Details & Actions →' : 'Buka Detail & Tindakan Lengkap →'}
            </button>
          </div>
        ) : (
          <div className={styles.emptyPrompt}>
            <p>{language === 'en' ? 'Click any incident marker on the map to view detailed information.' : 'Klik salah satu penanda insiden pada peta untuk melihat informasi rinci.'}</p>
          </div>
        )}
      </aside>
    </div>
  );
}
