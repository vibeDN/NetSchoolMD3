export const INDEX_HTML = `<!doctype html>
<html lang="ru">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover" />
  <meta name="apple-mobile-web-app-capable" content="yes" />
  <meta name="apple-mobile-web-app-status-bar-style" content="black-translucent" />
  <meta name="theme-color" content="#111318" />
  <link rel="manifest" href="/manifest.webmanifest" />
  <link rel="apple-touch-icon" href="/icon.svg" />
  <title>NetSchool MD3</title>
  <style>
    :root {
      --md-bg: #111318;
      --md-surface: #111318;
      --md-surface-low: #191c22;
      --md-surface-container: #1d2026;
      --md-surface-high: #272a31;
      --md-on-surface: #e2e2e9;
      --md-on-surface-var: #c3c6cf;
      --md-outline: #8d9199;
      --md-outline-var: #43474e;
      --md-primary: #a0c9ff;
      --md-on-primary: #00315b;
      --md-primary-cont: #004881;
      --md-on-primary-cont: #d2e4ff;
      --md-sec-cont: #3c4858;
      --md-on-sec-cont: #d7e3f7;
      --md-tert-cont: #52405f;
      --md-on-tert-cont: #f2daff;
      --md-err-cont: #93000a;
      --md-on-err-cont: #ffdad6;
    }
    [data-palette="mint"] {
      --md-primary: #8bd8b5;
      --md-on-primary: #003824;
      --md-primary-cont: #005136;
      --md-on-primary-cont: #a7f5d0;
      --md-sec-cont: #334b40;
      --md-on-sec-cont: #cfe9da;
    }
    [data-theme="light"] {
      --md-bg: #fdfbff;
      --md-surface: #fdfbff;
      --md-surface-low: #f3f5fa;
      --md-surface-container: #edeff5;
      --md-surface-high: #e7e9ef;
      --md-on-surface: #1a1c1e;
      --md-on-surface-var: #43474e;
      --md-outline: #73777f;
      --md-outline-var: #c3c6cf;
      --md-primary: #1a659e;
      --md-on-primary: #ffffff;
      --md-primary-cont: #d2e4ff;
      --md-on-primary-cont: #001c38;
      --md-sec-cont: #d7e3f7;
      --md-on-sec-cont: #101c2b;
      --md-tert-cont: #f2daff;
      --md-on-tert-cont: #251431;
      --md-err-cont: #ffdad6;
      --md-on-err-cont: #410002;
    }
    [data-theme="light"][data-palette="mint"] {
      --md-primary: #186c4b;
      --md-primary-cont: #a7f5d0;
      --md-on-primary-cont: #002114;
      --md-sec-cont: #cfe9da;
      --md-on-sec-cont: #0a2016;
    }
    * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
    body {
      margin: 0;
      font-family: "Roboto", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
      background: var(--md-bg);
      color: var(--md-on-surface);
      padding-top: env(safe-area-inset-top);
      padding-bottom: calc(80px + env(safe-area-inset-bottom));
      transition: background 0.2s, color 0.2s;
    }
    .top-app-bar {
      position: sticky; top: 0; z-index: 20;
      background: var(--md-surface);
      height: 64px; padding: 0 8px;
      display: flex; align-items: center; gap: 8px;
    }
    .top-app-bar .title {
      flex: 1; font-size: 22px; font-weight: 400;
      white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
    }
    .icon-btn {
      width: 48px; height: 48px; border-radius: 24px; border: none;
      background: transparent; color: var(--md-on-surface);
      display: inline-flex; align-items: center; justify-content: center;
      cursor: pointer; transition: background 0.15s;
    }
    .icon-btn:active { background: var(--md-surface-high); }
    .icon-btn svg { width: 24px; height: 24px; fill: currentColor; }

    .date-bar {
      background: var(--md-surface-low);
      display: flex; align-items: center; justify-content: space-between;
      padding: 4px 8px; border-bottom: 1px solid var(--md-outline-var);
    }
    .date-bar .date-title { font-size: 16px; font-weight: 500; text-transform: capitalize; }

    .container { padding: 12px 16px; max-width: 720px; margin: 0 auto; }
    .md-card {
      background: var(--md-surface-low);
      border-radius: 16px; padding: 16px; margin-bottom: 12px;
      transition: transform 0.1s, background 0.15s; cursor: pointer;
    }
    .md-card:active { transform: scale(0.99); background: var(--md-surface-container); }
    .row { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
    .title-md { font-size: 16px; font-weight: 600; line-height: 22px; }
    .body-sm { font-size: 13px; color: var(--md-on-surface-var); line-height: 18px; }
    .label-md { font-size: 12px; font-weight: 500; color: var(--md-primary); }

    .mark-badge {
      background: var(--md-primary-cont); color: var(--md-on-primary-cont);
      border-radius: 8px; padding: 4px 8px; font-size: 13px; font-weight: 600;
      display: inline-flex; align-items: baseline; gap: 4px;
    }
    .mark-weight { font-size: 11px; opacity: 0.75; font-weight: 400; }
    .duty-badge {
      background: var(--md-err-cont); color: var(--md-on-err-cont);
      border-radius: 6px; padding: 2px 6px; font-size: 11px; font-weight: 600;
    }

    .assist-chip {
      display: inline-flex; align-items: center; gap: 6px;
      margin-top: 10px; padding: 6px 12px; border-radius: 8px;
      border: 1px solid var(--md-outline-var);
      background: transparent; color: var(--md-on-surface);
      font-size: 13px; font-weight: 500;
    }
    .filter-row {
      display: flex; gap: 8px; overflow-x: auto; padding: 8px 16px 4px;
      scrollbar-width: none; align-items: center;
    }
    .filter-row::-webkit-scrollbar { display: none; }
    .filter-chip {
      border-radius: 8px; padding: 6px 14px; font-size: 13px; font-weight: 500;
      border: 1px solid var(--md-outline-var); background: transparent;
      color: var(--md-on-surface-var); white-space: nowrap; cursor: pointer;
    }
    .filter-chip.selected {
      background: var(--md-sec-cont); color: var(--md-on-sec-cont); border-color: transparent;
    }

    .nav-bar {
      position: fixed; bottom: 0; left: 0; right: 0; z-index: 25;
      background: var(--md-surface-container);
      display: flex; padding: 8px 4px calc(8px + env(safe-area-inset-bottom));
    }
    .nav-item {
      flex: 1; background: none; border: none; color: var(--md-on-surface-var);
      display: flex; flex-direction: column; align-items: center; gap: 4px;
      padding: 4px 0; cursor: pointer;
    }
    .nav-pill {
      width: 58px; height: 32px; border-radius: 16px;
      display: flex; align-items: center; justify-content: center;
      transition: background 0.2s;
    }
    .nav-item.active .nav-pill { background: var(--md-sec-cont); color: var(--md-on-sec-cont); }
    .nav-item.active .nav-label { color: var(--md-on-surface); font-weight: 600; }
    .nav-pill svg { width: 22px; height: 22px; fill: currentColor; }
    .nav-label { font-size: 10.5px; white-space: nowrap; }

    .md-btn {
      background: var(--md-primary); color: var(--md-on-primary);
      border: none; border-radius: 20px; padding: 10px 18px;
      font-size: 14px; font-weight: 500; cursor: pointer;
    }
    .md-btn-tonal {
      background: var(--md-sec-cont); color: var(--md-on-sec-cont);
      border: none; border-radius: 20px; padding: 10px 16px;
      font-size: 14px; font-weight: 500; cursor: pointer;
    }
    .md-btn-out {
      background: transparent; color: var(--md-primary);
      border: 1px solid var(--md-outline); border-radius: 20px;
      padding: 9px 14px; font-size: 14px; font-weight: 500; cursor: pointer;
    }
    .md-input {
      width: 100%; background: var(--md-surface-high); color: var(--md-on-surface);
      border: 1px solid var(--md-outline-var); border-radius: 12px;
      padding: 12px 14px; font-size: 14px; margin-top: 6px; outline: none;
    }
    .md-input:focus { border-color: var(--md-primary); }

    .drawer-bg {
      position: fixed; inset: 0; background: rgba(0,0,0,0.5); z-index: 40;
      display: flex;
    }
    .drawer {
      width: 300px; max-width: 82vw; height: 100%;
      background: var(--md-surface-low); border-radius: 0 24px 24px 0;
      padding: calc(16px + env(safe-area-inset-top)) 12px 24px;
      display: flex; flex-direction: column; gap: 4px; overflow-y: auto;
    }
    .drawer-item {
      display: flex; align-items: center; gap: 12px; padding: 12px 16px;
      border-radius: 24px; border: none; background: transparent;
      color: var(--md-on-surface-var); font-size: 14px; font-weight: 500;
      cursor: pointer; text-align: left; width: 100%;
    }
    .drawer-item.active { background: var(--md-sec-cont); color: var(--md-on-sec-cont); }

    .sheet-bg {
      position: fixed; inset: 0; background: rgba(0,0,0,0.55); z-index: 50;
      display: flex; align-items: flex-end; justify-content: center;
    }
    .sheet {
      background: var(--md-surface-low); width: 100%; max-width: 640px;
      border-radius: 28px 28px 0 0; padding: 16px 20px calc(24px + env(safe-area-inset-bottom));
      max-height: 88vh; overflow-y: auto;
    }
    .sheet-handle {
      width: 36px; height: 4px; border-radius: 2px;
      background: var(--md-outline-var); margin: 0 auto 16px;
    }
    table { width: 100%; border-collapse: collapse; font-size: 14px; }
    th, td { padding: 11px 4px; border-bottom: 1px solid var(--md-outline-var); text-align: center; }
    th:first-child, td:first-child { text-align: left; }
    th { font-size: 12px; color: var(--md-on-surface-var); font-weight: 600; }
    .week-day-hdr {
      background: var(--md-surface-high); border-radius: 14px; padding: 12px 16px;
      display: flex; justify-content: space-between; align-items: center;
      cursor: pointer; margin-bottom: 8px;
    }
  </style>
</head>
<body data-palette="mint" data-theme="dark">
  <div class="top-app-bar" id="topBar">
    <button class="icon-btn" onclick="openDrawer()" aria-label="Меню">
      <svg viewBox="0 0 24 24"><path d="M3 18h18v-2H3v2zm0-5h18v-2H3v2zm0-7v2h18V6H3z"/></svg>
    </button>
    <div class="title" id="headerTitle">NetSchool MD3</div>
    <button class="icon-btn" onclick="openAnnouncements()" aria-label="Объявления">
      <svg viewBox="0 0 24 24"><path d="M12 22c1.1 0 2-.9 2-2h-4a2 2 0 0 0 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z"/></svg>
    </button>
  </div>

  <div id="app"></div>

  <nav class="nav-bar" id="bottomNav">
    <button class="nav-item active" id="tab-day" onclick="setTab('day')">
      <div class="nav-pill"><svg viewBox="0 0 24 24"><path d="M19 3h-1V1h-2v2H8V1H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2zm0 16H5V8h14v11z"/></svg></div>
      <span class="nav-label">День</span>
    </button>
    <button class="nav-item" id="tab-week" onclick="setTab('week')">
      <div class="nav-pill"><svg viewBox="0 0 24 24"><path d="M9 11H7v2h2v-2zm4 0h-2v2h2v-2zm4 0h-2v2h2v-2zm2-7h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V9h14v11z"/></svg></div>
      <span class="nav-label">Расписание</span>
    </button>
    <button class="nav-item" id="tab-work" onclick="setTab('work')">
      <div class="nav-pill"><svg viewBox="0 0 24 24"><path d="M19 3h-4.18C14.4 1.84 13.3 1 12 1s-2.4.84-2.82 2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm2 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/></svg></div>
      <span class="nav-label">Д/З</span>
    </button>
    <button class="nav-item" id="tab-results" onclick="setTab('results')">
      <div class="nav-pill"><svg viewBox="0 0 24 24"><path d="M12 17.27 18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg></div>
      <span class="nav-label">Итоги</span>
    </button>
    <button class="nav-item" id="tab-mail" onclick="setTab('mail')">
      <div class="nav-pill"><svg viewBox="0 0 24 24"><path d="M20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4-8 5-8-5V6l8 5 8-5v2z"/></svg></div>
      <span class="nav-label">Сообщения</span>
    </button>
  </nav>
  <div id="overlayRoot"></div>

<script>
const DEFAULT_CFG = {
  name: "Моё расписание (7А)",
  bells: [
    {number:1,start:"08:00",end:"08:40"},{number:2,start:"08:45",end:"09:25"},{number:3,start:"09:40",end:"10:20"},
    {number:4,start:"10:35",end:"11:15"},{number:5,start:"11:30",end:"12:10"},{number:6,start:"12:25",end:"13:05"},{number:7,start:"13:20",end:"14:00"}
  ],
  saturdayBells: [
    {number:1,start:"08:00",end:"08:40"},{number:2,start:"08:50",end:"09:30"},{number:3,start:"09:40",end:"10:20"},
    {number:4,start:"10:30",end:"11:10"},{number:5,start:"11:20",end:"12:00"},{number:6,start:"12:10",end:"12:50"},{number:7,start:"13:00",end:"13:40"}
  ],
  days: {
    "1":[{number:2,subject:"Английский язык",room:"409/413"},{number:3,subject:"Геометрия",room:"407"},{number:4,subject:"География",room:"био"},{number:5,subject:"Русский язык",room:"304"},{number:6,subject:"Русский язык",room:"304"},{number:7,subject:"Физика",room:"физ"}],
    "2":[{number:2,subject:"Музыка",room:"104"},{number:3,subject:"Биология",room:"био"},{number:4,subject:"Английский язык",room:"409/413"},{number:5,subject:"Алгебра",room:"218"},{number:6,subject:"Алгебра",room:"407"},{number:7,subject:"Информатика",room:"301/302"}],
    "3":[{number:1,subject:"Геометрия",room:"407"},{number:2,subject:"Нем. яз. / Фр. яз.",room:"104/309"},{number:3,subject:"Русский язык",room:"304"},{number:4,subject:"Литература",room:"304"},{number:5,subject:"Английский язык",room:"409/413"},{number:6,subject:"Физика",room:"физ"}],
    "4":[{number:3,subject:"Алгебра",room:"407"},{number:4,subject:"Английский язык",room:"409/413"},{number:5,subject:"Английский язык",room:"409/413"},{number:6,subject:"ИЗО",room:"404"},{number:7,subject:"Труд (технология)",room:"308/Тир"}],
    "5":[{number:1,subject:"Труд (технология)",room:"308/Тир"},{number:2,subject:"Нем. яз. / Фр. яз.",room:"104/309"},{number:3,subject:"История",room:"403"},{number:4,subject:"География",room:"218"},{number:5,subject:"Физкультура",room:"Большой Зал"}],
    "6":[{number:1,subject:"Русский язык",room:"304"},{number:2,subject:"Вероятность и статистика",room:"407"},{number:3,subject:"История",room:"306"},{number:4,subject:"История",room:"306"},{number:5,subject:"Литература",room:"304"},{number:6,subject:"Физкультура",room:"Большой Зал"}]
  }
};

const state = {
  tab: 'day',
  dayOffset: 0,
  weekOffset: 0,
  expandedDay: new Date().getDay(),
  workStatus: 'all',
  workDate: 'all',
  workSubject: null,
  onlyHw: false,
  showPastWork: false,
  mailBox: 'INBOX',
  theme: localStorage.getItem('theme') || 'dark',
  palette: localStorage.getItem('palette') || 'mint',
  useCustomSchedule: localStorage.getItem('useCustomSchedule') === 'true',
  scheduleCfg: (() => { try { return JSON.parse(localStorage.getItem('scheduleCfg') || 'null') || DEFAULT_CFG; } catch { return DEFAULT_CFG; } })(),
  classKey: localStorage.getItem('classKey') || '',
  token: localStorage.getItem('token') || '',
  refreshToken: localStorage.getItem('refreshToken') || '',
  authMode: localStorage.getItem('authMode') || 'mobile',
  webCookie: localStorage.getItem('webCookie') || '',
  authTab: 'sgo',
  sgoForm: null,
  sgoSchoolQuery: '',
  serverUrl: localStorage.getItem('serverUrl') || '',
  serverName: localStorage.getItem('serverName') || '',
  selectedEndpoint: null,
  regionQuery: '',
  endpoints: [],
  studentId: Number(localStorage.getItem('studentId') || 0),
  studentName: localStorage.getItem('studentName') || '',
  students: JSON.parse(localStorage.getItem('students') || '[]'),
  sharedHw: JSON.parse(localStorage.getItem('sharedHw') || '{}'),
  localHw: JSON.parse(localStorage.getItem('localHw') || '{}'),
  workOverrides: JSON.parse(localStorage.getItem('workOverrides') || '{}'),
  apiCache: {}
};

function applyTheme() {
  document.body.setAttribute('data-theme', state.theme);
  document.body.setAttribute('data-palette', state.palette);
  document.querySelector('meta[name="theme-color"]').setAttribute('content', state.theme === 'light' ? '#fdfbff' : '#111318');
}
applyTheme();

function fmtDate(d) { return d.toISOString().slice(0, 10); }
function getDayDate(offset) { const d = new Date(); d.setDate(d.getDate() + offset); return d; }

async function refreshTokens() {
  if (!state.refreshToken) return false;
  try {
    const form = new URLSearchParams({
      grant_type: 'refresh_token', refresh_token: state.refreshToken,
      client_id: 'parent-mobile', client_secret: '04064338-13df-4747-8dea-69849f9ecdf0'
    });
    const r = await fetch('/proxy?url=' + encodeURIComponent('https://identity.ir-tech.ru/connect/token'), {
      method: 'POST', headers: {'Content-Type':'application/x-www-form-urlencoded'}, body: form.toString()
    });
    if (!r.ok) return false;
    const tok = await r.json();
    if (!tok.access_token) return false;
    state.token = tok.access_token;
    if (tok.refresh_token) state.refreshToken = tok.refresh_token;
    localStorage.setItem('token', state.token);
    localStorage.setItem('refreshToken', state.refreshToken);
    return true;
  } catch { return false; }
}

async function sgoFetch(url, opts = {}, retry = true) {
  const sep = url.includes('?') ? '&' : '?';
  const full = url + sep + 'lng=ru&appVersion=2.0.6';
  const isGet = !opts.method || opts.method === 'GET';
  if (isGet && state.apiCache[full] && Date.now() - state.apiCache[full].t < 45000) {
    return state.apiCache[full].d;
  }
  const headers = Object.assign({}, opts.headers || {});
  if (state.token) headers['Authorization'] = 'Bearer ' + state.token;
  try {
    const res = await fetch('/proxy?url=' + encodeURIComponent(full), { method: opts.method || 'GET', headers, body: opts.body });
    if (res.status === 401 && retry && await refreshTokens()) {
      return sgoFetch(url, opts, false);
    }
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const data = await res.json();
    if (isGet) {
      state.apiCache[full] = { d: data, t: Date.now() };
      try { localStorage.setItem('cache_' + full, JSON.stringify(data)); } catch {}
    }
    return data;
  } catch (e) {
    if (isGet) {
      const offline = localStorage.getItem('cache_' + full);
      if (offline) return JSON.parse(offline);
    }
    throw e;
  }
}

function asArr(d) { return Array.isArray(d) ? d : (d?.items || d?.data || d?.classmeetings || d?.assignments || d?.messages || []); }

async function loadSharedHw() {
  try {
    const r = await fetch('/homework?classKey=' + encodeURIComponent(state.classKey));
    const j = await r.json();
    const map = {};
    (j.items || []).forEach(x => map[x.hwKey] = x.text);
    state.sharedHw = map;
    localStorage.setItem('sharedHw', JSON.stringify(map));
  } catch {}
}

function subjMatch(custom, api) {
  const a = (custom||'').toLowerCase().trim();
  const b = (api||'').toLowerCase().trim();
  if (!a || !b) return false;
  if (a === b || b.includes(a) || a.includes(b)) return true;
  if (a.startsWith('изо') && b.includes('изобраз')) return true;
  if (a.includes('нем') && (b.includes('нем') || b.includes('франц') || b.includes('второй'))) return true;
  if (a.includes('физ') && !a.includes('физик') && b.includes('физ')) return true;
  if (a.includes('труд') && (b.includes('труд') || b.includes('технолог'))) return true;
  if (a.includes('вероят') && b.includes('вероят')) return true;
  return false;
}

function mergeDayLessons(d, apiLessons, assignments) {
  const dateStr = fmtDate(d);
  const dow = d.getDay();
  const dayApi = apiLessons.filter(cm => !cm.isNoLessonSlot && (!cm.startTime || cm.startTime.slice(0,10) === dateStr))
    .map(cm => ({
      ...cm,
      id: cm.id || cm.classmeetingId,
      num: cm.orderInDay || cm.scheduleTimeNumber || cm.order || cm.lessonNumber,
      assignments: (cm.assignments && cm.assignments.length) ? cm.assignments : assignments.filter(a => a.classmeetingId === (cm.id || cm.classmeetingId))
    }));
  if (!state.useCustomSchedule) {
    return dayApi.sort((a,b) => (a.num||99) - (b.num||99));
  }
  const slots = state.scheduleCfg.days[String(dow)] || [];
  if (!slots.length) return dayApi;
  const bells = dow === 6 ? (state.scheduleCfg.saturdayBells || SAT_BELLS) : (state.scheduleCfg.bells || BELLS);
  const used = new Set();
  const merged = slots.map(sl => {
    const cands = dayApi.filter(x => !used.has(x.id) && subjMatch(sl.subject, x.subjectName || x.lessonSubjectName));
    const match = cands.sort((a,b) => Math.abs((a.num||sl.number) - sl.number) - Math.abs((b.num||sl.number) - sl.number))[0];
    if (match) used.add(match.id);
    const bell = bells.find(b => b.number === sl.number);
    return {
      num: sl.number,
      subjectName: sl.subject,
      room: sl.room || match?.roomName || match?.room || '',
      time: bell ? \`\${bell.start}–\${bell.end}\` : (match?.startTime ? \`\${match.startTime.slice(11,16)}–\${(match.endTime||'').slice(11,16)}\` : ''),
      teacher: match?.teacherName || match?.teachers?.[0]?.name || '',
      topic: match?.topic || match?.lessonTheme || '',
      marks: [
        ...(match?.marks || []).map(m => ({ v: String(m.mark||m.value||'').replace(/\\.0$/,''), w: m.weight })),
        ...(match?.assignments || []).filter(a => a.result && a.result !== 0).map(a => ({ v: String(a.result).replace(/\\.0$/,''), w: a.weight }))
      ].filter(x => x.v),
      assignments: match?.assignments || []
    };
  });
  const extra = dayApi.filter(x => x.isExtraActivity && !used.has(x.id)).map(x => ({
    num: x.num, subjectName: x.subjectName, room: x.roomName || x.room || '',
    time: x.startTime ? \`\${x.startTime.slice(11,16)}–\${(x.endTime||'').slice(11,16)}\` : '',
    teacher: x.teachers?.[0]?.name || '', topic: x.lessonTheme || '', marks: [], assignments: x.assignments || []
  }));
  return [...merged, ...extra];
}

function renderLessonCard(dateStr, l) {
  const key = \`\${dateStr}_\${l.num||0}_\${l.subjectName}\`;
  const customHw = state.localHw[key] || state.sharedHw[key] || '';
  const apiHw = (l.assignments || []).map(a => state.workOverrides[a.assignmentId||a.id] || a.assignmentName || a.name).filter(Boolean).join('; ');
  const hw = customHw || apiHw;
  const meta = [l.time, l.room ? 'каб. ' + l.room : '', l.teacher].filter(Boolean).join(' • ');
  return \`<div class="md-card" onclick="editHw('\${key.replace(/'/g,"\\\\'")}','\${l.subjectName.replace(/'/g,"\\\\'")}','\${hw.replace(/'/g,"\\\\'")}')">
    <div class="row">
      <div class="title-md">\${l.num ? l.num + '. ' : ''}\${l.subjectName}</div>
      <div style="display:flex;gap:4px">
        \${(l.marks||[]).map(m => \`<span class="mark-badge">\${m.v}\${m.w ? \`<span class="mark-weight">вес \${m.w}</span>\` : ''}</span>\`).join('')}
      </div>
    </div>
    \${meta ? \`<div class="body-sm" style="margin-top:4px">\${meta}</div>\` : ''}
    \${l.topic ? \`<div style="font-size:13px;margin-top:8px">\${l.topic}</div>\` : ''}
    \${hw ? \`<div class="assist-chip">📝 \${hw}</div>\` : ''}
  </div>\`;
}

function setTab(t) {
  state.tab = t;
  document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
  document.getElementById('tab-' + t).classList.add('active');
  render();
}

function render() {
  const isAuthed = Boolean(state.token && state.serverUrl);
  document.getElementById('topBar').style.display = isAuthed ? 'flex' : 'none';
  document.getElementById('bottomNav').style.display = isAuthed ? 'flex' : 'none';
  document.body.style.paddingBottom = isAuthed ? 'calc(80px + env(safe-area-inset-bottom))' : 'env(safe-area-inset-bottom)';

  const el = document.getElementById('app');
  if (!isAuthed) {
    if (state.selectedEndpoint) return renderAuthScreen(el);
    return renderRegionSelect(el);
  }

  document.getElementById('headerTitle').textContent = state.studentName || 'NetSchool MD3';
  if (state.tab === 'day') return renderDay(el);
  if (state.tab === 'week') return renderWeek(el);
  if (state.tab === 'work') return renderWork(el);
  if (state.tab === 'results') return renderResults(el);
  if (state.tab === 'mail') return renderMail(el);
}

async function renderRegionSelect(el) {
  el.innerHTML = \`
    <div class="top-app-bar"><div class="title" style="padding-left:12px">Выбор региона</div></div>
    <div class="container">
      <input class="md-input" id="regSearch" placeholder="Поиск региона..." value="\${state.regionQuery}" oninput="state.regionQuery=this.value;filterRegions()" />
      <div id="regList" style="margin-top:12px"><div class="md-card body-sm">Загрузка регионов...</div></div>
    </div>\`;
  if (!state.endpoints.length) {
    try {
      const d = await fetch('/proxy?url=' + encodeURIComponent('https://mobile.ir-tech.ru/api/v1/mobile/parent/end-points?lng=ru&appVersion=2.0.6')).then(r => r.json());
      state.endpoints = (d.items || []).filter(r => !r.unavailable);
    } catch { state.endpoints = []; }
  }
  filterRegions();
}

function filterRegions() {
  const listEl = document.getElementById('regList');
  if (!listEl) return;
  const q = (state.regionQuery || '').toLowerCase();
  const filtered = q ? state.endpoints.filter(r => r.name.toLowerCase().includes(q)) : state.endpoints;
  listEl.innerHTML = filtered.map(r => \`
    <div class="md-card" onclick="selectRegion('\${r.serverId}')">
      <div class="title-md">\${r.name}</div>
      <div class="body-sm" style="margin-top:2px">\${r.url.replace(/\\/api\\/mobile$/,'')}</div>
    </div>\`).join('') || '<div class="md-card body-sm">Регионы не найдены</div>';
}

async function webApiCall(path, opts = {}) {
  const baseUrl = (state.serverUrl || '').replace(/\\/api\\/mobile$/, '');
  const cacheKey = 'webapi_' + baseUrl + '_' + path;
  const isGet = !opts.method || opts.method === 'GET';
  if (isGet && state.apiCache[cacheKey] && Date.now() - state.apiCache[cacheKey].t < 45000) {
    return state.apiCache[cacheKey].d;
  }
  try {
    const res = await fetch('/sgo-webapi/call', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        baseUrl,
        path,
        method: opts.method || 'GET',
        payload: opts.payload,
        at: state.token,
        cookie: state.webCookie
      })
    });
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const data = await res.json();
    if (isGet) {
      state.apiCache[cacheKey] = { d: data, t: Date.now() };
      try { localStorage.setItem(cacheKey, JSON.stringify(data)); } catch {}
    }
    return data;
  } catch (e) {
    if (isGet) {
      const offline = localStorage.getItem(cacheKey);
      if (offline) return JSON.parse(offline);
    }
    throw e;
  }
}

async function webApiDiary(startDate, endDate) {
  const d = await webApiCall(\`student/diary?studentId=\${state.studentId}&weekStart=\${startDate}&weekEnd=\${endDate}&withLaAssigns=true\`);
  const apiLessons = [];
  const assignments = [];
  (d.weekDays || []).forEach(wd => {
    const dt = (wd.date || '').slice(0, 10);
    (wd.lessons || []).forEach(l => {
      const cmId = l.classmeetingId || (dt + '_' + (l.number || 0));
      const cmAssigns = (l.assignments || []).map(a => {
        const obj = {
          id: a.id,
          assignmentId: a.id,
          classmeetingId: cmId,
          subjectName: l.subjectName,
          assignmentName: a.assignmentName,
          typeName: a.typeName,
          dueDate: dt,
          date: dt,
          weight: a.weight || 10,
          result: a.mark?.mark ?? null,
          duty: Boolean(a.mark?.dutyMark || a.duty)
        };
        assignments.push(obj);
        return obj;
      });
      apiLessons.push({
        id: cmId,
        classmeetingId: cmId,
        orderInDay: l.number,
        subjectName: l.subjectName,
        roomName: l.room || '',
        startTime: dt && l.startTime ? dt + 'T' + l.startTime : (dt ? dt + 'T08:00' : ''),
        endTime: dt && l.endTime ? dt + 'T' + l.endTime : '',
        lessonTheme: l.topic || '',
        marks: cmAssigns.filter(a => a.result != null).map(a => ({ mark: a.result, weight: a.weight })),
        assignments: cmAssigns
      });
    });
  });
  return { apiLessons, assignments };
}

function selectRegion(serverId) {
  state.selectedEndpoint = state.endpoints.find(r => r.serverId === serverId) || null;
  state.sgoForm = null;
  state.sgoSchoolQuery = '';
  render();
  if (state.selectedEndpoint) loadSgoForm();
}

function renderAuthScreen(el) {
  const ep = state.selectedEndpoint;
  const loginUrl = ep.url.replace(/\\/api\\/mobile$/, '') + '/login?mobile';
  const isSgo = state.authTab !== 'pincode';
  el.innerHTML = \`
    <div class="top-app-bar">
      <button class="icon-btn" onclick="state.selectedEndpoint=null;render()"><svg viewBox="0 0 24 24"><path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/></svg></button>
      <div class="title">\${ep.name}</div>
    </div>
    <div class="container">
      <div class="filter-row" style="padding:0 0 12px">
        <button class="filter-chip \${isSgo?'selected':''}" onclick="state.authTab='sgo';render()">Логин и пароль СГО</button>
        <button class="filter-chip \${!isSgo?'selected':''}" onclick="state.authTab='pincode';render()">Госуслуги / pincode</button>
      </div>
      \${isSgo ? \`
      <div class="md-card">
        <div class="title-md" style="margin-bottom:8px">Вход по логину СГО</div>
        <div id="sgoFormBody"><div class="body-sm">Загрузка списка школ...</div></div>
        <div id="authErr" class="body-sm" style="color:var(--md-on-err-cont);margin-top:8px"></div>
      </div>\` : \`
      <div class="md-card">
        <div class="title-md" style="margin-bottom:8px">Вход через Госуслуги / pincode</div>
        <div class="body-sm">1. Откройте вход, авторизуйтесь и скопируйте ссылку <b>irtech://mobile-app?pincode=...</b></div>
        <button class="md-btn-tonal" style="width:100%;margin-top:12px" onclick="window.open('\${loginUrl}','_blank')">Открыть страницу входа СГО</button>
        <div class="body-sm" style="margin-top:16px">2. Вставьте ссылку или pincode</div>
        <input class="md-input" id="authPinIn" placeholder="irtech://mobile-app?pincode=..." />
        <div id="authErr" class="body-sm" style="color:var(--md-on-err-cont);margin-top:8px"></div>
        <button class="md-btn" style="width:100%;margin-top:14px" onclick="completeRegionLogin()">Войти</button>
      </div>\`}
    </div>\`;
  if (isSgo) renderSgoFormBody();
}

async function loadSgoForm(params = {}) {
  const ep = state.selectedEndpoint;
  if (!ep) return;
  const baseUrl = ep.url.replace(/\\/api\\/mobile$/, '');
  const qs = new URLSearchParams({ baseUrl });
  for (const [k, v] of Object.entries(params)) { if (v !== undefined && v !== '') qs.set(k, v); }
  try {
    const res = await fetch('/sgo-webapi/form?' + qs.toString());
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const data = await res.json();
    state.sgoForm = Object.assign({}, state.sgoForm || {}, data);
    renderSgoFormBody();
  } catch (e) {
    const fb = document.getElementById('sgoFormBody');
    if (fb) fb.innerHTML = '<div class="body-sm">Этот сервер не отдаёт форму СГО (' + e.message + '). Переключитесь на «Госуслуги / pincode».</div>';
  }
}

function renderSgoFormBody() {
  const fb = document.getElementById('sgoFormBody');
  if (!fb) return;
  const f = state.sgoForm;
  if (!f) { fb.innerHTML = '<div class="body-sm">Загрузка списка школ...</div>'; return; }
  const provs = f.provinces || [];
  const cities = f.cities || [];
  const funcs = f.funcs || [];
  const schools = f.schools || [];
  const q = (state.sgoSchoolQuery || '').toLowerCase();
  const visSchools = q ? schools.filter(s => (s.name||'').toLowerCase().includes(q)) : schools;

  fb.innerHTML = \`
    \${provs.length > 1 ? \`<div class="body-sm" style="margin-top:6px">Округ / Район</div>
      <select class="md-input" id="sgoPid" onchange="loadSgoForm({cid:'\${f.cid||2}',sid:'\${f.sid||0}',pid:this.value})">
        \${provs.map(p => \`<option value="\${p.id}" \${String(p.id)===String(f.pid)?'selected':''}>\${p.name}</option>\`).join('')}
      </select>\` : ''}
    \${cities.length > 1 ? \`<div class="body-sm" style="margin-top:8px">Населённый пункт</div>
      <select class="md-input" id="sgoCn" onchange="loadSgoForm({cid:'\${f.cid||2}',sid:'\${f.sid||0}',pid:'\${f.pid||0}',cn:this.value,sft:'\${f.sft||2}'})">
        \${cities.map(c => \`<option value="\${c.id}" \${String(c.id)===String(f.cn)?'selected':''}>\${c.name}</option>\`).join('')}
      </select>\` : ''}
    \${funcs.length > 1 ? \`<div class="body-sm" style="margin-top:8px">Тип организации</div>
      <select class="md-input" id="sgoSft" onchange="loadSgoForm({cid:'\${f.cid||2}',sid:'\${f.sid||0}',pid:'\${f.pid||0}',cn:'\${f.cn||0}',sft:this.value})">
        \${funcs.map(x => \`<option value="\${x.id}" \${String(x.id)===String(f.sft)?'selected':''}>\${x.name}</option>\`).join('')}
      </select>\` : ''}
    <div class="body-sm" style="margin-top:8px">Школа</div>
    <input class="md-input" placeholder="Фильтр по названию школы..." value="\${state.sgoSchoolQuery}" oninput="state.sgoSchoolQuery=this.value;renderSgoSchoolOptions()" />
    <select class="md-input" id="sgoScid" style="margin-top:6px">
      \${visSchools.map(s => \`<option value="\${s.id}" \${String(s.id)===String(f.scid)?'selected':''}>\${s.name}</option>\`).join('') || '<option value="">Школы не найдены</option>'}
    </select>
    <div class="body-sm" style="margin-top:10px">Логин СГО</div>
    <input class="md-input" id="sgoUser" autocomplete="username" placeholder="Логин" />
    <div class="body-sm" style="margin-top:8px">Пароль СГО</div>
    <input class="md-input" id="sgoPass" type="password" autocomplete="current-password" placeholder="Пароль" />
    <button class="md-btn" style="width:100%;margin-top:14px" onclick="completeWebApiLogin()">Войти</button>
  \`;
}

function renderSgoSchoolOptions() {
  const sel = document.getElementById('sgoScid');
  if (!sel || !state.sgoForm) return;
  const q = (state.sgoSchoolQuery || '').toLowerCase();
  const vis = (state.sgoForm.schools || []).filter(s => !q || (s.name||'').toLowerCase().includes(q));
  sel.innerHTML = vis.map(s => \`<option value="\${s.id}">\${s.name}</option>\`).join('') || '<option value="">Школы не найдены</option>';
}

async function completeWebApiLogin() {
  const ep = state.selectedEndpoint;
  const f = state.sgoForm || {};
  const baseUrl = ep.url.replace(/\\/api\\/mobile$/, '');
  const scid = document.getElementById('sgoScid')?.value || f.scid || 0;
  const username = (document.getElementById('sgoUser')?.value || '').trim();
  const password = document.getElementById('sgoPass')?.value || '';
  const errEl = document.getElementById('authErr');
  if (!username || !password) { errEl.textContent = 'Введите логин и пароль СГО'; return; }
  errEl.textContent = 'Вход в СГО...';
  try {
    const res = await fetch('/sgo-webapi/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        baseUrl,
        cid: f.cid || 2, sid: f.sid || 0,
        pid: document.getElementById('sgoPid')?.value || f.pid || 0,
        cn: document.getElementById('sgoCn')?.value || f.cn || 0,
        sft: document.getElementById('sgoSft')?.value || f.sft || 2,
        scid, username, password
      })
    });
    const j = await res.json();
    if (!res.ok || !j.at) throw new Error(j.error || 'Не удалось войти');
    state.authMode = 'webapi';
    state.token = j.at;
    state.webCookie = j.cookie || '';
    state.serverUrl = baseUrl;
    state.serverName = ep.name;
    localStorage.setItem('authMode', 'webapi');
    localStorage.setItem('token', state.token);
    localStorage.setItem('webCookie', state.webCookie);
    localStorage.setItem('serverUrl', state.serverUrl);
    localStorage.setItem('serverName', state.serverName);
    const arr = (j.students || []).map(s => ({ studentId: s.studentId, id: s.studentId, fullName: s.nickName || s.name || '' }));
    state.students = arr;
    localStorage.setItem('students', JSON.stringify(arr));
    if (arr[0]) {
      state.studentId = arr[0].studentId;
      state.studentName = arr[0].fullName;
      localStorage.setItem('studentId', state.studentId);
      localStorage.setItem('studentName', state.studentName);
    }
    state.selectedEndpoint = null;
    render();
  } catch (e) {
    errEl.textContent = 'Ошибка: ' + e.message;
  }
}

async function completeRegionLogin() {
  const ep = state.selectedEndpoint;
  const raw = document.getElementById('authPinIn').value.trim();
  if (!raw) { document.getElementById('authErr').textContent = 'Введите pincode или ссылку irtech://'; return; }
  let pin = raw;
  try { const u = new URL(raw.replace('irtech://','https://')); pin = u.searchParams.get('pincode') || u.searchParams.get('code') || raw; } catch {}
  document.getElementById('authErr').textContent = 'Авторизация...';
  try {
    const form = new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:device_code',
      device_code: pin, client_id: 'parent-mobile', client_secret: '04064338-13df-4747-8dea-69849f9ecdf0', appVersion: '2.0.6'
    });
    const tok = await fetch('/proxy?url=' + encodeURIComponent('https://identity.ir-tech.ru/connect/token'), {
      method: 'POST', headers: {'Content-Type':'application/x-www-form-urlencoded'}, body: form.toString()
    }).then(r => r.json());
    if (!tok.access_token) throw new Error(tok.error_description || tok.error || 'Неверный код');
    state.authMode = 'mobile';
    state.token = tok.access_token; state.refreshToken = tok.refresh_token || '';
    state.serverUrl = ep.url; state.serverName = ep.name;
    localStorage.setItem('authMode', 'mobile');
    localStorage.setItem('token', state.token); localStorage.setItem('refreshToken', state.refreshToken);
    localStorage.setItem('serverUrl', state.serverUrl); localStorage.setItem('serverName', state.serverName);
    await sgoFetch(ep.url + '/initialize', { method: 'POST', body: '{}' }).catch(()=>{});
    const users = await sgoFetch(ep.url + '/users?v=2');
    const arr = Array.isArray(users) ? users : (users.students || [users]);
    state.students = arr; localStorage.setItem('students', JSON.stringify(arr));
    const st = arr[0];
    if (st) {
      state.studentId = st.studentId || st.id; state.studentName = st.fullName || st.name || '';
      localStorage.setItem('studentId', state.studentId); localStorage.setItem('studentName', state.studentName);
      try {
        const edus = asArr(await sgoFetch(ep.url + '/education?studentId=' + state.studentId));
        const ed = edus.find(e => !e.isAddSchool) || edus[0];
        if (ed && (ed.schoolName || ed.className)) {
          const autoKey = [ep.serverId.slice(0,8), ed.schoolName||'', ed.className||''].join('_').replace(/\\s+/g,'_').toLowerCase();
          if (!localStorage.getItem('classKeyManual')) {
            state.classKey = autoKey; localStorage.setItem('classKey', autoKey);
          }
          const is7a = Boolean(ed.className && ed.className.toLowerCase().includes('7а'));
          state.useCustomSchedule = is7a;
          localStorage.setItem('useCustomSchedule', String(is7a));
        }
      } catch {}
    }
    state.selectedEndpoint = null;
    render();
  } catch (e) {
    document.getElementById('authErr').textContent = 'Ошибка: ' + e.message;
  }
}

function logoutWeb() {
  state.authMode = 'mobile'; state.webCookie = '';
  state.token = ''; state.refreshToken = ''; state.serverUrl = ''; state.studentId = 0; state.studentName = ''; state.selectedEndpoint = null;
  ['authMode','webCookie','token','refreshToken','serverUrl','serverName','studentId','studentName','students'].forEach(k => localStorage.removeItem(k));
  closeOverlay(); render();
}

async function renderDay(el) {
  const d = getDayDate(state.dayOffset);
  const dateStr = fmtDate(d);
  el.innerHTML = \`
    <div class="date-bar">
      <button class="icon-btn" onclick="state.dayOffset--;render()"><svg viewBox="0 0 24 24"><path d="M15.41 7.41 14 6l-6 6 6 6 1.41-1.41L10.83 12z"/></svg></button>
      <div class="date-title">\${d.toLocaleDateString('ru-RU',{weekday:'long',day:'numeric',month:'long'})}</div>
      <button class="icon-btn" onclick="state.dayOffset++;render()"><svg viewBox="0 0 24 24"><path d="M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"/></svg></button>
    </div>
    <div class="container" id="day-list"><div class="md-card body-sm">Загрузка...</div></div>\`;
  await loadSharedHw();
  let apiLessons = [], assignments = [];
  if (state.token && state.token !== 'guest' && state.studentId) {
    try {
      if (state.authMode === 'webapi') {
        const wd = await webApiDiary(dateStr, dateStr);
        apiLessons = wd.apiLessons; assignments = wd.assignments;
      } else {
        const [cmRes, asRes] = await Promise.all([
          sgoFetch(\`\${state.serverUrl}/classmeetings?studentIds=\${state.studentId}&startDate=\${dateStr}&endDate=\${dateStr}\`),
          sgoFetch(\`\${state.serverUrl}/assignments/for-current-term?studentId=\${state.studentId}\`)
        ]);
        apiLessons = asArr(cmRes); assignments = asArr(asRes);
      }
    } catch {}
  }
  const lessons = mergeDayLessons(d, apiLessons, assignments);
  const list = document.getElementById('day-list');
  if (!lessons.length) { list.innerHTML = '<div class="md-card body-sm">На этот день уроков нет</div>'; return; }
  list.innerHTML = lessons.map(l => renderLessonCard(dateStr, l)).join('');
}

async function renderWeek(el) {
  const now = new Date();
  const monday = new Date(now);
  monday.setDate(now.getDate() - ((now.getDay() + 6) % 7) + state.weekOffset * 7);
  const sunday = new Date(monday); sunday.setDate(monday.getDate() + 6);
  const startStr = fmtDate(monday), endStr = fmtDate(sunday);
  el.innerHTML = \`
    <div class="date-bar">
      <button class="icon-btn" onclick="state.weekOffset--;render()"><svg viewBox="0 0 24 24"><path d="M15.41 7.41 14 6l-6 6 6 6 1.41-1.41L10.83 12z"/></svg></button>
      <div class="date-title">\${monday.toLocaleDateString('ru-RU',{day:'numeric',month:'short'})} – \${sunday.toLocaleDateString('ru-RU',{day:'numeric',month:'short'})}</div>
      <button class="icon-btn" onclick="state.weekOffset++;render()"><svg viewBox="0 0 24 24"><path d="M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"/></svg></button>
    </div>
    <div class="container" id="week-list"><div class="md-card body-sm">Загрузка...</div></div>\`;
  await loadSharedHw();
  let apiLessons = [], assignments = [];
  if (state.token && state.token !== 'guest' && state.studentId) {
    try {
      if (state.authMode === 'webapi') {
        const wd = await webApiDiary(startStr, endStr);
        apiLessons = wd.apiLessons; assignments = wd.assignments;
      } else {
        const [cmRes, asRes] = await Promise.all([
          sgoFetch(\`\${state.serverUrl}/classmeetings?studentIds=\${state.studentId}&startDate=\${startStr}&endDate=\${endStr}\`),
          sgoFetch(\`\${state.serverUrl}/assignments/for-current-term?studentId=\${state.studentId}\`)
        ]);
        apiLessons = asArr(cmRes); assignments = asArr(asRes);
      }
    } catch {}
  }
  const names = {1:'Понедельник',2:'Вторник',3:'Среда',4:'Четверг',5:'Пятница',6:'Суббота'};
  document.getElementById('week-list').innerHTML = [1,2,3,4,5,6].map(dow => {
    const d = new Date(monday); d.setDate(monday.getDate() + dow - 1);
    const dateStr = fmtDate(d);
    const lessons = mergeDayLessons(d, apiLessons, assignments);
    const open = state.expandedDay === dow;
    return \`<div>
      <div class="week-day-hdr" onclick="state.expandedDay=(state.expandedDay===\${dow}?0:\${dow});render()">
        <div>
          <div style="font-weight:600;font-size:14px;color:\${dateStr===fmtDate(now)?'var(--md-primary)':'var(--md-on-surface)'}">\${names[dow]}, \${d.toLocaleDateString('ru-RU',{day:'numeric',month:'short'})}</div>
          <div class="body-sm">\${lessons.length} ур.</div>
        </div>
        <span>\${open ? '▲' : '▼'}</span>
      </div>
      \${open ? lessons.map(l => renderLessonCard(dateStr, l)).join('') : ''}
    </div>\`;
  }).join('');
}

async function renderWork(el) {
  if (!state.token || state.token === 'guest' || !state.studentId) {
    el.innerHTML = '<div class="container"><div class="md-card body-sm">Войдите через меню (☰) для загрузки Д/З из СГО.</div></div>';
    return;
  }
  el.innerHTML = \`
    <div class="filter-row">
      <button class="filter-chip \${state.workStatus!=='all'||state.workDate!=='all'||state.workSubject?'selected':''}" onclick="openWorkFilters()">⚙ Фильтры</button>
      <button class="filter-chip \${state.onlyHw?'selected':''}" onclick="state.onlyHw=!state.onlyHw;render()">Только ДЗ</button>
    </div>
    <div class="container" id="work-list"><div class="md-card body-sm">Загрузка...</div></div>\`;
  try {
    let items = [];
    if (state.authMode === 'webapi') {
      const w0 = fmtDate(getDayDate(-((new Date().getDay()+6)%7)));
      const w1End = fmtDate(getDayDate(-((new Date().getDay()+6)%7) + 13));
      const [d0, past] = await Promise.all([
        webApiDiary(w0, w1End),
        webApiCall(\`student/diary/pastMandatory?studentId=\${state.studentId}&weekStart=\${w0}&weekEnd=\${w1End}\`).catch(() => [])
      ]);
      const pastArr = asArr(past).map(p => ({
        id: p.id, assignmentId: p.id, subjectName: p.subjectName,
        assignmentName: p.assignmentName, dueDate: (p.dueDate||'').slice(0,10),
        weight: p.weight || 10, result: null, duty: true
      }));
      const seen = new Set();
      items = [...d0.assignments, ...pastArr].filter(x => {
        if (!x.id || seen.has(x.id)) return false;
        seen.add(x.id);
        return !state.onlyHw || (x.typeName||'').toLowerCase().includes('домаш');
      });
    } else {
      const url = \`\${state.serverUrl}/assignments/for-current-term?studentId=\${state.studentId}\` + (state.onlyHw ? '&onlyHomeWorks=true' : '');
      items = asArr(await sgoFetch(url));
    }
    window._lastWorkItems = items;
    const today = fmtDate(new Date());
    const weekLater = fmtDate(getDayDate(7));
    const filtered = items.filter(x => {
      const d = (x.dueDate || x.date || '').slice(0,10);
      const hasMark = x.result && x.result !== 0;
      const stOk = state.workStatus==='all' || (state.workStatus==='none'&&!hasMark&&!x.duty) || (state.workStatus==='graded'&&hasMark) || (state.workStatus==='duty'&&x.duty);
      const dtOk = state.workDate==='all' || (state.workDate==='today'&&d===today) || (state.workDate==='week'&&d>=today&&d<=weekLater) || (state.workDate==='past'&&d<today);
      const sbOk = !state.workSubject || x.subjectName === state.workSubject;
      return stOk && dtOk && sbOk;
    });
    const up = filtered.filter(x => (x.dueDate||x.date||'').slice(0,10) >= today).sort((a,b)=>(a.dueDate||'').localeCompare(b.dueDate||''));
    const past = filtered.filter(x => (x.dueDate||x.date||'').slice(0,10) < today).sort((a,b)=>(b.dueDate||'').localeCompare(a.dueDate||''));
    const card = x => {
      const id = x.assignmentId || x.id;
      const title = state.workOverrides[id] || x.assignmentName || x.name || '';
      return \`<div class="md-card" onclick="openWorkSheet(\${id})">
        <div class="row">
          <div style="display:flex;gap:6px;align-items:center">
            <span class="label-md">\${x.subjectName||''}</span>
            \${x.duty ? '<span class="duty-badge">Просрочено</span>' : ''}
          </div>
          \${x.result ? \`<span class="mark-badge">\${String(x.result).replace(/\\.0$/,'')}</span>\` : ''}
        </div>
        <div class="title-md" style="margin:6px 0 4px">\${title}</div>
        <div class="body-sm">Срок: \${(x.dueDate||x.date||'').slice(0,10)} • Вес: \${x.weight||10}</div>
      </div>\`;
    };
    let html = up.map(card).join('') || '<div class="md-card body-sm">Актуальных заданий нет</div>';
    if (past.length) {
      html += \`<div class="week-day-hdr" onclick="state.showPastWork=!state.showPastWork;render()"><span>Более старые задания (\${past.length})</span><span>\${state.showPastWork?'▲':'▼'}</span></div>\`;
      if (state.showPastWork || state.workDate==='past' || state.workStatus==='duty') html += past.map(card).join('');
    }
    document.getElementById('work-list').innerHTML = html;
  } catch (e) { document.getElementById('work-list').innerHTML = '<div class="md-card body-sm">Ошибка: ' + e.message + '</div>'; }
}

function openWorkFilters() {
  const items = window._lastWorkItems || [];
  const subjs = [...new Set(items.map(x => x.subjectName).filter(Boolean))].sort();
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="sheet">
      <div class="sheet-handle"></div>
      <div class="title-md" style="font-size:20px;margin-bottom:12px">Фильтры Д/З</div>
      <div class="body-sm">Статус</div>
      <div class="filter-row" style="padding:6px 0">
        \${[['all','Все'],['none','Ничего'],['graded','Оценка'],['duty','Просрочено']].map(([k,l])=>\`<button class="filter-chip \${state.workStatus===k?'selected':''}" onclick="state.workStatus='\${k}';openWorkFilters()">\${l}</button>\`).join('')}
      </div>
      <div class="body-sm" style="margin-top:8px">Дата</div>
      <div class="filter-row" style="padding:6px 0">
        \${[['all','Все'],['today','Сегодня'],['week','7 дней'],['past','Прошедшие']].map(([k,l])=>\`<button class="filter-chip \${state.workDate===k?'selected':''}" onclick="state.workDate='\${k}';openWorkFilters()">\${l}</button>\`).join('')}
      </div>
      <div class="body-sm" style="margin-top:8px">Предмет</div>
      <div class="filter-row" style="padding:6px 0">
        <button class="filter-chip \${!state.workSubject?'selected':''}" onclick="state.workSubject=null;openWorkFilters()">Все</button>
        \${subjs.map(s=>\`<button class="filter-chip \${state.workSubject===s?'selected':''}" onclick="state.workSubject='\${s.replace(/'/g,"\\\\'")}';openWorkFilters()">\${s}</button>\`).join('')}
      </div>
      <button class="md-btn" style="width:100%;margin-top:16px" onclick="closeOverlay();render()">Применить</button>
    </div>
  </div>\`;
}

function openWorkSheet(id) {
  const x = (window._lastWorkItems || []).find(i => (i.assignmentId||i.id) === id);
  if (!x) return;
  const cur = state.workOverrides[id] || x.assignmentName || x.name || '';
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="sheet">
      <div class="sheet-handle"></div>
      <div class="title-md" style="font-size:20px">\${x.subjectName||'Задание'}</div>
      \${x.description ? \`<div class="body-sm" style="margin-top:6px">\${x.description}</div>\` : ''}
      <textarea class="md-input" id="wkOverrideIn" rows="2">\${cur}</textarea>
      <div class="row" style="margin-top:8px">
        <button class="md-btn-out" onclick="saveWorkOverride(\${id})">Сохранить Д/З</button>
        \${state.workOverrides[id] ? \`<button class="md-btn-out" onclick="delete state.workOverrides[\${id}];localStorage.setItem('workOverrides',JSON.stringify(state.workOverrides));closeOverlay();render()">Сбросить</button>\` : ''}
      </div>
      <div style="border-top:1px solid var(--md-outline-var);margin:14px 0"></div>
      <div class="title-md" style="font-size:15px">Ответ учителю в СГО</div>
      <textarea class="md-input" id="wkAnsIn" rows="2" placeholder="Текстовый ответ..."></textarea>
      <input type="file" id="wkFileIn" style="margin-top:8px;font-size:13px" />
      <div class="row" style="margin-top:12px">
        <button class="md-btn-tonal" onclick="uploadWorkFile(\${id})">Отправить файл</button>
        <button class="md-btn" onclick="sendWorkText(\${id})">Отправить текст</button>
      </div>
      <div id="wkStatus" class="label-md" style="margin-top:8px"></div>
    </div>
  </div>\`;
}

function saveWorkOverride(id) {
  const val = document.getElementById('wkOverrideIn').value.trim();
  if (val) state.workOverrides[id] = val; else delete state.workOverrides[id];
  localStorage.setItem('workOverrides', JSON.stringify(state.workOverrides));
  closeOverlay(); render();
}

async function sendWorkText(id) {
  const text = document.getElementById('wkAnsIn').value.trim();
  if (!text) return;
  document.getElementById('wkStatus').textContent = 'Отправка...';
  await sgoFetch(\`\${state.serverUrl}/assignments/\${id}/answer/text?studentId=\${state.studentId}\`, {
    method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify({text})
  });
  document.getElementById('wkStatus').textContent = 'Текстовый ответ отправлен!';
}

async function uploadWorkFile(id) {
  const f = document.getElementById('wkFileIn').files[0];
  if (!f) { document.getElementById('wkStatus').textContent = 'Выберите файл!'; return; }
  document.getElementById('wkStatus').textContent = 'Загрузка файла...';
  const fd = new FormData();
  fd.append('file', f, f.name);
  fd.append('description', f.name.slice(0,255));
  const full = \`\${state.serverUrl}/assignments/\${id}/answer/files?studentId=\${state.studentId}&lng=ru&appVersion=2.0.6\`;
  const r = await fetch('/proxy?url=' + encodeURIComponent(full), {
    method: 'POST', headers: {'Authorization': 'Bearer ' + state.token}, body: fd
  });
  document.getElementById('wkStatus').textContent = r.ok ? 'Файл отправлен учителю!' : 'Ошибка HTTP ' + r.status;
}

async function renderResults(el) {
  if (!state.token || state.token === 'guest' || !state.studentId) {
    el.innerHTML = '<div class="container"><div class="md-card body-sm">Войдите через меню (☰), чтобы увидеть итоги.</div></div>';
    return;
  }
  el.innerHTML = '<div class="container"><div class="md-card body-sm">Загрузка итогов...</div></div>';
  try {
    if (state.authMode === 'webapi') {
      const rep = await webApiCall(\`reports/studenttotal\`, { method: 'POST', payload: { selectedData: [{ filterId: 'SID', filterValue: String(state.studentId) }] } }).catch(() => null);
      if (!rep || (!rep.data && !Array.isArray(rep))) {
        el.innerHTML = '<div class="container"><div class="md-card body-sm">Итоговые оценки в WebAPI-режиме скрыты настройками школы, используйте текущие оценки в «День» и «Д/З».</div></div>';
        return;
      }
      el.innerHTML = '<div class="container"><div class="md-card">' + (rep.html || '<div class="body-sm">Отчёт загружен</div>') + '</div></div>';
      return;
    }
    const edus = asArr(await sgoFetch(\`\${state.serverUrl}/education?studentId=\${state.studentId}\`));
    const ed = edus.find(e => !e.isAddSchool) || edus[0];
    const syId = ed?.schoolyear?.id || ed?.schoolYearId;
    const [subjs, terms, totals] = await Promise.all([
      sgoFetch(\`\${state.serverUrl}/subjects?studentId=\${state.studentId}&schoolYearId=\${syId}\`),
      sgoFetch(\`\${state.serverUrl}/terms?studentId=\${state.studentId}&schoolYearId=\${syId}\`),
      sgoFetch(\`\${state.serverUrl}/totals?studentId=\${state.studentId}&schoolYearId=\${syId}\`)
    ]);
    const sMap = {}; asArr(subjs).forEach(s => sMap[s.id||s.subjectId] = s.name);
    const termsArr = asArr(terms);
    window._termsArr = termsArr;
    const curTermIdx = Math.max(0, termsArr.findIndex(t => t.isCurrent));
    const curTermId = termsArr[curTermIdx]?.id || termsArr[curTermIdx]?.termId;
    const tList = asArr(totals).filter(t => t.subjectName || sMap[t.subjectId])
      .sort((a,b) => (a.subjectName||sMap[a.subjectId]||'').localeCompare(b.subjectName||sMap[b.subjectId]||''));

    const avgMap = {};
    if (curTermId) {
      await Promise.all(tList.map(async t => {
        try {
          const p = await sgoFetch(\`\${state.serverUrl}/analytics/subject-performance?studentId=\${state.studentId}&subjectId=\${t.subjectId}&termId=\${curTermId}\`);
          if (p?.averageMark != null) avgMap[t.subjectId] = p.averageMark;
        } catch {}
      }));
    }

    el.innerHTML = \`<div class="container"><div class="md-card" style="padding:10px 12px">
      <div class="body-sm" style="margin-bottom:6px">1–4 четв. • Экзамен • Итог (нажми на четверть)</div>
      <table><tr><th>Предмет</th><th>1ч</th><th>2ч</th><th>3ч</th><th>4ч</th><th>Экз</th><th>Итог</th></tr>
      \${tList.map(t => {
        const sName = t.subjectName || sMap[t.subjectId];
        const tm = t.termTotals || t.termMarks || [];
        return \`<tr><td>\${sName}</td>\${[0,1,2,3].map(i=>{
          const m = tm[i]?.mark;
          const isAvg = !m && i === curTermIdx && avgMap[t.subjectId] != null;
          const val = m || (isAvg ? avgMap[t.subjectId].toFixed(2).replace('.',',') : '—');
          return \`<td onclick="openTermSimulator(\${t.subjectId},'\${sName.replace(/'/g,"\\\\'")}',\${i})" style="cursor:pointer;color:\${isAvg?'var(--md-on-surface-var)':(m?'var(--md-primary)':'var(--md-outline)')};font-weight:\${m?'600':'400'}">\${val}</td>\`;
        }).join('')}<td>\${t.examMark||'—'}</td><td><b>\${t.finalMark||t.yearMark||'—'}</b></td></tr>\`;
      }).join('')}
    </table></div></div>\`;
  } catch (e) { el.innerHTML = '<div class="container"><div class="md-card body-sm">Ошибка: ' + e.message + '</div></div>'; }
}

async function openTermSimulator(subjectId, subjectName, termIdx) {
  const term = (window._termsArr || [])[termIdx];
  const termId = term?.id || term?.termId;
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()"><div class="sheet"><div class="sheet-handle"></div><div class="title-md">\${subjectName} • \${term?.name || (termIdx+1)+' четв.'}</div><div id="simBody" class="body-sm" style="margin-top:12px">Загрузка оценок...</div></div></div>\`;
  let entries = [];
  try {
    if (termId) {
      const p = await sgoFetch(\`\${state.serverUrl}/analytics/subject-performance?studentId=\${state.studentId}&subjectId=\${subjectId}&termId=\${termId}\`);
      const arr = [...(p?.marks||[]), ...(p?.results||[])];
      entries = arr.map((m,i) => ({ id: i+1, m: parseInt(String(m.mark||m.value||m.result)), w: m.weight||10, t: m.assignmentName||m.assignmentTypeName||'Оценка', d: (m.date||m.assignmentDate||'').slice(0,10), fake: false })).filter(x => !isNaN(x.m));
    }
    if (!entries.length) {
      const all = asArr(await sgoFetch(\`\${state.serverUrl}/assignments/for-current-term?studentId=\${state.studentId}\`));
      entries = all.filter(a => a.subjectId === subjectId && a.result && a.result !== 0)
        .map((a,i) => ({ id: i+1, m: parseInt(String(a.result)), w: a.weight||10, t: a.assignmentName||a.name||'Задание', d: (a.dueDate||a.date||'').slice(0,10), fake: false })).filter(x => !isNaN(x.m));
    }
  } catch {}
  window._simReal = entries;
  window._simWork = [...entries];
  window._simFakeMode = false;
  window._simW = entries[0]?.w || 10;
  renderSimBody();
}

function calcAvg(list) {
  const tw = list.reduce((s,x)=>s+x.w, 0);
  if (!tw) return null;
  return list.reduce((s,x)=>s+x.m*x.w, 0) / tw;
}

function renderSimBody() {
  const realAvg = calcAvg(window._simReal);
  const fakeAvg = calcAvg(window._simWork);
  const weights = [...new Set([...window._simReal.map(x=>x.w), 10, 20, 30, 50])].sort((a,b)=>a-b);
  document.getElementById('simBody').innerHTML = \`
    <div class="md-card" style="background:var(--md-surface-high)">
      <div class="row">
        <div><div class="body-sm">Текущий</div><div class="title-md">\${realAvg!=null ? realAvg.toFixed(2)+' (итог '+Math.round(realAvg)+')' : '—'}</div></div>
        \${window._simFakeMode ? \`<div style="text-align:right"><div class="label-md">С фейк-правкой</div><div class="title-md" style="color:var(--md-primary)">\${fakeAvg!=null ? fakeAvg.toFixed(2)+' (итог '+Math.round(fakeAvg)+')' : '—'}</div></div>\` : ''}
      </div>
    </div>
    \${!window._simFakeMode ? \`<button class="md-btn" style="width:100%;margin-bottom:12px" onclick="window._simFakeMode=true;renderSimBody()">Узнать возможную</button>\` : \`
      <div class="filter-row" style="padding:4px 0">
        \${weights.map(w=>\`<button class="filter-chip \${window._simW===w?'selected':''}" onclick="window._simW=\${w};renderSimBody()">вес \${w}</button>\`).join('')}
      </div>
      <div class="row" style="margin:8px 0 12px">
        \${[5,4,3,2].map(g=>\`<button class="md-btn" style="flex:1" onclick="window._simWork.unshift({id:Date.now()+Math.random(),m:\${g},w:window._simW,t:'Фейк-оценка',d:'сейчас',fake:true});renderSimBody()">+\${g}</button>\`).join('')}
      </div>
      <button class="md-btn-out" style="width:100%;margin-bottom:12px" onclick="window._simWork=[...window._simReal];renderSimBody()">Сбросить</button>
    \`}
    \${window._simWork.map((e,idx)=>\`<div class="row" style="padding:8px 0;border-bottom:1px solid var(--md-outline-var)">
      <span class="mark-badge" style="\${e.fake?'background:var(--md-tert-cont);color:var(--md-on-tert-cont)':''}">\${e.m}</span>
      <div style="flex:1;padding:0 8px"><div>\${e.t}</div><div class="body-sm">вес \${e.w} • \${e.d}</div></div>
      \${window._simFakeMode ? \`<button class="icon-btn" onclick="window._simWork.splice(\${idx},1);renderSimBody()">✕</button>\` : ''}
    </div>\`).join('')}
  \`;
}

async function renderMail(el) {
  if (!state.token || state.token === 'guest' || !state.studentId) {
    el.innerHTML = '<div class="container"><div class="md-card body-sm">Войдите через меню (☰), чтобы читать сообщения.</div></div>';
    return;
  }
  el.innerHTML = '<div class="filter-row">' +
    [['INBOX','Входящие'],['SENT','Отправленные'],['DELETED','Удалённые']].map(([k,l])=>\`<button class="filter-chip \${state.mailBox===k?'selected':''}" onclick="state.mailBox='\${k}';render()">\${l}</button>\`).join('') +
    '</div><div class="container" id="mail-list"><div class="md-card body-sm">Загрузка...</div></div>';
  try {
    let items = [];
    if (state.authMode === 'webapi') {
      if (state.mailBox === 'INBOX') {
        const anns = await webApiCall('announcements').catch(() => []);
        items = asArr(anns).map(a => ({ id: a.id, subject: a.name, text: a.description, sent: a.postDate, author: { name: a.author?.fio || 'Объявление' }, read: true }));
      }
    } else {
      const res = await sgoFetch(\`\${state.serverUrl}/mail/messages?userId=\${state.studentId}&boxType=\${state.mailBox}&page=1&pageSize=27&expand=text&expand=subject&expand=author&OrderInfo.Field=Sent&OrderInfo.Ascending=false\`);
      items = asArr(res);
    }
    window._mailItems = items;
    document.getElementById('mail-list').innerHTML = items.map((m,i) => \`<div class="md-card" style="\${m.read?'':'border-left:3px solid var(--md-primary)'}" onclick="openMail(\${i})">
      <div class="row"><span class="label-md">\${m.author?.name || 'Отправитель'}</span><span class="body-sm">\${(m.sent||'').slice(0,10)}</span></div>
      <div class="title-md" style="margin:4px 0;font-weight:\${m.read?'500':'700'}">\${m.subject || '(Без темы)'}</div>
      <div class="body-sm">\${(m.text||'').replace(/<[^>]*>/g,'').slice(0,120)}</div>
    </div>\`).join('') || '<div class="md-card body-sm">Писем нет</div>';
  } catch (e) { document.getElementById('mail-list').innerHTML = '<div class="md-card body-sm">Ошибка: ' + e.message + '</div>'; }
}

function openMail(i) {
  const m = (window._mailItems || [])[i];
  if (!m) return;
  if (!m.read) { sgoFetch(\`\${state.serverUrl}/mail/messages/\${m.id}/read?userId=\${state.studentId}\`, { method: 'POST', body: '{}' }).catch(()=>{}); }
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()"><div class="sheet"><div class="sheet-handle"></div><div class="title-md" style="font-size:20px">\${m.subject||'(Без темы)'}</div><div class="label-md" style="margin:6px 0 12px">От: \${m.author?.name||'—'}</div><div style="font-size:14px;line-height:20px">\${m.text||''}</div></div></div>\`;
}

function editHw(key, subj, curVal) {
  const cur = state.localHw[key] || state.sharedHw[key] || curVal || '';
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="sheet">
      <div class="sheet-handle"></div>
      <div class="title-md" style="font-size:20px;margin-bottom:8px">Д/З: \${subj}</div>
      <textarea class="md-input" id="hwInput" rows="3" placeholder="Введите домашнее задание...">\${cur}</textarea>
      <div class="row" style="margin-top:16px">
        <button class="md-btn-out" onclick="saveHw('\${key}', false)">Себе</button>
        <button class="md-btn" onclick="saveHw('\${key}', true)">Всему классу</button>
      </div>
    </div>
  </div>\`;
}

async function saveHw(key, toClass) {
  const val = document.getElementById('hwInput').value.trim();
  if (val) state.localHw[key] = val; else delete state.localHw[key];
  localStorage.setItem('localHw', JSON.stringify(state.localHw));
  if (toClass) {
    await fetch('/homework', {
      method: 'PUT',
      headers: {'Content-Type':'application/json'},
      body: JSON.stringify({ classKey: state.classKey, hwKey: key, text: val, authorName: state.studentName || 'PWA' })
    });
    await loadSharedHw();
  }
  closeOverlay(); render();
}

function openDrawer() {
  document.getElementById('overlayRoot').innerHTML = \`<div class="drawer-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="drawer">
      <div style="padding:12px 16px">
        <div class="title-md" style="font-size:20px">\${state.studentName || 'NetSchool MD3'}</div>
        <div class="body-sm">Класс: \${state.classKey}</div>
      </div>
      \${state.students.length > 1 ? state.students.map(st => \`<button class="drawer-item \${(st.studentId||st.id)===state.studentId?'active':''}" onclick="state.studentId=\${st.studentId||st.id};state.studentName='\${(st.fullName||st.name||'').replace(/'/g,"\\\\'")}';localStorage.setItem('studentId',state.studentId);localStorage.setItem('studentName',state.studentName);closeOverlay();render()">👤 \${st.fullName||st.name}</button>\`).join('') : ''}
      <button class="drawer-item" onclick="openAuthModal()">🔑 Войти в СГО / Код класса</button>
      <button class="drawer-item" onclick="openScheduleEditor()">📅 Своё расписание (JSON)</button>
      <button class="drawer-item" onclick="state.theme=(state.theme==='dark'?'light':'dark');localStorage.setItem('theme',state.theme);applyTheme();openDrawer()">🌓 Тема: \${state.theme==='dark'?'Тёмная':'Светлая'}</button>
      <button class="drawer-item" onclick="state.palette=(state.palette==='mint'?'blue':'mint');localStorage.setItem('palette',state.palette);applyTheme();openDrawer()">🎨 Палитра: \${state.palette==='mint'?'Мятная (Material You)':'Синяя'}</button>
      <div style="flex:1"></div>
      <button class="drawer-item" onclick="logoutWeb()">🚪 Выйти</button>
      <button class="drawer-item" onclick="closeOverlay()">Закрыть</button>
    </div>
  </div>\`;
}

function openScheduleEditor() {
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="sheet">
      <div class="sheet-handle"></div>
      <div class="title-md" style="font-size:20px">Своё расписание (JSON)</div>
      <div class="row" style="margin:10px 0">
        <span>Использовать своё</span>
        <button class="filter-chip \${state.useCustomSchedule?'selected':''}" onclick="state.useCustomSchedule=!state.useCustomSchedule;localStorage.setItem('useCustomSchedule',state.useCustomSchedule);openScheduleEditor()">\${state.useCustomSchedule?'Вкл':'Выкл'}</button>
      </div>
      <textarea class="md-input" id="schJsonIn" rows="8">\${JSON.stringify(state.scheduleCfg, null, 2)}</textarea>
      <div class="row" style="margin-top:12px">
        <button class="md-btn-out" onclick="state.scheduleCfg=DEFAULT_CFG;localStorage.setItem('scheduleCfg',JSON.stringify(DEFAULT_CFG));openScheduleEditor()">Очистить</button>
        <button class="md-btn" onclick="try{state.scheduleCfg=JSON.parse(document.getElementById('schJsonIn').value);localStorage.setItem('scheduleCfg',JSON.stringify(state.scheduleCfg));closeOverlay();render();}catch(e){alert('Ошибка JSON')}">Сохранить</button>
      </div>
    </div>
  </div>\`;
}

async function openAnnouncements() {
  if (!state.token || !state.studentId) { openAuthModal(); return; }
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()"><div class="sheet"><div class="sheet-handle"></div><div class="title-md">Объявления</div><div id="annList" class="body-sm" style="margin-top:12px">Загрузка...</div></div></div>\`;
  try {
    const arr = asArr(await sgoFetch(\`\${state.serverUrl}/announcements?studentId=\${state.studentId}\`));
    document.getElementById('annList').innerHTML = arr.map(a => \`<div class="md-card"><div class="title-md">\${a.title||a.name||'Объявление'}</div><div class="body-sm" style="margin-top:6px">\${a.text||a.description||''}</div></div>\`).join('') || 'Объявлений нет';
  } catch (e) { document.getElementById('annList').textContent = 'Ошибка: ' + e.message; }
}

async function openAuthModal() {
  const endpoints = await fetch('/proxy?url=' + encodeURIComponent('https://mobile.ir-tech.ru/api/v1/mobile/parent/end-points?lng=ru&appVersion=2.0.6'))
    .then(r => r.json()).then(d => d.items || []).catch(() => []);
  document.getElementById('overlayRoot').innerHTML = \`<div class="sheet-bg" onclick="if(event.target===this)closeOverlay()">
    <div class="sheet">
      <div class="sheet-handle"></div>
      <div class="title-md" style="font-size:20px;margin-bottom:12px">Настройки и вход в СГО</div>
      <div class="body-sm">Код класса</div>
      <input class="md-input" id="ckIn" value="\${state.classKey}" />
      <div class="body-sm" style="margin-top:12px">Регион</div>
      <select class="md-input" id="regSel">\${endpoints.map(e => \`<option value="\${e.url}" \${e.name.includes('Самар')?'selected':''}>\${e.name}</option>\`).join('')}</select>
      <button class="md-btn-tonal" style="margin-top:10px;width:100%" onclick="window.open(document.getElementById('regSel').value.replace(/\\/api\\/mobile$/,'')+'/login?mobile','_blank')">1. Открыть вход СГО</button>
      <div class="body-sm" style="margin-top:12px">2. Вставьте ссылку irtech://... или pincode</div>
      <input class="md-input" id="pinIn" placeholder="irtech://mobile-app?pincode=..." />
      <div class="row" style="margin-top:16px">
        <button class="md-btn-out" onclick="closeOverlay()">Закрыть</button>
        <button class="md-btn" onclick="doLogin()">Сохранить / Войти</button>
      </div>
    </div>
  </div>\`;
}

async function doLogin() {
  state.classKey = document.getElementById('ckIn').value.trim();
  localStorage.setItem('classKey', state.classKey);
  const srv = document.getElementById('regSel').value;
  const rawPin = document.getElementById('pinIn').value.trim();
  if (rawPin) {
    let pin = rawPin;
    try { const u = new URL(rawPin.replace('irtech://','https://')); pin = u.searchParams.get('pincode') || u.searchParams.get('code') || rawPin; } catch {}
    const form = new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:device_code',
      device_code: pin, client_id: 'parent-mobile', client_secret: '04064338-13df-4747-8dea-69849f9ecdf0', appVersion: '2.0.6'
    });
    const tok = await fetch('/proxy?url=' + encodeURIComponent('https://identity.ir-tech.ru/connect/token'), {
      method: 'POST', headers: {'Content-Type':'application/x-www-form-urlencoded'}, body: form.toString()
    }).then(r => r.json());
    if (tok.access_token) {
      state.token = tok.access_token; state.refreshToken = tok.refresh_token || ''; state.serverUrl = srv;
      localStorage.setItem('token', state.token); localStorage.setItem('refreshToken', state.refreshToken); localStorage.setItem('serverUrl', srv);
      const users = await sgoFetch(srv + '/users?v=2');
      const arr = Array.isArray(users) ? users : (users.students || [users]);
      state.students = arr; localStorage.setItem('students', JSON.stringify(arr));
      const st = arr[0];
      if (st) {
        state.studentId = st.studentId || st.id;
        state.studentName = st.fullName || st.name || '';
        localStorage.setItem('studentId', state.studentId);
        localStorage.setItem('studentName', state.studentName);
      }
    }
  }
  closeOverlay(); render();
}

function closeOverlay() { document.getElementById('overlayRoot').innerHTML = ''; }
if ('serviceWorker' in navigator) navigator.serviceWorker.register('/sw.js').catch(()=>{});
(async function boot() {
  const sp = new URLSearchParams(location.search);
  const pin = sp.get('pincode');
  const srv = sp.get('srv');
  const name = sp.get('name');
  if (pin && srv) {
    history.replaceState({}, '', '/');
    state.selectedEndpoint = { url: srv, name: name || 'СГО', serverId: srv };
    render();
    const inp = document.getElementById('authPinIn');
    if (inp) { inp.value = pin; await completeRegionLogin(); }
    return;
  }
  render();
})();
</script>
</body>
</html>`;
