import { useState, useEffect, useRef, useCallback, memo, useMemo } from "react";
import Hls from "hls.js";
import "./index.css";

// ── Icons (18px, stroke 1.5, currentColor) ──────────────────────────────────
function IconRadio({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M4.9 19.1C1 15.2 1 8.8 4.9 4.9" />
      <path d="M7.8 16.2c-2.3-2.3-2.3-6.1 0-8.5" />
      <circle cx="12" cy="12" r="2" />
      <path d="M16.2 7.8c2.3 2.3 2.3 6.1 0 8.5" />
      <path d="M19.1 4.9C23 8.8 23 15.1 19.1 19" />
    </svg>
  );
}

function IconHeart({ filled, size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill={filled ? "currentColor" : "none"} stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z" />
    </svg>
  );
}

function IconMic({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3Z" />
      <path d="M19 10v2a7 7 0 0 1-14 0v-2" />
      <line x1="12" x2="12" y1="19" y2="22" />
    </svg>
  );
}

function IconSearch({ size = 16 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="11" cy="11" r="8" />
      <line x1="21" y1="21" x2="16.65" y2="16.65" />
    </svg>
  );
}

function IconPlay({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="currentColor">
      <path d="M7 5.25a.75.75 0 0 1 1.14-.64l11.5 6.75a.75.75 0 0 1 0 1.28l-11.5 6.75A.75.75 0 0 1 7 18.75V5.25Z" />
    </svg>
  );
}

function IconPause({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="currentColor">
      <rect x="6" y="5" width="4" height="14" rx="1" />
      <rect x="14" y="5" width="4" height="14" rx="1" />
    </svg>
  );
}

function IconVolume({ level, muted, size = 18 }) {
  if (muted || level === 0) {
    return (
      <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
        <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5" />
        <line x1="22" y1="9" x2="16" y2="15" />
        <line x1="16" y1="9" x2="22" y2="15" />
      </svg>
    );
  }
  if (level < 0.5) {
    return (
      <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
        <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5" />
        <path d="M15.54 8.46a5 5 0 0 1 0 7.07" />
      </svg>
    );
  }
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5" />
      <path d="M15.54 8.46a5 5 0 0 1 0 7.07" />
      <path d="M19.07 4.93a10 10 0 0 1 0 14.14" />
    </svg>
  );
}

function IconCompass({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" />
      <polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76" />
    </svg>
  );
}

function IconMapPin({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function IconLibrary({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z" />
    </svg>
  );
}

function IconDownload({ size = 16 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
      <polyline points="7 10 12 15 17 10" />
      <line x1="12" y1="15" x2="12" y2="3" />
    </svg>
  );
}

function IconChevronDown({ size = 20 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="6 9 12 15 18 9" />
    </svg>
  );
}

function IconPanel({ size = 18 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="18" height="18" rx="2" />
      <line x1="15" y1="3" x2="15" y2="21" />
    </svg>
  );
}

// ── Constants ───────────────────────────────────────────────────────────────
const GENRES = [
  { label: "Top global", tag: "top" },
  { label: "Pop", tag: "pop" },
  { label: "Rock", tag: "rock" },
  { label: "Jazz", tag: "jazz" },
  { label: "Classical", tag: "classical" },
  { label: "Hip-Hop", tag: "hiphop" },
  { label: "Electronic", tag: "electronic" },
  { label: "News", tag: "news" },
  { label: "Dance", tag: "dance" },
];

const NETWORKS = [
  { label: "BBC Radio", term: "BBC", tag: "bbc" },
  { label: "Capital FM", term: "Capital FM", tag: "capital" },
  { label: "Heart UK", term: "Heart", tag: "heart" },
  { label: "NPR", term: "NPR", tag: "npr" },
  { label: "KISS", term: "KISS", tag: "kiss" },
];

function formatDuration(seconds) {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${m.toString().padStart(2, "0")}:${s.toString().padStart(2, "0")}`;
}

function useIsDesktop() {
  const [isDesktop, setIsDesktop] = useState(() =>
    typeof window !== "undefined" ? window.innerWidth >= 900 : true
  );
  useEffect(() => {
    const mq = window.matchMedia("(min-width: 900px)");
    const update = () => setIsDesktop(mq.matches);
    update();
    mq.addEventListener("change", update);
    return () => mq.removeEventListener("change", update);
  }, []);
  return isDesktop;
}

// ── Isolated Session Timer (prevents parent grid re-renders every second) ────
function useSessionTimer(isPlaying, stationId) {
  const [timer, setTimer] = useState({ id: stationId, count: 0 });
  useEffect(() => {
    if (!isPlaying) return;
    const id = setInterval(() => {
      setTimer((prev) =>
        prev.id === stationId
          ? { id: stationId, count: prev.count + 1 }
          : { id: stationId, count: 1 }
      );
    }, 1000);
    return () => clearInterval(id);
  }, [isPlaying, stationId]);
  return timer.id === stationId ? timer.count : 0;
}

// ── Subcomponents ───────────────────────────────────────────────────────────
function EqBars() {
  return (
    <div style={{ display: "flex", alignItems: "flex-end", gap: 3, height: 16 }} aria-hidden="true">
      <div className="eq-bar" />
      <div className="eq-bar" />
      <div className="eq-bar" />
      <div className="eq-bar" />
    </div>
  );
}

const StationLogo = memo(function StationLogo({ src, name, size = 56, isPlaying = false }) {
  const [failedSrc, setFailedSrc] = useState(null);
  const err = failedSrc === src;
  const initials = useMemo(
    () => (name || "R").split(/\s+/).slice(0, 2).map((w) => w[0]).join("").toUpperCase(),
    [name]
  );

  return (
    <div
      style={{
        width: size,
        height: size,
        borderRadius: size >= 64 ? 10 : 8,
        flexShrink: 0,
        overflow: "hidden",
        background: "var(--bg-raised)",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        border: isPlaying ? "1px solid var(--accent-primary)" : "1px solid var(--hairline)",
      }}
    >
      {!err && src ? (
        <img
          src={src}
          alt={name}
          onError={() => setFailedSrc(src)}
          loading="lazy"
          decoding="async"
          style={{ width: "100%", height: "100%", objectFit: "cover" }}
        />
      ) : (
        <span className="font-mono" style={{ fontWeight: 500, fontSize: Math.max(12, Math.round(size * 0.3)), color: "var(--text-secondary)" }}>
          {initials}
        </span>
      )}
    </div>
  );
});

function SkeletonCard() {
  return (
    <div className="card-surface" style={{ padding: 16, display: "flex", flexDirection: "column", gap: 12, height: 152 }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
        <div className="skeleton" style={{ width: 48, height: 48, borderRadius: 8 }} />
        <div className="skeleton" style={{ width: 24, height: 24, borderRadius: 6 }} />
      </div>
      <div className="skeleton" style={{ height: 16, width: "72%", borderRadius: 4, marginTop: "auto" }} />
      <div className="skeleton" style={{ height: 12, width: "44%", borderRadius: 4 }} />
    </div>
  );
}

const StationCard = memo(function StationCard({ station: s, isPlaying, isFav, onPlay, onFav }) {
  const firstTag = s.tags ? s.tags.split(",")[0]?.trim() : "";
  return (
    <div
      role="button"
      tabIndex={0}
      onClick={() => onPlay(s)}
      onKeyDown={(e) => {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          onPlay(s);
        }
      }}
      className={`card-surface ${isPlaying ? "is-playing" : ""}`}
      style={{
        padding: 16,
        cursor: "pointer",
        display: "flex",
        flexDirection: "column",
        gap: 12,
        minHeight: 152,
      }}
    >
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
        <StationLogo src={s.favicon} name={s.name} size={48} isPlaying={isPlaying} />
        <button
          type="button"
          className={`heart-btn ${isFav ? "active" : ""}`}
          onClick={(e) => {
            e.stopPropagation();
            onFav(s, e);
          }}
          aria-label={isFav ? `Remove ${s.name} from library` : `Save ${s.name} to library`}
        >
          <IconHeart filled={isFav} size={18} />
        </button>
      </div>

      <div style={{ marginTop: "auto", minWidth: 0 }}>
        <h3
          style={{
            fontSize: 15,
            fontWeight: 500,
            color: "var(--text-primary)",
            overflow: "hidden",
            textOverflow: "ellipsis",
            whiteSpace: "nowrap",
            marginBottom: 4,
          }}
        >
          {s.name}
        </h3>
        <div style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 12, color: "var(--text-muted)" }}>
          {isPlaying && (
            <span style={{ display: "inline-flex", alignItems: "center", gap: 6, color: "var(--accent-primary)", fontWeight: 500 }}>
              <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--accent-primary)" }} />
              Live
            </span>
          )}
          <span className="font-mono" style={{ fontSize: 12 }}>
            {s.countrycode || "INTL"}
          </span>
          {firstTag && (
            <span style={{ overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap", textTransform: "capitalize" }}>
              {firstTag}
            </span>
          )}
        </div>
      </div>
    </div>
  );
});

function HeroBanner({ onBrowse, onAbout }) {
  const [isDownloading, setIsDownloading] = useState(false);
  const [showToast, setShowToast] = useState(false);

  const handleDownload = () => {
    setIsDownloading(true);
    setTimeout(() => {
      window.location.href = "/download/tuner.apk";
      setTimeout(() => {
        setIsDownloading(false);
        setShowToast(true);
        setTimeout(() => setShowToast(false), 4500);
      }, 1500);
    }, 150);
  };

  return (
    <section
      className="hero-banner"
      style={{
        padding: "32px",
        borderRadius: 16,
        background: "var(--bg-surface)",
        border: "1px solid var(--hairline)",
        marginBottom: 32,
        position: "relative",
        display: "flex",
        flexWrap: "wrap",
        alignItems: "center",
        justifyContent: "space-between",
        gap: 24,
      }}
    >
      {showToast && (
        <div
          style={{
            position: "absolute",
            top: 16,
            right: 16,
            zIndex: 10,
            background: "var(--bg-raised)",
            border: "1px solid var(--hairline-strong)",
            color: "var(--text-primary)",
            padding: "8px 16px",
            borderRadius: 8,
            fontSize: 13,
            fontWeight: 500,
            display: "flex",
            alignItems: "center",
            gap: 8,
          }}
        >
          <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--positive)" }} />
          Android APK download started
        </div>
      )}

      <div style={{ maxWidth: 540, flex: "1 1 320px" }}>
        <h1
          style={{
            fontSize: "clamp(28px, 4vw, 40px)",
            fontWeight: 500,
            lineHeight: 1.12,
            letterSpacing: "-0.02em",
            color: "var(--text-primary)",
            marginBottom: 12,
          }}
        >
          Global radio, live in one place
        </h1>
        <p style={{ color: "var(--text-secondary)", fontSize: 15, lineHeight: 1.55, marginBottom: 24, maxWidth: "36rem" }}>
          Stream AM, FM, and internet broadcasts from 40,000+ public stations across web and Android without accounts or clutter.
        </p>
        <div className="hero-actions" style={{ display: "flex", flexWrap: "wrap", alignItems: "center", gap: 12 }}>
          <button
            type="button"
            onClick={handleDownload}
            disabled={isDownloading}
            className="btn-primary"
            style={{
              display: "inline-flex",
              alignItems: "center",
              justifyContent: "center",
              gap: 8,
              height: 44,
              padding: "0 20px",
              fontSize: 14,
              opacity: isDownloading ? 0.7 : 1,
            }}
          >
            {isDownloading ? (
              <>
                <div className="spinner" style={{ width: 16, height: 16, borderTopColor: "var(--bg-deepest)" }} />
                <span>Starting download</span>
              </>
            ) : (
              <>
                <IconDownload size={16} />
                <span>Download Android APK</span>
              </>
            )}
          </button>
          <button
            type="button"
            onClick={onAbout}
            className="btn-secondary"
            style={{ height: 44, padding: "0 16px", fontSize: 14 }}
          >
            Architecture
          </button>
        </div>
      </div>

      {/* Studio Receiver Spec Card (Moment) */}
      <div
        style={{
          flex: "0 1 260px",
          background: "var(--bg-deepest)",
          border: "1px solid var(--hairline)",
          borderRadius: 12,
          padding: 16,
          display: "flex",
          flexDirection: "column",
          gap: 12,
        }}
      >
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <span style={{ fontSize: 12, color: "var(--text-muted)" }}>Directory</span>
          <span style={{ display: "inline-flex", alignItems: "center", gap: 6, fontSize: 12, color: "var(--text-secondary)" }}>
            <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--accent-primary)" }} />
            Online
          </span>
        </div>
        <div className="font-mono tabular-nums" style={{ fontSize: 28, fontWeight: 500, lineHeight: 1, color: "var(--text-primary)" }}>
          40,000+
        </div>
        <div style={{ display: "flex", justifyContent: "space-between", fontSize: 12, color: "var(--text-muted)", borderTop: "1px solid var(--hairline)", paddingTop: 12 }}>
          <span>AAC / MP3 / HLS</span>
          <button
            type="button"
            onClick={onBrowse}
            style={{ background: "none", border: "none", color: "var(--accent-primary)", fontSize: 12, fontWeight: 500, cursor: "pointer" }}
          >
            Browse feed
          </button>
        </div>
      </div>
    </section>
  );
}

// ═══════════════════════════════════════════════════════════════════════════════
//  MAIN APP
// ═══════════════════════════════════════════════════════════════════════════════
export default function TunerApp() {
  const [stations, setStations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [genre, setGenre] = useState("top");
  const [query, setQuery] = useState("");
  const [debouncedQuery, setDebouncedQuery] = useState("");
  const [current, setCurrent] = useState(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [volume, setVolume] = useState(0.8);
  const [muted, setMuted] = useState(false);
  const [loadingStation, setLoadingStation] = useState(false);
  const [errorStatus, setErrorStatus] = useState("");
  const [tab, setTab] = useState("discover");
  const [userCountry, setUserCountry] = useState(null);
  const [listening, setListening] = useState(false);
  const [showAbout, setShowAbout] = useState(false);
  const [favorites, setFavorites] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("tuner_favs") || "[]");
    } catch {
      return [];
    }
  });
  const [isPlayerOpen, setPlayerOpen] = useState(false);
  const [isPlayerSidebarOpen, setPlayerSidebarOpen] = useState(true);

  const isDesktop = useIsDesktop();
  const sessionDuration = useSessionTimer(isPlaying, current?.stationuuid);

  const audioRef = useRef(null);
  const hlsRef = useRef(null);
  const gridRef = useRef(null);

  const isTypingSearch = query !== debouncedQuery;

  // Audio setup
  useEffect(() => {
    const audio = new Audio();
    audioRef.current = audio;

    const playHandler = () => {
      setIsPlaying(true);
      setLoadingStation(false);
      setErrorStatus("");
    };
    const waitHandler = () => setLoadingStation(true);
    const errHandler = () => {
      setLoadingStation(false);
      setIsPlaying(false);
      setErrorStatus("Stream offline");
    };

    audio.addEventListener("playing", playHandler);
    audio.addEventListener("waiting", waitHandler);
    audio.addEventListener("error", errHandler);
    audio.addEventListener("stalled", waitHandler);

    return () => {
      audio.pause();
      if (hlsRef.current) hlsRef.current.destroy();
      audio.removeEventListener("playing", playHandler);
      audio.removeEventListener("waiting", waitHandler);
      audio.removeEventListener("error", errHandler);
      audio.removeEventListener("stalled", waitHandler);
    };
  }, []);

  useEffect(() => {
    if (audioRef.current) {
      audioRef.current.volume = muted ? 0 : volume;
    }
  }, [volume, muted]);

  useEffect(() => {
    fetch("https://get.geojs.io/v1/ip/geo.json")
      .then((r) => r.json())
      .then((d) => {
        if (d.country_code) setUserCountry(d.country_code);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    const handler = setTimeout(() => setDebouncedQuery(query), 450);
    return () => clearTimeout(handler);
  }, [query]);

  useEffect(() => {
    let cancelled = false;
    const BASE = "https://de1.api.radio-browser.info/json/stations";
    let url = "";

    if (debouncedQuery.length >= 3) {
      url = `${BASE}/byname/${encodeURIComponent(debouncedQuery)}?hidebroken=true&limit=80&order=clickcount&reverse=true`;
    } else if (tab === "nearby" && userCountry) {
      url = `${BASE}/bycountrycodeexact/${encodeURIComponent(userCountry)}?hidebroken=true&limit=60&order=clickcount&reverse=true`;
    } else if (tab === "discover") {
      url =
        genre === "top"
          ? `${BASE}/topvote/80`
          : `${BASE}/bytagexact/${encodeURIComponent(genre)}?hidebroken=true&limit=80&order=clickcount&reverse=true`;
    } else {
      return;
    }

    (async () => {
      setLoading(true);
      try {
        const res = await fetch(url, { headers: { "User-Agent": "TunerApp/1.0" } });
        const data = await res.json();
        if (!cancelled) {
          setStations(data.filter((s) => s.url_resolved && s.name));
        }
      } catch (err) {
        if (!cancelled) console.error("Failed to fetch stations", err);
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [tab, genre, userCountry, debouncedQuery]);

  const playStation = useCallback(
    (station) => {
      const audio = audioRef.current;
      if (!audio) return;
      setLoadingStation(true);
      setErrorStatus("");

      if (current?.stationuuid === station.stationuuid && isPlaying) {
        audio.pause();
        setIsPlaying(false);
        setLoadingStation(false);
        return;
      }

      if (hlsRef.current) {
        hlsRef.current.destroy();
        hlsRef.current = null;
      }

      audio.pause();
      const url = station.url_resolved || station.url;

      if (url.includes(".m3u8") && Hls.isSupported()) {
        const hls = new Hls({ debug: false });
        hls.loadSource(url);
        hls.attachMedia(audio);
        hls.on(Hls.Events.MANIFEST_PARSED, () => {
          const p = audio.play();
          if (p !== undefined) {
            p.catch(() => {
              setLoadingStation(false);
              setErrorStatus("Offline stream");
            });
          }
        });
        hls.on(Hls.Events.ERROR, () => {
          setLoadingStation(false);
          setErrorStatus("HLS stream error");
        });
        hlsRef.current = hls;
      } else {
        audio.src = url;
        audio.load();
        const p = audio.play();
        if (p !== undefined) {
          p.catch(() => {
            setLoadingStation(false);
            setErrorStatus("Offline stream");
          });
        }
      }

      setCurrent(station);
    },
    [current, isPlaying]
  );

  const togglePlayPause = useCallback(() => {
    const audio = audioRef.current;
    if (!audio) return;
    if (isPlaying) {
      audio.pause();
      setIsPlaying(false);
    } else {
      audio.play().catch(() => setErrorStatus("Offline stream"));
    }
  }, [isPlaying]);

  const toggleFav = useCallback((station, e) => {
    e?.stopPropagation();
    setFavorites((prev) => {
      const exists = prev.some((s) => s.stationuuid === station.stationuuid);
      const next = exists ? prev.filter((s) => s.stationuuid !== station.stationuuid) : [station, ...prev];
      localStorage.setItem("tuner_favs", JSON.stringify(next));
      return next;
    });
  }, []);

  const favIds = useMemo(() => new Set(favorites.map((f) => f.stationuuid)), [favorites]);

  const startVoiceSearch = useCallback(() => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) return;
    const recognition = new SpeechRecognition();
    recognition.lang = "en-US";
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;

    recognition.onstart = () => setListening(true);
    recognition.onresult = (event) => setQuery(event.results[0][0].transcript);
    recognition.onerror = () => setListening(false);
    recognition.onend = () => setListening(false);
    recognition.start();
  }, []);

  let displayList = tab === "favorites" ? favorites : stations;
  if (query && tab === "favorites") {
    const q = query.toLowerCase();
    displayList = displayList.filter(
      (s) => s.name.toLowerCase().includes(q) || (s.tags || "").toLowerCase().includes(q)
    );
  }

  const pageTitle =
    tab === "favorites"
      ? "Library"
      : tab === "nearby"
      ? `Nearby (${userCountry || "Local"})`
      : tab === "search" || query
      ? "Search results"
      : "Discover";

  const mainBottomPadding = current ? (isDesktop ? 96 : 148) : isDesktop ? 32 : 84;

  return (
    <div style={{ display: "flex", height: "100dvh", width: "100vw", background: "var(--bg-base)", overflow: "hidden" }}>
      {/* ── FULLSCREEN PLAYER OVERLAY ────────────────────────────────────────── */}
      {isPlayerOpen && current && (
        <div className="player-overlay-container">
            <div className="player-main">
              <div style={{ position: "absolute", top: 20, left: 20, zIndex: 10 }}>
                <button
                  type="button"
                  onClick={() => setPlayerOpen(false)}
                  aria-label="Minimize player"
                  style={{
                    background: "var(--bg-surface)",
                    border: "1px solid var(--hairline)",
                    borderRadius: 8,
                    cursor: "pointer",
                    color: "var(--text-secondary)",
                    padding: 8,
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                  }}
                >
                  <IconChevronDown size={20} />
                </button>
              </div>

              <button
                type="button"
                className="chat-toggle-btn"
                onClick={() => setPlayerSidebarOpen((v) => !v)}
                title="Toggle station panel"
                aria-label="Toggle station panel"
              >
                <IconPanel size={18} />
              </button>

              <div
                style={{
                  flex: 1,
                  display: "flex",
                  flexDirection: "column",
                  justifyContent: "center",
                  alignItems: "center",
                  width: "100%",
                  maxWidth: 400,
                  margin: "0 auto",
                  padding: "24px",
                }}
              >
                <div
                  style={{
                    width: "min(68vw, 280px)",
                    aspectRatio: "1 / 1",
                    background: "var(--bg-surface)",
                    borderRadius: 16,
                    overflow: "hidden",
                    marginBottom: 24,
                    border: "1px solid var(--hairline)",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                  }}
                >
                  {current.favicon ? (
                    <img src={current.favicon} alt={current.name} style={{ width: "100%", height: "100%", objectFit: "cover" }} />
                  ) : (
                    <span className="font-mono" style={{ fontSize: 40, color: "var(--text-muted)" }}>
                      {current.name.slice(0, 2).toUpperCase()}
                    </span>
                  )}
                </div>

                <div style={{ width: "100%", textAlign: "center", marginBottom: 20 }}>
                  <h1
                    style={{
                      fontSize: isDesktop ? 28 : 22,
                      fontWeight: 500,
                      color: "var(--text-primary)",
                      marginBottom: 8,
                      overflow: "hidden",
                      textOverflow: "ellipsis",
                      whiteSpace: "nowrap",
                    }}
                  >
                    {current.name}
                  </h1>
                  <div style={{ display: "inline-flex", alignItems: "center", gap: 8, fontSize: 13, color: "var(--text-secondary)" }}>
                    {isPlaying && (
                      <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--accent-primary)" }} />
                    )}
                    <span>{loadingStation ? "Buffering" : isPlaying ? "Live" : "Paused"}</span>
                    <span style={{ color: "var(--text-muted)" }}>·</span>
                    <span className="font-mono tabular-nums">{formatDuration(sessionDuration)}</span>
                    <span style={{ color: "var(--text-muted)" }}>·</span>
                    <span className="font-mono">{current.countrycode || "INTL"}</span>
                  </div>
                </div>

                {/* Progress Bar (60s cycle indicator) */}
                <div style={{ width: "100%", marginBottom: 24 }}>
                  <div style={{ height: 3, background: "var(--bg-raised)", borderRadius: 2, overflow: "hidden" }}>
                    <div
                      style={{
                        height: "100%",
                        background: "var(--accent-primary)",
                        width: `${(sessionDuration % 60) * (100 / 60)}%`,
                        transition: "width 1s linear",
                      }}
                    />
                  </div>
                </div>

                {/* Controls */}
                <div style={{ display: "flex", justifyContent: "center", gap: 24, alignItems: "center" }}>
                  <button
                    type="button"
                    className={`heart-btn ${favIds.has(current.stationuuid) ? "active" : ""}`}
                    onClick={(e) => toggleFav(current, e)}
                    aria-label="Toggle favorite"
                  >
                    <IconHeart filled={favIds.has(current.stationuuid)} size={20} />
                  </button>
                  <button
                    type="button"
                    onClick={togglePlayPause}
                    className="btn-primary"
                    aria-label={isPlaying ? "Pause" : "Play"}
                    style={{
                      width: 56,
                      height: 56,
                      borderRadius: "50%",
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                    }}
                  >
                    {loadingStation ? (
                      <div className="spinner" style={{ borderTopColor: "var(--bg-deepest)" }} />
                    ) : isPlaying ? (
                      <IconPause size={20} />
                    ) : (
                      <IconPlay size={20} />
                    )}
                  </button>
                  <button
                    type="button"
                    onClick={() => setMuted((m) => !m)}
                    aria-label={muted ? "Unmute" : "Mute"}
                    style={{
                      background: "transparent",
                      border: "none",
                      cursor: "pointer",
                      color: "var(--text-secondary)",
                      padding: 6,
                      display: "flex",
                    }}
                  >
                    <IconVolume level={volume} muted={muted} size={20} />
                  </button>
                </div>
              </div>
            </div>

            {isPlayerSidebarOpen && (
              <div className="player-sidebar">
                <div style={{ padding: 20, display: "flex", flexDirection: "column", gap: 16 }}>
                  <div style={{ borderBottom: "1px solid var(--hairline)", paddingBottom: 12 }}>
                    <h3 style={{ fontSize: 15, fontWeight: 500, color: "var(--text-primary)" }}>Station details</h3>
                  </div>

                  <div style={{ background: "var(--bg-surface)", border: "1px solid var(--hairline)", borderRadius: 12, padding: 16 }}>
                    <p style={{ fontSize: 13, color: "var(--text-secondary)", lineHeight: 1.5, marginBottom: 12 }}>
                      Broadcasting from {current.country || "International"}.
                    </p>
                    <div style={{ display: "flex", gap: 16, fontSize: 12, color: "var(--text-muted)" }} className="font-mono tabular-nums">
                      <span>{current.codec || "MP3"}</span>
                      <span>{current.bitrate || 128} kbps</span>
                    </div>
                  </div>

                  <p style={{ fontSize: 13, fontWeight: 500, color: "var(--text-secondary)", marginTop: 4 }}>Up next</p>

                  <div style={{ display: "flex", flexDirection: "column", gap: 4 }}>
                    {displayList
                      .filter((s) => s.stationuuid !== current.stationuuid)
                      .slice(0, 15)
                      .map((s) => (
                        <div
                          key={s.stationuuid}
                          role="button"
                          tabIndex={0}
                          onClick={() => playStation(s)}
                          onKeyDown={(e) => {
                            if (e.key === "Enter" || e.key === " ") {
                              e.preventDefault();
                              playStation(s);
                            }
                          }}
                          style={{
                            display: "flex",
                            alignItems: "center",
                            gap: 12,
                            padding: 8,
                            borderRadius: 8,
                            cursor: "pointer",
                            transition: "background-color 150ms var(--ease-out)",
                          }}
                          onMouseEnter={(e) => (e.currentTarget.style.background = "var(--bg-surface)")}
                          onMouseLeave={(e) => (e.currentTarget.style.background = "transparent")}
                        >
                          <StationLogo src={s.favicon} name={s.name} size={40} />
                          <div style={{ flex: 1, minWidth: 0 }}>
                            <p style={{ fontSize: 14, fontWeight: 500, color: "var(--text-primary)", whiteSpace: "nowrap", textOverflow: "ellipsis", overflow: "hidden" }}>
                              {s.name}
                            </p>
                            <p style={{ fontSize: 12, color: "var(--text-muted)" }}>
                              {s.tags?.split(",")[0]?.trim() || "Radio"}
                            </p>
                          </div>
                          <button
                            type="button"
                            className={`heart-btn ${favIds.has(s.stationuuid) ? "active" : ""}`}
                            onClick={(e) => toggleFav(s, e)}
                            aria-label="Toggle favorite"
                          >
                            <IconHeart filled={favIds.has(s.stationuuid)} size={16} />
                          </button>
                        </div>
                      ))}
                  </div>
                </div>
              </div>
            )}
        </div>
      )}

      {/* ── ABOUT MODAL ──────────────────────────────────────────────────────── */}
      {showAbout && (
        <div
          style={{
            position: "fixed",
            inset: 0,
            background: "rgba(15, 15, 16, 0.78)",
            zIndex: 9999,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            padding: 20,
          }}
          onClick={() => setShowAbout(false)}
        >
          <div
            style={{
              background: "var(--bg-surface)",
              border: "1px solid var(--hairline-strong)",
              borderRadius: 16,
              padding: 24,
              maxWidth: 440,
              width: "100%",
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <h2 style={{ fontSize: 20, fontWeight: 500, marginBottom: 12, color: "var(--text-primary)" }}>
              Tuner architecture
            </h2>
            <p style={{ color: "var(--text-secondary)", fontSize: 14, lineHeight: 1.55, marginBottom: 16 }}>
              Tuner aggregates 40,000+ public AM, FM, and internet radio streams via the Radio-Browser directory, playing directly from source broadcasters over native audio and HLS.
            </p>
            <div
              style={{
                background: "var(--bg-deepest)",
                border: "1px solid var(--hairline)",
                padding: 12,
                borderRadius: 8,
                marginBottom: 20,
              }}
            >
              <p style={{ color: "var(--text-secondary)", fontSize: 13, lineHeight: 1.5 }}>
                Tuner does not host or own broadcast streams. Availability depends on each station&apos;s public server.
              </p>
            </div>
            <button
              type="button"
              onClick={() => setShowAbout(false)}
              className="btn-primary"
              style={{ width: "100%", height: 40, fontSize: 14 }}
            >
              Close
            </button>
          </div>
        </div>
      )}

      {/* ── DESKTOP SIDEBAR ──────────────────────────────────────────────────── */}
      <aside
        className="desktop-sidebar"
        style={{
          width: "var(--sidebar-width)",
          background: "var(--bg-deepest)",
          borderRight: "1px solid var(--hairline)",
          display: "flex",
          flexDirection: "column",
          padding: "20px 12px",
          zIndex: 10,
          flexShrink: 0,
          height: "100dvh",
          overflowY: "auto",
        }}
      >
        <div style={{ display: "flex", alignItems: "center", gap: 10, padding: "0 12px", marginBottom: 24 }}>
          <img src="/logo.svg" alt="Tuner" style={{ height: 28, width: "auto", objectFit: "contain" }} />
        </div>

        <nav aria-label="Primary" style={{ display: "flex", flexDirection: "column", gap: 2 }}>
          <p style={{ fontSize: 12, fontWeight: 400, color: "var(--text-muted)", padding: "0 12px", marginBottom: 8 }}>
            Browse
          </p>
          {[
            { id: "discover", icon: <IconCompass />, label: "Discover" },
            { id: "nearby", icon: <IconMapPin />, label: "Nearby" },
            { id: "favorites", icon: <IconLibrary />, label: "Library" },
          ].map((t) => {
            const active = tab === t.id && !query;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => {
                  setTab(t.id);
                  setQuery("");
                }}
                className={`sidebar-link ${active ? "active" : ""}`}
              >
                <span style={{ width: 18, display: "inline-flex", justifyContent: "center", color: active ? "var(--accent-primary)" : "var(--text-muted)" }}>
                  {t.icon}
                </span>
                <span>{t.label}</span>
              </button>
            );
          })}
        </nav>

        {((tab === "discover" && !query) || tab === "search") && (
          <div style={{ display: "flex", flexDirection: "column", gap: 2, marginTop: 24 }}>
            <p style={{ fontSize: 12, fontWeight: 400, color: "var(--text-muted)", padding: "0 12px", marginBottom: 8 }}>
              Genres
            </p>
            {GENRES.map((g) => {
              const active = genre === g.tag && tab === "discover" && !query;
              return (
                <button
                  key={g.tag}
                  type="button"
                  onClick={() => {
                    setGenre(g.tag);
                    setTab("discover");
                    setQuery("");
                  }}
                  className={`sidebar-link ${active ? "active" : ""}`}
                >
                  <span
                    style={{
                      width: 6,
                      height: 6,
                      borderRadius: "50%",
                      marginLeft: 6,
                      marginRight: 6,
                      background: active ? "var(--accent-primary)" : "transparent",
                    }}
                  />
                  <span>{g.label}</span>
                </button>
              );
            })}
          </div>
        )}

        <div style={{ marginTop: "auto", paddingTop: 16, paddingLeft: 12, paddingRight: 12, borderTop: "1px solid var(--hairline)" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: 12, color: "var(--text-muted)" }}>
            <span>© 2026 Tuner</span>
            <button
              type="button"
              onClick={() => setShowAbout(true)}
              style={{ background: "none", border: "none", color: "var(--text-secondary)", fontSize: 12, cursor: "pointer" }}
            >
              About
            </button>
          </div>
        </div>
      </aside>

      {/* ── MAIN CONTENT ─────────────────────────────────────────────────────── */}
      <main
        style={{
          flex: 1,
          background: "var(--bg-base)",
          paddingBottom: mainBottomPadding,
          position: "relative",
          overflowY: "auto",
          overflowX: "hidden",
        }}
      >
        <header
          className="header-bar"
          style={{
            position: "sticky",
            top: 0,
            zIndex: 5,
            padding: "12px 32px",
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            flexWrap: "wrap",
            gap: 12,
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
            {!isDesktop && (
              <img src="/favicon.svg" alt="Tuner" style={{ width: 24, height: 24 }} />
            )}
            <div>
              <h2 style={{ fontSize: 20, fontWeight: 500, color: "var(--text-primary)", lineHeight: 1.2 }}>
                {pageTitle}
              </h2>
              <p className="font-mono tabular-nums" style={{ fontSize: 12, color: "var(--text-muted)" }}>
                {isTypingSearch ? "Searching" : `${displayList.length} stations`}
              </p>
            </div>
          </div>

          <div
            style={{
              display: "flex",
              alignItems: "center",
              background: "var(--bg-surface)",
              border: "1px solid var(--hairline)",
              borderRadius: 8,
              height: 36,
              padding: "0 12px",
              width: isDesktop ? 280 : "100%",
              gap: 8,
            }}
          >
            <span style={{ color: "var(--text-muted)", display: "flex" }}>
              <IconSearch size={16} />
            </span>
            <input
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search stations"
              aria-label="Search stations"
              style={{
                background: "transparent",
                border: "none",
                color: "var(--text-primary)",
                width: "100%",
                outline: "none",
                fontSize: 14,
              }}
            />
            <button
              type="button"
              onClick={startVoiceSearch}
              aria-label="Voice search"
              style={{
                background: "transparent",
                border: "none",
                display: "flex",
                alignItems: "center",
                padding: 4,
                cursor: "pointer",
                color: listening ? "var(--accent-primary)" : "var(--text-muted)",
              }}
            >
              <IconMic size={16} />
            </button>
          </div>
        </header>

        <div className="main-content-pad" style={{ padding: "24px 32px", maxWidth: 1440, margin: "0 auto" }}>
          {/* Mobile genre strip */}
          {((tab === "discover" && !query) || tab === "search") && (
            <div className="mobile-genre-strip">
              {GENRES.map((g) => {
                const active = genre === g.tag && tab === "discover" && !query;
                return (
                  <button
                    key={g.tag}
                    type="button"
                    onClick={() => {
                      setGenre(g.tag);
                      setTab("discover");
                      setQuery("");
                    }}
                    style={{
                      height: 32,
                      padding: "0 12px",
                      borderRadius: 8,
                      border: active ? "1px solid rgba(236, 72, 153, 0.45)" : "1px solid var(--hairline)",
                      background: active ? "var(--bg-raised)" : "var(--bg-surface)",
                      color: active ? "var(--text-primary)" : "var(--text-secondary)",
                      fontSize: 13,
                      fontWeight: active ? 500 : 400,
                      whiteSpace: "nowrap",
                      cursor: "pointer",
                      flexShrink: 0,
                    }}
                  >
                    {g.label}
                  </button>
                );
              })}
            </div>
          )}

          {tab === "discover" && !query && (
            <HeroBanner
              onBrowse={() => gridRef.current?.scrollIntoView({ behavior: "smooth" })}
              onAbout={() => setShowAbout(true)}
            />
          )}

          {tab === "discover" && !query && (
            <section style={{ marginBottom: 32 }}>
              <h3 style={{ fontSize: 13, fontWeight: 500, marginBottom: 12, color: "var(--text-secondary)" }}>
                Networks
              </h3>
              <div style={{ display: "flex", gap: 8, overflowX: "auto", paddingBottom: 4 }}>
                {NETWORKS.map((net) => (
                  <button
                    key={net.tag}
                    type="button"
                    onClick={() => setQuery(net.term)}
                    className="btn-secondary"
                    style={{
                      height: 36,
                      padding: "0 16px",
                      fontSize: 13,
                      flexShrink: 0,
                      display: "inline-flex",
                      alignItems: "center",
                      gap: 8,
                    }}
                  >
                    <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--text-muted)" }} />
                    <span>{net.label}</span>
                  </button>
                ))}
              </div>
            </section>
          )}

          {/* Station Grid */}
          <div
            ref={gridRef}
            style={{
              display: "grid",
              gridTemplateColumns: "repeat(auto-fill, minmax(210px, 1fr))",
              gap: 16,
            }}
          >
            {loading || isTypingSearch ? (
              Array.from({ length: 12 }).map((_, i) => <SkeletonCard key={`sk-${i}`} />)
            ) : displayList.length === 0 ? (
              <div style={{ gridColumn: "1 / -1", textAlign: "center", color: "var(--text-secondary)", padding: "64px 16px" }}>
                <div style={{ display: "inline-flex", padding: 12, borderRadius: 12, background: "var(--bg-surface)", border: "1px solid var(--hairline)", marginBottom: 16, color: "var(--text-muted)" }}>
                  <IconRadio size={24} />
                </div>
                <h3 style={{ fontSize: 16, fontWeight: 500, color: "var(--text-primary)", marginBottom: 4 }}>
                  No stations found
                </h3>
                <p style={{ fontSize: 13, color: "var(--text-muted)" }}>
                  Try a different search term or genre.
                </p>
              </div>
            ) : (
              displayList.map((s) => (
                <StationCard
                  key={s.stationuuid}
                  station={s}
                  isPlaying={current?.stationuuid === s.stationuuid && isPlaying}
                  isFav={favIds.has(s.stationuuid)}
                  onPlay={playStation}
                  onFav={toggleFav}
                />
              ))
            )}
          </div>
        </div>
      </main>

      {/* ── MINI PLAYER BAR ──────────────────────────────────────────────────── */}
      {current && (
        <div
          className="player-bar"
          style={{
            position: "fixed",
            bottom: 0,
            left: isDesktop ? "var(--sidebar-width)" : 0,
            right: 0,
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            gap: 16,
            zIndex: 100,
          }}
        >
          {/* Thin progress indicator */}
          <div style={{ position: "absolute", top: 0, left: 0, right: 0, height: 2, background: "transparent" }}>
            <div
              style={{
                height: "100%",
                background: "var(--accent-primary)",
                width: `${(sessionDuration % 60) * (100 / 60)}%`,
                transition: "width 1s linear",
              }}
            />
          </div>

          {/* Track Info */}
          <div
            role="button"
            tabIndex={0}
            onClick={() => setPlayerOpen(true)}
            onKeyDown={(e) => {
              if (e.key === "Enter" || e.key === " ") {
                e.preventDefault();
                setPlayerOpen(true);
              }
            }}
            style={{ display: "flex", alignItems: "center", gap: 12, flex: 1, minWidth: 0, cursor: "pointer" }}
          >
            <StationLogo src={current.favicon} name={current.name} size={44} isPlaying={isPlaying} />
            <div style={{ minWidth: 0 }}>
              <div
                style={{
                  fontSize: 14,
                  fontWeight: 500,
                  color: "var(--text-primary)",
                  overflow: "hidden",
                  textOverflow: "ellipsis",
                  whiteSpace: "nowrap",
                }}
              >
                {current.name}
              </div>
              <div style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 12, color: "var(--text-muted)" }}>
                {isPlaying && !loadingStation && (
                  <span style={{ display: "inline-flex", alignItems: "center", gap: 6, color: "var(--accent-primary)", fontWeight: 500 }}>
                    <span style={{ width: 6, height: 6, borderRadius: "50%", background: "var(--accent-primary)" }} />
                    Live
                  </span>
                )}
                {loadingStation && <span>Buffering</span>}
                {errorStatus && <span style={{ color: "var(--negative)" }}>{errorStatus}</span>}
                {!loadingStation && !errorStatus && (
                  <span className="font-mono tabular-nums">{formatDuration(sessionDuration)}</span>
                )}
              </div>
            </div>
          </div>

          {/* Controls */}
          <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
            <button
              type="button"
              className={`heart-btn ${favIds.has(current.stationuuid) ? "active" : ""}`}
              onClick={(e) => toggleFav(current, e)}
              aria-label="Toggle favorite"
            >
              <IconHeart filled={favIds.has(current.stationuuid)} size={18} />
            </button>
            <button
              type="button"
              onClick={togglePlayPause}
              className="btn-primary"
              aria-label={isPlaying ? "Pause" : "Play"}
              style={{
                width: 40,
                height: 40,
                borderRadius: "50%",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
              }}
            >
              {loadingStation ? (
                <div className="spinner" style={{ width: 16, height: 16, borderTopColor: "var(--bg-deepest)" }} />
              ) : isPlaying ? (
                <IconPause size={18} />
              ) : (
                <IconPlay size={18} />
              )}
            </button>
          </div>

          {/* Volume (Desktop) */}
          <div className="player-volume-controls" style={{ display: "flex", alignItems: "center", gap: 10, flex: "0 0 180px", justifyContent: "flex-end" }}>
            {isPlaying && !loadingStation && <EqBars />}
            <button
              type="button"
              onClick={() => setMuted((m) => !m)}
              aria-label={muted ? "Unmute" : "Mute"}
              style={{ color: "var(--text-secondary)", display: "flex", alignItems: "center", background: "transparent", border: "none", cursor: "pointer" }}
            >
              <IconVolume level={volume} muted={muted} size={18} />
            </button>
            <input
              type="range"
              min="0"
              max="1"
              step="0.01"
              aria-label="Volume"
              value={muted ? 0 : volume}
              onChange={(e) => {
                setVolume(parseFloat(e.target.value));
                if (muted) setMuted(false);
              }}
              style={{ width: 88 }}
            />
          </div>
        </div>
      )}

      {/* ── MOBILE BOTTOM NAV ────────────────────────────────────────────────── */}
      <nav className="mobile-nav" aria-label="Mobile navigation">
        {[
          { id: "discover", icon: <IconCompass />, label: "Discover" },
          { id: "nearby", icon: <IconMapPin />, label: "Nearby" },
          { id: "favorites", icon: <IconLibrary />, label: "Library" },
        ].map((t) => {
          const active = tab === t.id && !query;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => {
                setTab(t.id);
                setQuery("");
              }}
              style={{
                background: "transparent",
                border: "none",
                color: active ? "var(--text-primary)" : "var(--text-muted)",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                gap: 4,
                fontSize: 11,
                fontWeight: active ? 500 : 400,
                cursor: "pointer",
                padding: "6px 16px",
              }}
            >
              <span style={{ color: active ? "var(--accent-primary)" : "currentColor", display: "flex" }}>{t.icon}</span>
              <span>{t.label}</span>
            </button>
          );
        })}
      </nav>
    </div>
  );
}
