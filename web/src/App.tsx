import {
  useCallback,
  useEffect,
  useLayoutEffect,
  useMemo,
  useRef,
  useState,
  type CSSProperties,
} from "react";
import clickUrl from "./assets/click.mp3";
import key1u from "./assets/front-1u.webp";
import key125u from "./assets/front-1_25u.webp";
import key15u from "./assets/front-1_5u.webp";
import key175u from "./assets/front-1_75u.webp";
import key2u from "./assets/front-2u.webp";
import key225u from "./assets/front-2_25u.webp";
import key375u from "./assets/front-3_75u.webp";
import key4u from "./assets/front-4u.webp";
import key625u from "./assets/front-6_25u.webp";
import {
  getTvLayout,
  QUICK_CHIPS,
  type KeyKind,
  type Lang,
  type Layer,
  type TvKeySpec,
} from "./layouts";

const SPRITES: Record<KeyKind, string> = {
  "1u": key1u,
  "1_25u": key125u,
  "1_5u": key15u,
  "1_75u": key175u,
  "2u": key2u,
  "2_25u": key225u,
  "3_75u": key375u,
  "4u": key4u,
  "6_25u": key625u,
};

const ROW_PITCH = 0.91355;
const KEY_HEIGHT = 1.0389;
const DECK_PAD_X = 0.56;
const DECK_PAD_Y = 0.74;

type PlacedKey = TvKeySpec & {
  x: number;
  y: number;
  cx: number;
  rowIdx: number;
  colIdx: number;
};

type ShiftMode = "off" | "once" | "locked";
type FocusArea = "keys" | "chips";
type DpadDir = "up" | "down" | "left" | "right";
type EditorState = { text: string; caret: number };

const REPEATABLE = new Set(["backspace", "cursor_left", "cursor_right"]);

function formatTvClock(d: Date): string {
  const hh = String(d.getHours()).padStart(2, "0");
  const mm = String(d.getMinutes()).padStart(2, "0");
  return `${hh}:${mm}`;
}

export function App() {
  const [lang, setLang] = useState<Lang>("en");
  const [layer, setLayer] = useState<Layer>("alpha");
  const [shiftMode, setShiftMode] = useState<ShiftMode>("off");
  const [showRemote, setShowRemote] = useState(true);
  const [fullscreenTv, setFullscreenTv] = useState(false);

  const [editor, setEditor] = useState<EditorState>({ text: "", caret: 0 });
  const [submittedQuery, setSubmittedQuery] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);
  const [clock, setClock] = useState(() => formatTvClock(new Date()));

  // TV D-Pad Focus State
  const [focusArea, setFocusArea] = useState<FocusArea>("keys");
  const [focusRow, setFocusRow] = useState(2);
  const [focusCol, setFocusCol] = useState(4);
  const [focusChipIdx, setFocusChipIdx] = useState(0);
  const preferredXRef = useRef(4.5);

  // Visual press & Remote LED pulse state
  const [pressedIds, setPressedIds] = useState<Set<string>>(() => new Set());
  const [remoteLedOn, setRemoteLedOn] = useState(false);
  const ledTimerRef = useRef<number | null>(null);
  const toastTimerRef = useRef<number | null>(null);
  const flashTimersRef = useRef<Map<string, number>>(new Map());
  const lastShiftTapRef = useRef(0);

  // Active pointers & repeat timers for direct mouse/touch
  const activePointersRef = useRef<Map<number, string>>(new Map());
  const repeatTimersRef = useRef<Map<string, { delay: number; interval?: number }>>(new Map());

  // 6-channel pooled mechanical switch audio
  const audioPoolRef = useRef<HTMLAudioElement[]>([]);
  const audioIdxRef = useRef(0);

  // Layout measurement
  const dockRef = useRef<HTMLDivElement | null>(null);
  const [dockBox, setDockBox] = useState({ w: 860, h: 310 });

  useEffect(() => {
    const pool: HTMLAudioElement[] = [];
    for (let i = 0; i < 6; i++) {
      const a = new Audio(clickUrl);
      a.preload = "auto";
      a.volume = 0.72;
      pool.push(a);
    }
    audioPoolRef.current = pool;
  }, []);

  useEffect(() => {
    const id = window.setInterval(() => setClock(formatTvClock(new Date())), 30_000);
    return () => window.clearInterval(id);
  }, []);

  const playClick = useCallback((vol = 0.72) => {
    const pool = audioPoolRef.current;
    if (!pool.length) return;
    const a = pool[audioIdxRef.current % pool.length];
    audioIdxRef.current += 1;
    try {
      a.volume = vol;
      a.currentTime = 0;
      void a.play();
    } catch {
      // Ignore autoplay restrictions before first user gesture
    }
  }, []);

  const pulseRemoteLed = useCallback(() => {
    setRemoteLedOn(true);
    if (ledTimerRef.current) window.clearTimeout(ledTimerRef.current);
    ledTimerRef.current = window.setTimeout(() => setRemoteLedOn(false), 180);
  }, []);

  const flashKeyPress = useCallback((keyId: string, ms = 140) => {
    const prev = flashTimersRef.current.get(keyId);
    if (prev) window.clearTimeout(prev);

    setPressedIds((s) => {
      const n = new Set(s);
      n.add(keyId);
      return n;
    });

    const t = window.setTimeout(() => {
      flashTimersRef.current.delete(keyId);
      setPressedIds((s) => {
        if (!s.has(keyId)) return s;
        const n = new Set(s);
        n.delete(keyId);
        return n;
      });
    }, ms);
    flashTimersRef.current.set(keyId, t);
  }, []);

  const layout = useMemo(() => getTvLayout(lang, layer), [lang, layer]);
  const chips = QUICK_CHIPS[lang];

  // Flatten rows with exact (x, y, cx) coordinates
  const { placedRows, flatPlaced, byCode, byChar } = useMemo(() => {
    const rows: PlacedKey[][] = [];
    const flat: PlacedKey[] = [];
    const codeMap = new Map<string, PlacedKey>();
    const charMap = new Map<string, PlacedKey>();

    layout.rows.forEach((row, r) => {
      let x = 0;
      const pRow: PlacedKey[] = [];
      row.keys.forEach((spec, c) => {
        const pk: PlacedKey = {
          ...spec,
          x,
          y: r * ROW_PITCH,
          cx: x + spec.w / 2,
          rowIdx: r,
          colIdx: c,
        };
        pRow.push(pk);
        flat.push(pk);
        if (spec.code && !codeMap.has(spec.code)) codeMap.set(spec.code, pk);
        if (spec.char && !charMap.has(spec.char.toLowerCase())) {
          charMap.set(spec.char.toLowerCase(), pk);
        }
        x += spec.w;
      });
      rows.push(pRow);
    });

    return { placedRows: rows, flatPlaced: flat, byCode: codeMap, byChar: charMap };
  }, [layout]);

  // Clear any held pointer press state whenever layout switches (prevents stuck keys on layer unmount)
  useEffect(() => {
    activePointersRef.current.clear();
    repeatTimersRef.current.forEach((_, id) => {
      const entry = repeatTimersRef.current.get(id);
      if (entry) {
        window.clearTimeout(entry.delay);
        if (entry.interval !== undefined) window.clearInterval(entry.interval);
      }
    });
    repeatTimersRef.current.clear();
    setPressedIds(new Set());
  }, [lang, layer]);

  // Clamp focus indices safely whenever language or layer changes
  useEffect(() => {
    setFocusRow((r) => Math.min(r, placedRows.length - 1));
    setFocusCol((c) => {
      const row = placedRows[Math.min(focusRow, placedRows.length - 1)];
      return row ? Math.min(c, row.length - 1) : 0;
    });
    setFocusChipIdx((idx) => Math.min(idx, chips.length - 1));
  }, [placedRows, chips.length, focusRow]);

  // Measure keyboard dock to fit 10-foot 3D deck crisply inside TV screen
  useLayoutEffect(() => {
    const measure = () => {
      if (!dockRef.current) return;
      const rect = dockRef.current.getBoundingClientRect();
      if (rect.width > 60 && rect.height > 60) {
        setDockBox({ w: rect.width, h: rect.height });
      }
    };
    measure();
    const ro = new ResizeObserver(measure);
    if (dockRef.current) ro.observe(dockRef.current);
    window.addEventListener("resize", measure);
    return () => {
      ro.disconnect();
      window.removeEventListener("resize", measure);
    };
  }, [showRemote, fullscreenTv]);

  const rowCount = layout.rows.length;
  const totalWidthEm = layout.cols + DECK_PAD_X;
  const totalHeightEm = (rowCount - 1) * ROW_PITCH + KEY_HEIGHT + DECK_PAD_Y;

  const pxPerEm = Math.max(
    18,
    Math.min((dockBox.w - 8) / totalWidthEm, (dockBox.h - 10) / totalHeightEm),
  );

  // Refs for stable closures in keyboard/D-Pad handlers
  const shiftModeRef = useRef(shiftMode);
  shiftModeRef.current = shiftMode;

  const insertString = useCallback((str: string) => {
    setEditor((prev) => ({
      text: prev.text.slice(0, prev.caret) + str + prev.text.slice(prev.caret),
      caret: prev.caret + str.length,
    }));
  }, []);

  const triggerSearchSubmit = useCallback((text: string) => {
    const trimmed = text.trim();
    const msg = trimmed || (lang === "fa" ? "عبارتی وارد نشده است" : "Empty query");
    setSubmittedQuery(msg);
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setSubmittedQuery(null), 3600);
  }, [lang]);

  const editorRef = useRef(editor);
  editorRef.current = editor;

  const executeKey = useCallback(
    (spec: TvKeySpec, charOverride?: string) => {
      const action = spec.action;

      if (action === "shift") {
        const now = Date.now();
        setShiftMode((prev) => {
          if (prev === "off") {
            lastShiftTapRef.current = now;
            return "once";
          }
          if (prev === "once") {
            if (now - lastShiftTapRef.current < 420) return "locked";
            return "off";
          }
          return "off";
        });
        return;
      }

      if (action === "lang") {
        setLang((l) => (l === "en" ? "fa" : "en"));
        setLayer("alpha");
        setShiftMode("off");
        return;
      }

      if (action === "layer_sym") {
        setLayer("sym");
        setShiftMode("off");
        return;
      }

      if (action === "layer_alpha") {
        setLayer("alpha");
        setShiftMode("off");
        return;
      }

      if (action === "clear") {
        setEditor({ text: "", caret: 0 });
        setSubmittedQuery(null);
        return;
      }

      if (action === "search") {
        triggerSearchSubmit(editorRef.current.text);
        return;
      }

      if (action === "backspace") {
        setEditor((prev) => {
          if (prev.caret === 0) return prev;
          return {
            text: prev.text.slice(0, prev.caret - 1) + prev.text.slice(prev.caret),
            caret: prev.caret - 1,
          };
        });
        return;
      }

      if (action === "cursor_left") {
        setEditor((prev) => ({ ...prev, caret: Math.max(0, prev.caret - 1) }));
        return;
      }

      if (action === "cursor_right") {
        setEditor((prev) => ({
          ...prev,
          caret: Math.min(prev.text.length, prev.caret + 1),
        }));
        return;
      }

      if (action === "space") {
        insertString(" ");
        return;
      }

      if (action === "zwnj") {
        insertString("\u200C");
        return;
      }

      const shifted = shiftModeRef.current !== "off";
      const out = charOverride ?? (shifted ? spec.shiftChar ?? spec.char : spec.char);
      if (out) {
        insertString(out);
        if (shiftModeRef.current === "once") setShiftMode("off");
      }
    },
    [insertString, triggerSearchSubmit],
  );

  // Spatial Android TV D-Pad Navigation
  const findClosestCol = useCallback((row: PlacedKey[], targetX: number) => {
    let bestIdx = 0;
    let bestDist = Infinity;
    row.forEach((pk, idx) => {
      // Prefer keys whose horizontal span contains targetX, otherwise nearest center
      const inside = targetX >= pk.x && targetX <= pk.x + pk.w;
      const dist = inside ? Math.abs(pk.cx - targetX) * 0.25 : Math.abs(pk.cx - targetX);
      if (dist < bestDist) {
        bestDist = dist;
        bestIdx = idx;
      }
    });
    return bestIdx;
  }, []);

  const focusAreaRef = useRef(focusArea);
  focusAreaRef.current = focusArea;
  const focusRowRef = useRef(focusRow);
  focusRowRef.current = focusRow;
  const focusColRef = useRef(focusCol);
  focusColRef.current = focusCol;
  const focusChipIdxRef = useRef(focusChipIdx);
  focusChipIdxRef.current = focusChipIdx;

  const moveFocus = useCallback(
    (dir: DpadDir) => {
      pulseRemoteLed();
      playClick(0.24); // Soft crisp D-pad navigation tick

      const area = focusAreaRef.current;

      if (area === "chips") {
        const len = chips.length;
        const curIdx = focusChipIdxRef.current;
        if (dir === "left") {
          const next = (curIdx - 1 + len) % len;
          setFocusChipIdx(next);
          preferredXRef.current = ((next + 0.5) / len) * layout.cols;
        } else if (dir === "right") {
          const next = (curIdx + 1) % len;
          setFocusChipIdx(next);
          preferredXRef.current = ((next + 0.5) / len) * layout.cols;
        } else if (dir === "down") {
          const targetRow = 0;
          const col = findClosestCol(placedRows[targetRow], preferredXRef.current);
          setFocusArea("keys");
          setFocusRow(targetRow);
          setFocusCol(col);
        } else if (dir === "up") {
          const targetRow = placedRows.length - 1;
          const col = findClosestCol(placedRows[targetRow], preferredXRef.current);
          setFocusArea("keys");
          setFocusRow(targetRow);
          setFocusCol(col);
        }
        return;
      }

      // Currently inside 3D Mechanical Keyboard rows
      const curRow = Math.min(focusRowRef.current, placedRows.length - 1);
      const row = placedRows[curRow];
      const curCol = Math.min(focusColRef.current, row.length - 1);

      if (dir === "left") {
        const nextCol = (curCol - 1 + row.length) % row.length;
        setFocusCol(nextCol);
        preferredXRef.current = row[nextCol].cx;
      } else if (dir === "right") {
        const nextCol = (curCol + 1) % row.length;
        setFocusCol(nextCol);
        preferredXRef.current = row[nextCol].cx;
      } else if (dir === "up") {
        if (curRow === 0) {
          const chipIdx = Math.min(
            chips.length - 1,
            Math.max(0, Math.floor((preferredXRef.current / layout.cols) * chips.length)),
          );
          setFocusArea("chips");
          setFocusChipIdx(chipIdx);
        } else {
          const nextRow = curRow - 1;
          const nextCol = findClosestCol(placedRows[nextRow], preferredXRef.current);
          setFocusRow(nextRow);
          setFocusCol(nextCol);
        }
      } else if (dir === "down") {
        if (curRow === placedRows.length - 1) {
          const chipIdx = Math.min(
            chips.length - 1,
            Math.max(0, Math.floor((preferredXRef.current / layout.cols) * chips.length)),
          );
          setFocusArea("chips");
          setFocusChipIdx(chipIdx);
        } else {
          const nextRow = curRow + 1;
          const nextCol = findClosestCol(placedRows[nextRow], preferredXRef.current);
          setFocusRow(nextRow);
          setFocusCol(nextCol);
        }
      }
    },
    [chips.length, findClosestCol, layout.cols, placedRows, playClick, pulseRemoteLed],
  );

  // OK / Select button on Android TV Remote
  const pressFocused = useCallback(() => {
    pulseRemoteLed();
    playClick(0.8);

    if (focusAreaRef.current === "chips") {
      const chip = chips[focusChipIdxRef.current];
      if (chip) insertString(chip.insert);
      return;
    }

    const row = placedRows[Math.min(focusRowRef.current, placedRows.length - 1)];
    const pk = row?.[Math.min(focusColRef.current, row.length - 1)];
    if (!pk) return;
    flashKeyPress(pk.id, 150);
    executeKey(pk);
  }, [chips, executeKey, flashKeyPress, insertString, placedRows, playClick, pulseRemoteLed]);

  // Helper for TV Remote shortcut buttons (Back / Search / Lang / Sym / Clear)
  const triggerActionKey = useCallback(
    (action: TvKeySpec["action"]) => {
      pulseRemoteLed();
      playClick(0.75);
      const target = flatPlaced.find((k) => k.action === action);
      if (target) {
        flashKeyPress(target.id, 150);
        executeKey(target);
      }
    },
    [executeKey, flatPlaced, flashKeyPress, playClick, pulseRemoteLed],
  );

  // Direct mouse/touch repeat helpers
  const stopRepeat = useCallback((keyId: string) => {
    const entry = repeatTimersRef.current.get(keyId);
    if (!entry) return;
    window.clearTimeout(entry.delay);
    if (entry.interval !== undefined) window.clearInterval(entry.interval);
    repeatTimersRef.current.delete(keyId);
  }, []);

  const pressKeyDirect = useCallback(
    (pk: PlacedKey) => {
      setFocusArea("keys");
      setFocusRow(pk.rowIdx);
      setFocusCol(pk.colIdx);
      preferredXRef.current = pk.cx;

      setPressedIds((s) => {
        const n = new Set(s);
        n.add(pk.id);
        return n;
      });
      playClick(0.76);
      executeKey(pk);

      if (pk.action && REPEATABLE.has(pk.action)) {
        stopRepeat(pk.id);
        const delay = window.setTimeout(() => {
          const interval = window.setInterval(() => {
            playClick(0.5);
            executeKey(pk);
          }, 70);
          repeatTimersRef.current.set(pk.id, { delay, interval });
        }, 420);
        repeatTimersRef.current.set(pk.id, { delay });
      }
    },
    [executeKey, playClick, stopRepeat],
  );

  const releaseKeyDirect = useCallback(
    (keyId: string) => {
      stopRepeat(keyId);
      setPressedIds((s) => {
        if (!s.has(keyId)) return s;
        const n = new Set(s);
        n.delete(keyId);
        return n;
      });
    },
    [stopRepeat],
  );

  // Global Hardware Keyboard + Android TV Remote D-Pad Keydown Listener
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.metaKey || e.ctrlKey) return;

      // D-Pad navigation
      if (e.key === "ArrowUp") {
        e.preventDefault();
        moveFocus("up");
        return;
      }
      if (e.key === "ArrowDown") {
        e.preventDefault();
        moveFocus("down");
        return;
      }
      if (e.key === "ArrowLeft") {
        e.preventDefault();
        moveFocus("left");
        return;
      }
      if (e.key === "ArrowRight") {
        e.preventDefault();
        moveFocus("right");
        return;
      }

      // TV Remote OK / Select
      if (e.key === "Enter") {
        e.preventDefault();
        pressFocused();
        return;
      }

      // TV Remote Back -> Backspace
      if (e.key === "Escape" || e.key === "Backspace") {
        e.preventDefault();
        triggerActionKey("backspace");
        return;
      }

      // Tab or Alt+Shift -> Switch EN / FA
      if (e.key === "Tab" || (e.altKey && e.key === "Shift")) {
        e.preventDefault();
        triggerActionKey("lang");
        return;
      }

      // Direct physical / Bluetooth keyboard typing
      const match =
        byCode.get(e.code) ??
        (e.key.length === 1 ? byChar.get(e.key.toLowerCase()) : undefined);

      if (match) {
        e.preventDefault();
        setFocusArea("keys");
        setFocusRow(match.rowIdx);
        setFocusCol(match.colIdx);
        preferredXRef.current = match.cx;
        flashKeyPress(match.id, 130);
        playClick(0.74);
        const override = e.key.length === 1 && !match.action ? e.key : undefined;
        executeKey(match, override);
      }
    };

    const onBlur = () => {
      activePointersRef.current.clear();
      repeatTimersRef.current.forEach((_, id) => stopRepeat(id));
      setPressedIds(new Set());
    };

    window.addEventListener("keydown", onKeyDown);
    window.addEventListener("blur", onBlur);
    return () => {
      window.removeEventListener("keydown", onKeyDown);
      window.removeEventListener("blur", onBlur);
    };
  }, [byChar, byCode, executeKey, flashKeyPress, moveFocus, playClick, pressFocused, stopRepeat, triggerActionKey]);

  const handleCopy = async () => {
    if (!editor.text) return;
    try {
      await navigator.clipboard.writeText(editor.text);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1400);
    } catch {
      // Ignore clipboard failures in sandboxed iframe
    }
  };

  const shifted = shiftMode !== "off";
  const focusedKeyId =
    focusArea === "keys"
      ? placedRows[Math.min(focusRow, placedRows.length - 1)]?.[
          Math.min(focusCol, (placedRows[Math.min(focusRow, placedRows.length - 1)]?.length ?? 1) - 1)
        ]?.id
      : null;

  const before = editor.text.slice(0, editor.caret);
  const after = editor.text.slice(editor.caret);

  return (
    <div className={`tv-stage${fullscreenTv ? " tv-stage--fullscreen" : ""}`}>
      {/* Desktop Preview Toolbar */}
      {!fullscreenTv && (
        <div className="tv-toolbar" dir="rtl" role="toolbar" aria-label="Android TV Controls">
          <button
            type="button"
            className="tool-btn"
            data-active={lang === "en" ? "true" : "false"}
            onClick={() => {
              setLang("en");
              setLayer("alpha");
              setShiftMode("off");
            }}
          >
            <span>English (13u)</span>
          </button>
          <button
            type="button"
            className="tool-btn"
            data-active={lang === "fa" ? "true" : "false"}
            onClick={() => {
              setLang("fa");
              setLayer("alpha");
              setShiftMode("off");
            }}
          >
            <span>فارسی (14u)</span>
          </button>
          <span className="tool-divider" />
          <button
            type="button"
            className="tool-btn"
            data-active={showRemote ? "true" : "false"}
            onClick={() => setShowRemote((v) => !v)}
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
              <rect x="7" y="2" width="10" height="20" rx="4" />
              <circle cx="12" cy="9" r="2.2" />
              <line x1="12" y1="15" x2="12" y2="15.01" />
            </svg>
            <span>ریموت کنترل</span>
          </button>
          <button
            type="button"
            className="tool-btn"
            data-active="false"
            onClick={() => setFullscreenTv(true)}
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
              <path d="M8 3H5a2 2 0 0 0-2 2v3m18 0V5a2 2 0 0 0-2-2h-3m0 18h3a2 2 0 0 0 2-2v-3M3 16v3a2 2 0 0 0 2 2h3" />
            </svg>
            <span>تمام‌صفحه TV</span>
          </button>
        </div>
      )}

      {/* Main 16:9 Android TV + Optional Bluetooth Remote */}
      <div className="tv-workspace">
        <div className="tv-unit">
          <div className="tv-bezel">
            <div className="tv-screen">
              {/* Leanback Status Bar */}
              <div className="tv-os-bar">
                <div className="tv-brand">
                  <span className="tv-brand__dot" />
                  <span className="tv-brand__title">Android TV</span>
                  <span className="tv-badge">
                    {lang === "fa" ? "فارسی · ISIRI" : "English · US"}
                  </span>
                  <span className="tv-badge">D-Pad Remote</span>
                </div>

                <div className="tv-os-right">
                  {fullscreenTv && (
                    <button
                      type="button"
                      className="tv-mini-btn"
                      onClick={() => setFullscreenTv(false)}
                    >
                      خروج از تمام‌صفحه
                    </button>
                  )}
                  <svg className="tv-os-icon" viewBox="0 0 24 24" aria-label="Wi-Fi">
                    <path d="M5 12.55a11 11 0 0 1 14.08 0" />
                    <path d="M8.53 16.11a6 6 0 0 1 6.95 0" />
                    <line x1="12" y1="20" x2="12.01" y2="20" />
                  </svg>
                  <svg className="tv-os-icon" viewBox="0 0 24 24" aria-label="Bluetooth Remote">
                    <path d="m7 7 10 10-5 5V2l5 5L7 17" />
                  </svg>
                  <span>{clock}</span>
                </div>
              </div>

              {/* 10-Foot Search / Input Bar */}
              <div className="tv-search-bar" aria-live="polite">
                <svg className="tv-search-icon" viewBox="0 0 24 24" aria-hidden="true">
                  <circle cx="11" cy="11" r="7.5" />
                  <line x1="20" y1="20" x2="16.4" y2="16.4" />
                </svg>

                <div className="tv-input-display" dir="auto">
                  {editor.text.length === 0 ? (
                    <>
                      <span className="tv-placeholder">
                        {lang === "fa"
                          ? "جستجو در فیلم، سریال یا یوتیوب..."
                          : "Search movies, apps, YouTube..."}
                      </span>
                      <span className="tv-caret" />
                    </>
                  ) : (
                    <>
                      <span>{before}</span>
                      <span className="tv-caret" />
                      <span>{after}</span>
                    </>
                  )}
                </div>

                <div className="tv-bar-actions">
                  {editor.text.length > 0 && (
                    <>
                      <button type="button" className="tv-mini-btn" onClick={handleCopy}>
                        {copied ? "کپی شد" : "کپی"}
                      </button>
                      <button
                        type="button"
                        className="tv-mini-btn"
                        onClick={() => {
                          setEditor({ text: "", caret: 0 });
                          setSubmittedQuery(null);
                        }}
                      >
                        پاک
                      </button>
                    </>
                  )}
                </div>
              </div>

              {/* D-Pad Focusable Quick-Chips + Search Toast */}
              <div className="tv-chips-row">
                <div className="tv-chips" role="list" aria-label="Quick TV Suggestions">
                  {chips.map((chip, idx) => {
                    const isChipFocused = focusArea === "chips" && focusChipIdx === idx;
                    return (
                      <button
                        key={chip.id}
                        type="button"
                        className={`tv-chip${isChipFocused ? " tv-chip--focused" : ""}`}
                        data-chip-id={chip.id}
                        onClick={() => {
                          setFocusArea("chips");
                          setFocusChipIdx(idx);
                          playClick(0.75);
                          insertString(chip.insert);
                        }}
                      >
                        {chip.label}
                      </button>
                    );
                  })}
                </div>

                {submittedQuery ? (
                  <div className="tv-toast" role="status">
                    <span>✓</span>
                    <span>
                      {lang === "fa" ? `جستجو: ${submittedQuery}` : `Searching: ${submittedQuery}`}
                    </span>
                  </div>
                ) : (
                  <div className="tv-hint" dir="rtl">
                    جهت‌نما حرکت · Enter تایید · Esc حذف · Tab تغییر زبان
                  </div>
                )}
              </div>

              {/* Front-Facing 3D Mechanical Keyboard Deck */}
              <div className="kb-dock" ref={dockRef}>
                <div className="kb-viewport" style={{ fontSize: `${pxPerEm}px` }}>
                  <div
                    className="kb"
                    style={
                      {
                        "--cols": layout.cols,
                        "--rows": rowCount,
                      } as CSSProperties
                    }
                  >
                    <div className="kb__keys">
                      {flatPlaced.map((pk) => {
                        const isFocused = pk.id === focusedKeyId;
                        const isPressed = pressedIds.has(pk.id);
                        const isDual = Boolean(pk.sub);
                        const showLed = pk.action === "shift";
                        const displayLabel =
                          !pk.action && shifted && pk.shiftChar
                            ? pk.shiftChar
                            : pk.label;

                        return (
                          <button
                            key={pk.id}
                            type="button"
                            data-id={pk.id}
                            data-action={pk.action ?? undefined}
                            data-focused={isFocused ? "true" : "false"}
                            data-pressed={isPressed ? "true" : "false"}
                            data-led={showLed ? shiftMode : undefined}
                            className={`key${pk.color.light ? " key--light" : ""}${
                              isFocused ? " key--focused" : ""
                            }`}
                            style={
                              {
                                "--x": pk.x,
                                "--y": pk.y,
                                "--w": pk.w,
                                "--hue": pk.color.h,
                                "--sat": pk.color.s,
                                "--bri": pk.color.b,
                                "--fs": pk.fs ?? (isDual ? 0.27 : 0.3),
                                zIndex: isFocused ? 60 : pk.rowIdx + 1,
                              } as CSSProperties
                            }
                            onPointerDown={(e) => {
                              e.preventDefault();
                              try {
                                if (e.currentTarget.hasPointerCapture?.(e.pointerId)) {
                                  e.currentTarget.releasePointerCapture(e.pointerId);
                                }
                              } catch {
                                // Ignore synthetic pointer errors
                              }
                              activePointersRef.current.set(e.pointerId, pk.id);
                              pressKeyDirect(pk);
                            }}
                            onPointerUp={(e) => {
                              if (activePointersRef.current.get(e.pointerId) === pk.id) {
                                activePointersRef.current.delete(e.pointerId);
                                releaseKeyDirect(pk.id);
                              }
                            }}
                            onPointerCancel={(e) => {
                              if (activePointersRef.current.get(e.pointerId) === pk.id) {
                                activePointersRef.current.delete(e.pointerId);
                                releaseKeyDirect(pk.id);
                              }
                            }}
                            onPointerLeave={(e) => {
                              if (activePointersRef.current.get(e.pointerId) === pk.id) {
                                activePointersRef.current.delete(e.pointerId);
                                releaseKeyDirect(pk.id);
                              }
                            }}
                            aria-label={pk.action === "lang" ? "تغییر زبان" : displayLabel}
                          >
                            <span className="key__shadow" aria-hidden="true" />
                            <span className="key__cap">
                              <img
                                className="key__img"
                                src={SPRITES[pk.kind]}
                                alt=""
                                draggable={false}
                              />
                              <span className="key__text">
                                {pk.sub && <span className="key__sub">{pk.sub}</span>}
                                {pk.action === "lang" ? (
                                  <svg className="kb-globe" viewBox="0 0 24 24" aria-hidden="true">
                                    <circle cx="12" cy="12" r="9.5" />
                                    <ellipse cx="12" cy="12" rx="4.2" ry="9.5" />
                                    <line x1="2.5" y1="12" x2="21.5" y2="12" />
                                  </svg>
                                ) : (
                                  <span
                                    className={isDual ? "key__main key__main--dual" : "key__main"}
                                  >
                                    {displayLabel}
                                  </span>
                                )}
                                {showLed && <span className="key__led" />}
                              </span>
                            </span>
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="tv-power-led" aria-hidden="true" />
          </div>
          <div className="tv-stand" aria-hidden="true" />
        </div>

        {/* Sleek Companion Android TV Bluetooth Remote Control */}
        {!fullscreenTv && showRemote && (
          <aside className="tv-remote" aria-label="Android TV Remote Control">
            <div className="remote-top">
              <span className="remote-label">TV Remote</span>
              <span className="remote-led" data-active={remoteLedOn ? "true" : "false"} />
            </div>

            <div className="dpad" role="group" aria-label="D-Pad Navigation">
              <button
                type="button"
                className="dpad-dir dpad-dir--up"
                data-remote="up"
                onClick={() => moveFocus("up")}
                aria-label="Up"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round">
                  <polyline points="18 15 12 9 6 15" />
                </svg>
              </button>
              <button
                type="button"
                className="dpad-dir dpad-dir--down"
                data-remote="down"
                onClick={() => moveFocus("down")}
                aria-label="Down"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round">
                  <polyline points="6 9 12 15 18 9" />
                </svg>
              </button>
              <button
                type="button"
                className="dpad-dir dpad-dir--left"
                data-remote="left"
                onClick={() => moveFocus("left")}
                aria-label="Left"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round">
                  <polyline points="15 18 9 12 15 6" />
                </svg>
              </button>
              <button
                type="button"
                className="dpad-dir dpad-dir--right"
                data-remote="right"
                onClick={() => moveFocus("right")}
                aria-label="Right"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round">
                  <polyline points="9 18 15 12 9 6" />
                </svg>
              </button>
              <button
                type="button"
                className="dpad-ok"
                data-remote="ok"
                onClick={pressFocused}
                aria-label="OK Select"
              >
                OK
              </button>
            </div>

            <div className="remote-row">
              <button
                type="button"
                className="remote-btn"
                data-remote="back"
                onClick={() => triggerActionKey("backspace")}
                title="حذف (Back)"
                aria-label="Back / Backspace"
              >
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M9 14 4 9l5-5" />
                  <path d="M4 9h10.5a5.5 5.5 0 0 1 0 11H11" />
                </svg>
              </button>
              <button
                type="button"
                className="remote-btn"
                data-remote="lang"
                onClick={() => triggerActionKey("lang")}
                title="تغییر زبان (EN / فارسی)"
                aria-label="Switch Language"
              >
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1">
                  <circle cx="12" cy="12" r="9.5" />
                  <ellipse cx="12" cy="12" rx="4.2" ry="9.5" />
                  <line x1="2.5" y1="12" x2="21.5" y2="12" />
                </svg>
              </button>
              <button
                type="button"
                className="remote-btn remote-btn--accent"
                data-remote="search"
                onClick={() => triggerActionKey("search")}
                title="جستجو (Search)"
                aria-label="Search Submit"
              >
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round">
                  <circle cx="11" cy="11" r="7" />
                  <line x1="20" y1="20" x2="16.4" y2="16.4" />
                </svg>
              </button>
            </div>

            <div className="remote-row remote-row--two">
              <button
                type="button"
                className="remote-btn"
                onClick={() => triggerActionKey(layer === "alpha" ? "layer_sym" : "layer_alpha")}
              >
                {layer === "alpha" ? (lang === "fa" ? "۱۲۳" : "?123") : lang === "fa" ? "ابج" : "ABC"}
              </button>
              <button
                type="button"
                className="remote-btn remote-btn--danger"
                onClick={() => triggerActionKey("clear")}
              >
                پاک
              </button>
            </div>

            <div className="remote-footer" dir="rtl">
              جهت‌نماها و کلید Enter کیبورد نیز فعال هستند
            </div>
          </aside>
        )}
      </div>
    </div>
  );
}
export default App;
