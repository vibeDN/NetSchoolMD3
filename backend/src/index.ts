import { INDEX_HTML } from "./pwa";

export interface Env {
  DB: D1Database;
  OTA_ADMIN_KEY?: string;
}

interface PutHomeworkBody {
  classKey?: string;
  hwKey?: string;
  text?: string;
  authorName?: string;
}

interface PutChunkBody {
  versionCode?: number;
  chunkIndex?: number;
  dataB64?: string;
}

interface PutReleaseBody {
  versionCode?: number;
  versionName?: string;
  changelog?: string;
  totalChunks?: number;
  sizeBytes?: number;
}

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, X-Ota-Key, Authorization",
};

function jsonResponse(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      ...CORS_HEADERS,
    },
  });
}

function base64ToBytes(b64: string): Uint8Array {
  const bin = atob(b64);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) {
    bytes[i] = bin.charCodeAt(i);
  }
  return bytes;
}

function isAllowedSgoBaseUrl(baseUrl: string): boolean {
  try {
    const u = new URL(baseUrl);
    if (u.protocol !== "https:") return false;
    const h = u.hostname.toLowerCase();
    if (!h || h === "localhost" || h.endsWith(".local")) return false;
    if (/^(127\.|10\.|192\.168\.|172\.(1[6-9]|2\d|3[01])\.)/.test(h)) return false;
    return h.includes(".");
  } catch {
    return false;
  }
}

function collectCookies(existing: string, headers: Headers): string {
  const map = new Map<string, string>();
  for (const part of existing.split(";")) {
    const idx = part.indexOf("=");
    if (idx > 0) {
      map.set(part.slice(0, idx).trim(), part.slice(idx + 1).trim());
    }
  }
  const hAny = headers as unknown as { getSetCookie?: () => string[] };
  const rawList = typeof hAny.getSetCookie === "function"
    ? hAny.getSetCookie()
    : (headers.get("Set-Cookie") ? [headers.get("Set-Cookie")!] : []);
  for (const raw of rawList) {
    const first = raw.split(";")[0];
    const idx = first.indexOf("=");
    if (idx > 0) {
      map.set(first.slice(0, idx).trim(), first.slice(idx + 1).trim());
    }
  }
  return Array.from(map.entries()).map(([k, v]) => `${k}=${v}`).join("; ");
}

function md5(str: string): string {
  const utf8 = new TextEncoder().encode(str);
  const words: number[] = [];
  for (let i = 0; i < utf8.length; i++) {
    words[i >> 2] = (words[i >> 2] ?? 0) | (utf8[i] << ((i % 4) * 8));
  }
  const bitLen = utf8.length * 8;
  words[bitLen >> 5] = (words[bitLen >> 5] ?? 0) | (0x80 << (bitLen % 32));
  const totalWords = (((utf8.length + 8) >> 6) + 1) * 16;
  while (words.length < totalWords) words.push(0);
  words[totalWords - 2] = bitLen & 0xffffffff;
  words[totalWords - 1] = Math.floor(bitLen / 0x100000000);

  const add = (x: number, y: number) => (x + y) | 0;
  const rol = (x: number, c: number) => (x << c) | (x >>> (32 - c));
  const cmn = (q: number, a: number, b: number, x: number, s: number, t: number) =>
    add(rol(add(add(a, q), add(x, t)), s), b);
  const ff = (a: number, b: number, c: number, d: number, x: number, s: number, t: number) =>
    cmn((b & c) | (~b & d), a, b, x, s, t);
  const gg = (a: number, b: number, c: number, d: number, x: number, s: number, t: number) =>
    cmn((b & d) | (c & ~d), a, b, x, s, t);
  const hh = (a: number, b: number, c: number, d: number, x: number, s: number, t: number) =>
    cmn(b ^ c ^ d, a, b, x, s, t);
  const ii = (a: number, b: number, c: number, d: number, x: number, s: number, t: number) =>
    cmn(c ^ (b | ~d), a, b, x, s, t);

  let a = 1732584193, b = -271733879, c = -1732584194, d = 271733878;
  for (let i = 0; i < words.length; i += 16) {
    const oa = a, ob = b, oc = c, od = d;
    a = ff(a,b,c,d,words[i+0],7,-680876936); d = ff(d,a,b,c,words[i+1],12,-389564586); c = ff(c,d,a,b,words[i+2],17,606105819); b = ff(b,c,d,a,words[i+3],22,-1044525330);
    a = ff(a,b,c,d,words[i+4],7,-176418897); d = ff(d,a,b,c,words[i+5],12,1200080426); c = ff(c,d,a,b,words[i+6],17,-1473231341); b = ff(b,c,d,a,words[i+7],22,-45705983);
    a = ff(a,b,c,d,words[i+8],7,1770035416); d = ff(d,a,b,c,words[i+9],12,-1958414417); c = ff(c,d,a,b,words[i+10],17,-42063); b = ff(b,c,d,a,words[i+11],22,-1990404162);
    a = ff(a,b,c,d,words[i+12],7,1804603682); d = ff(d,a,b,c,words[i+13],12,-40341101); c = ff(c,d,a,b,words[i+14],17,-1502002290); b = ff(b,c,d,a,words[i+15],22,1236535329);
    a = gg(a,b,c,d,words[i+1],5,-165796510); d = gg(d,a,b,c,words[i+6],9,-1069501632); c = gg(c,d,a,b,words[i+11],14,643717713); b = gg(b,c,d,a,words[i+0],20,-373897302);
    a = gg(a,b,c,d,words[i+5],5,-701558691); d = gg(d,a,b,c,words[i+10],9,38016083); c = gg(c,d,a,b,words[i+15],14,-660478335); b = gg(b,c,d,a,words[i+4],20,-405537848);
    a = gg(a,b,c,d,words[i+9],5,568446438); d = gg(d,a,b,c,words[i+14],9,-1019803690); c = gg(c,d,a,b,words[i+3],14,-187363961); b = gg(b,c,d,a,words[i+8],20,1163531501);
    a = gg(a,b,c,d,words[i+13],5,-1444681467); d = gg(d,a,b,c,words[i+2],9,-51403784); c = gg(c,d,a,b,words[i+7],14,1735328473); b = gg(b,c,d,a,words[i+12],20,-1926607734);
    a = hh(a,b,c,d,words[i+5],4,-378558); d = hh(d,a,b,c,words[i+8],11,-2022574463); c = hh(c,d,a,b,words[i+11],16,1839030562); b = hh(b,c,d,a,words[i+14],23,-35309556);
    a = hh(a,b,c,d,words[i+1],4,-1530992060); d = hh(d,a,b,c,words[i+4],11,1272893353); c = hh(c,d,a,b,words[i+7],16,-155497632); b = hh(b,c,d,a,words[i+10],23,-1094730640);
    a = hh(a,b,c,d,words[i+13],4,681279174); d = hh(d,a,b,c,words[i+0],11,-358537222); c = hh(c,d,a,b,words[i+3],16,-722521979); b = hh(b,c,d,a,words[i+6],23,76029189);
    a = hh(a,b,c,d,words[i+9],4,-640364487); d = hh(d,a,b,c,words[i+12],11,-421815835); c = hh(c,d,a,b,words[i+15],16,530742520); b = hh(b,c,d,a,words[i+2],23,-995338651);
    a = ii(a,b,c,d,words[i+0],6,-198630844); d = ii(d,a,b,c,words[i+7],10,1126891415); c = ii(c,d,a,b,words[i+14],15,-1416354905); b = ii(b,c,d,a,words[i+5],21,-57434055);
    a = ii(a,b,c,d,words[i+12],6,1700485571); d = ii(d,a,b,c,words[i+3],10,-1894986606); c = ii(c,d,a,b,words[i+10],15,-1051523); b = ii(b,c,d,a,words[i+1],21,-2054922799);
    a = ii(a,b,c,d,words[i+8],6,1873313359); d = ii(d,a,b,c,words[i+15],10,-30611744); c = ii(c,d,a,b,words[i+6],15,-1560198380); b = ii(b,c,d,a,words[i+13],21,1309151649);
    a = ii(a,b,c,d,words[i+4],6,-145523070); d = ii(d,a,b,c,words[i+11],10,-1120210379); c = ii(c,d,a,b,words[i+2],15,718787259); b = ii(b,c,d,a,words[i+9],21,-343485551);
    a = add(a, oa); b = add(b, ob); c = add(c, oc); d = add(d, od);
  }
  return [a, b, c, d].map(n =>
    [0, 8, 16, 24].map(s => ((n >>> s) & 0xff).toString(16).padStart(2, "0")).join("")
  ).join("");
}

function isAllowedProxyTarget(targetUrl: string): boolean {
  try {
    const u = new URL(targetUrl);
    if (u.protocol !== "https:") return false;
    const host = u.hostname.toLowerCase();
    return (
      host === "mobile.ir-tech.ru" ||
      host === "identity.ir-tech.ru" ||
      u.pathname.includes("/api/mobile")
    );
  } catch {
    return false;
  }
}

const MANIFEST_JSON = JSON.stringify({
  name: "NetSchool MD3",
  short_name: "NetSchool",
  start_url: "/",
  display: "standalone",
  background_color: "#111318",
  theme_color: "#1A659E",
  icons: [
    {
      src: "/icon.svg",
      sizes: "any",
      type: "image/svg+xml",
    },
  ],
});

const ICON_SVG = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 128 128"><rect width="128" height="128" rx="28" fill="#1A659E"/><text x="64" y="82" font-size="64" font-family="sans-serif" font-weight="bold" fill="#fff" text-anchor="middle">N</text></svg>`;

const SW_JS = `
const CACHE = 'netschool-pwa-v5';
self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(['/', '/manifest.webmanifest', '/icon.svg'])));
  self.skipWaiting();
});
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET') return;
  const u = new URL(e.request.url);
  if (u.pathname.startsWith('/proxy') || u.pathname.startsWith('/ota')) return;
  e.respondWith(
    fetch(e.request).then(r => {
      const copy = r.clone();
      caches.open(CACHE).then(c => c.put(e.request, copy));
      return r;
    }).catch(() => caches.match(e.request))
  );
});
`;

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    const url = new URL(request.url);

    // --- PWA Web App ---
    if (request.method === "GET" && (url.pathname === "/" || url.pathname === "/index.html")) {
      return new Response(INDEX_HTML, {
        headers: { "Content-Type": "text/html; charset=utf-8" },
      });
    }
    if (request.method === "GET" && url.pathname === "/manifest.webmanifest") {
      return new Response(MANIFEST_JSON, {
        headers: { "Content-Type": "application/manifest+json; charset=utf-8" },
      });
    }
    if (request.method === "GET" && url.pathname === "/icon.svg") {
      return new Response(ICON_SVG, {
        headers: { "Content-Type": "image/svg+xml; charset=utf-8" },
      });
    }
    if (request.method === "GET" && url.pathname === "/sw.js") {
      return new Response(SW_JS, {
        headers: { "Content-Type": "application/javascript; charset=utf-8" },
      });
    }

    // --- SGO Login Bridge (catches irtech://mobile-app?pincode=...) ---
    if (url.pathname === "/sgo-login") {
      const target = url.searchParams.get("target") ?? "";
      const srv = url.searchParams.get("srv") ?? "";
      const sname = url.searchParams.get("name") ?? "";
      if (!target || !isAllowedProxyTarget(target)) {
        return jsonResponse({ error: "Target not allowed" }, 403);
      }
      const upstream = await fetch(target, {
        method: request.method,
        redirect: "manual",
        headers: {
          "Content-Type": request.headers.get("Content-Type") ?? "application/x-www-form-urlencoded",
          "Cookie": request.headers.get("X-Sgo-Cookie") ?? "",
        },
        body: request.method !== "GET" && request.method !== "HEAD" ? await request.arrayBuffer() : undefined,
      });
      const loc = upstream.headers.get("Location") ?? "";
      if (loc.toLowerCase().startsWith("irtech://")) {
        const parsed = new URL(loc.replace("irtech://", "https://"));
        const pin = parsed.searchParams.get("pincode") ?? parsed.searchParams.get("code") ?? "";
        if (pin) {
          const back = new URL(url.origin);
          back.searchParams.set("pincode", pin);
          if (srv) back.searchParams.set("srv", srv);
          if (sname) back.searchParams.set("name", sname);
          return Response.redirect(back.toString(), 302);
        }
      }
      if (upstream.status >= 300 && upstream.status < 400 && loc) {
        const nextUrl = new URL(loc, target).toString();
        if (isAllowedProxyTarget(nextUrl)) {
          const bridge = new URL(url.origin + "/sgo-login");
          bridge.searchParams.set("target", nextUrl);
          if (srv) bridge.searchParams.set("srv", srv);
          if (sname) bridge.searchParams.set("name", sname);
          return Response.redirect(bridge.toString(), 302);
        }
        return Response.redirect(nextUrl, 302);
      }
      const respHeaders = new Headers();
      respHeaders.set("Content-Type", upstream.headers.get("Content-Type") ?? "text/html; charset=utf-8");
      return new Response(upstream.body, { status: upstream.status, headers: respHeaders });
    }

    // --- SGO WebAPI (direct login + authenticated calls) ---
    if (url.pathname === "/sgo-webapi/form" && request.method === "GET") {
      const baseUrl = (url.searchParams.get("baseUrl") ?? "").replace(/\/+$/, "");
      if (!isAllowedSgoBaseUrl(baseUrl)) {
        return jsonResponse({ error: "Invalid baseUrl" }, 400);
      }
      const hasParams = ["pid", "cn", "sft"].some((k) => url.searchParams.has(k));
      const qs = new URLSearchParams();
      for (const k of ["cid", "sid", "pid", "cn", "sft"]) {
        const v = url.searchParams.get(k);
        if (v !== null && v !== "") qs.set(k, v);
      }
      if (hasParams) qs.set("LASTNAME", "sc");
      const target = hasParams
        ? `${baseUrl}/webapi/loginform?${qs.toString()}`
        : `${baseUrl}/webapi/prepareloginform`;
      let upstream = await fetch(target, {
        headers: { "Referer": `${baseUrl}/`, "X-Requested-With": "XMLHttpRequest" },
      });
      if (upstream.status === 405 && !hasParams) {
        upstream = await fetch(target, {
          method: "POST",
          headers: { "Referer": `${baseUrl}/`, "X-Requested-With": "XMLHttpRequest" },
        });
      }
      const text = await upstream.text();
      return new Response(text, {
        status: upstream.status,
        headers: { "Content-Type": "application/json; charset=utf-8", ...CORS_HEADERS },
      });
    }

    if (url.pathname === "/sgo-webapi/login" && request.method === "POST") {
      let body: {
        baseUrl?: string; cid?: string | number; sid?: string | number;
        pid?: string | number; cn?: string | number; sft?: string | number;
        scid?: string | number; username?: string; password?: string;
      };
      try {
        body = await request.json();
      } catch {
        return jsonResponse({ error: "Invalid JSON" }, 400);
      }
      const baseUrl = (body.baseUrl ?? "").replace(/\/+$/, "");
      if (!isAllowedSgoBaseUrl(baseUrl) || !body.username || !body.password) {
        return jsonResponse({ error: "baseUrl, username and password are required" }, 400);
      }
      let cookie = "";
      const gdRes = await fetch(`${baseUrl}/webapi/auth/getdata`, {
        method: "POST",
        headers: { "Referer": `${baseUrl}/`, "X-Requested-With": "XMLHttpRequest" },
      });
      cookie = collectCookies(cookie, gdRes.headers);
      if (!gdRes.ok) {
        return jsonResponse({ error: `Сервер СГО не отвечает (getdata HTTP ${gdRes.status})` }, 502);
      }
      const gd = (await gdRes.json()) as { lt?: string; ver?: string; salt?: string };
      const salt = gd.salt ?? "";
      const pw2 = md5(salt + md5(body.password));
      const pw = pw2.substring(0, body.password.length);

      const form = new URLSearchParams({
        LoginType: "1",
        cid: String(body.cid ?? 2),
        sid: String(body.sid ?? 0),
        pid: String(body.pid ?? 0),
        cn: String(body.cn ?? 0),
        sft: String(body.sft ?? 2),
        scid: String(body.scid ?? 0),
        UN: body.username,
        PW: pw,
        lt: String(gd.lt ?? ""),
        pw2,
        ver: String(gd.ver ?? ""),
      });

      const loginRes = await fetch(`${baseUrl}/webapi/login`, {
        method: "POST",
        headers: {
          "Content-Type": "application/x-www-form-urlencoded",
          "Referer": `${baseUrl}/`,
          "X-Requested-With": "XMLHttpRequest",
          ...(cookie ? { "Cookie": cookie } : {}),
        },
        body: form.toString(),
      });
      cookie = collectCookies(cookie, loginRes.headers);
      const loginText = await loginRes.text();
      let loginJson: { at?: string; message?: string; error?: string } = {};
      try { loginJson = JSON.parse(loginText); } catch {}
      if (!loginRes.ok || !loginJson.at) {
        return jsonResponse(
          { error: loginJson.message || loginJson.error || `Ошибка входа СГО (HTTP ${loginRes.status})` },
          401
        );
      }

      let students: Array<{ studentId?: number; nickName?: string }> = [];
      try {
        const initRes = await fetch(`${baseUrl}/webapi/student/diary/init`, {
          headers: {
            "at": loginJson.at,
            "Referer": `${baseUrl}/`,
            "X-Requested-With": "XMLHttpRequest",
            ...(cookie ? { "Cookie": cookie } : {}),
          },
        });
        if (initRes.ok) {
          const initData = (await initRes.json()) as { students?: Array<{ studentId?: number; nickName?: string }> };
          students = initData.students ?? [];
        }
      } catch {}

      return jsonResponse({
        ok: true,
        at: loginJson.at,
        cookie,
        baseUrl,
        students,
      });
    }

    if (url.pathname === "/sgo-webapi/call" && request.method === "POST") {
      let body: { baseUrl?: string; path?: string; method?: string; payload?: unknown; at?: string; cookie?: string };
      try {
        body = await request.json();
      } catch {
        return jsonResponse({ error: "Invalid JSON" }, 400);
      }
      const baseUrl = (body.baseUrl ?? "").replace(/\/+$/, "");
      const path = (body.path ?? "").replace(/^\/+/, "");
      if (!isAllowedSgoBaseUrl(baseUrl) || !path) {
        return jsonResponse({ error: "Invalid baseUrl or path" }, 400);
      }
      const reqHeaders: Record<string, string> = {
        "Referer": `${baseUrl}/`,
        "X-Requested-With": "XMLHttpRequest",
      };
      if (body.at) reqHeaders["at"] = body.at;
      if (body.cookie) reqHeaders["Cookie"] = body.cookie;
      if (body.payload !== undefined) reqHeaders["Content-Type"] = "application/json";

      const upstream = await fetch(`${baseUrl}/webapi/${path}`, {
        method: body.method ?? "GET",
        headers: reqHeaders,
        body: body.payload !== undefined ? JSON.stringify(body.payload) : undefined,
      });
      const text = await upstream.text();
      return new Response(text, {
        status: upstream.status,
        headers: {
          "Content-Type": upstream.headers.get("Content-Type") ?? "application/json; charset=utf-8",
          ...CORS_HEADERS,
        },
      });
    }

    // --- CORS Proxy for NetSchool PWA ---
    if (url.pathname === "/proxy") {
      const target = url.searchParams.get("url") ?? "";
      if (!isAllowedProxyTarget(target)) {
        return jsonResponse({ error: "Target not allowed" }, 403);
      }
      const headers = new Headers();
      const auth = request.headers.get("Authorization");
      const ct = request.headers.get("Content-Type");
      if (auth) headers.set("Authorization", auth);
      if (ct) headers.set("Content-Type", ct);
      const upstream = await fetch(target, {
        method: request.method,
        headers,
        body: request.method !== "GET" && request.method !== "HEAD" ? await request.arrayBuffer() : undefined,
      });
      const respHeaders = new Headers(CORS_HEADERS);
      respHeaders.set("Content-Type", upstream.headers.get("Content-Type") ?? "application/json; charset=utf-8");
      return new Response(upstream.body, { status: upstream.status, headers: respHeaders });
    }

    if (request.method === "GET" && url.pathname === "/health") {
      return jsonResponse({ ok: true });
    }

    if (request.method === "GET" && url.pathname === "/homework") {
      const classKey = (url.searchParams.get("classKey") ?? "").trim();
      if (!classKey) {
        return jsonResponse({ error: "classKey is required" }, 400);
      }

      const { results } = await env.DB.prepare(
        "SELECT hw_key AS hwKey, text, author_name AS authorName, updated_at AS updatedAt FROM homework_overrides WHERE class_key = ?1"
      )
        .bind(classKey)
        .all();

      return jsonResponse({ items: results ?? [] });
    }

    if (request.method === "PUT" && url.pathname === "/homework") {
      let body: PutHomeworkBody;
      try {
        body = (await request.json()) as PutHomeworkBody;
      } catch {
        return jsonResponse({ error: "Invalid JSON" }, 400);
      }

      const classKey = (body.classKey ?? "").trim();
      const hwKey = (body.hwKey ?? "").trim();
      const text = (body.text ?? "").trim();
      const authorName = (body.authorName ?? "").trim().slice(0, 64);

      if (!classKey || !hwKey) {
        return jsonResponse({ error: "classKey and hwKey are required" }, 400);
      }

      if (!text) {
        await env.DB.prepare(
          "DELETE FROM homework_overrides WHERE class_key = ?1 AND hw_key = ?2"
        )
          .bind(classKey, hwKey)
          .run();
        return jsonResponse({ ok: true, deleted: true });
      }

      const now = Date.now();
      await env.DB.prepare(
        `INSERT INTO homework_overrides (class_key, hw_key, text, author_name, updated_at)
         VALUES (?1, ?2, ?3, ?4, ?5)
         ON CONFLICT(class_key, hw_key) DO UPDATE SET
           text = excluded.text,
           author_name = excluded.author_name,
           updated_at = excluded.updated_at`
      )
        .bind(classKey, hwKey, text, authorName, now)
        .run();

      return jsonResponse({ ok: true, updatedAt: now });
    }

    // --- OTA Updates ---

    if (request.method === "GET" && url.pathname === "/ota/latest") {
      const row = await env.DB.prepare(
        "SELECT version_code AS versionCode, version_name AS versionName, changelog, size_bytes AS sizeBytes, updated_at AS updatedAt FROM ota_releases WHERE id = 1"
      ).first();
      if (!row) {
        return jsonResponse({ versionCode: 0, versionName: "0.0.0", changelog: "", sizeBytes: 0 });
      }
      return jsonResponse(row);
    }

    if (request.method === "GET" && url.pathname === "/ota/apk") {
      const rel = await env.DB.prepare(
        "SELECT version_code AS versionCode, total_chunks AS totalChunks, size_bytes AS sizeBytes FROM ota_releases WHERE id = 1"
      ).first<{ versionCode: number; totalChunks: number; sizeBytes: number }>();

      if (!rel) {
        return jsonResponse({ error: "No OTA release" }, 404);
      }

      const { results } = await env.DB.prepare(
        "SELECT data_b64 AS dataB64 FROM ota_chunks WHERE version_code = ?1 ORDER BY chunk_index ASC"
      )
        .bind(rel.versionCode)
        .all<{ dataB64: string }>();

      const chunks = (results ?? []).map((r) => base64ToBytes(r.dataB64));
      const stream = new ReadableStream({
        start(controller) {
          for (const c of chunks) {
            controller.enqueue(c);
          }
          controller.close();
        },
      });

      return new Response(stream, {
        status: 200,
        headers: {
          "Content-Type": "application/vnd.android.package-archive",
          "Content-Disposition": `attachment; filename="NetSchoolMD3-${rel.versionCode}.apk"`,
          "Content-Length": String(rel.sizeBytes),
          ...CORS_HEADERS,
        },
      });
    }

    if (request.method === "PUT" && (url.pathname === "/ota/chunk" || url.pathname === "/ota/release")) {
      const expectedKey = env.OTA_ADMIN_KEY;
      if (expectedKey && request.headers.get("X-Ota-Key") !== expectedKey) {
        return jsonResponse({ error: "Unauthorized" }, 401);
      }

      if (url.pathname === "/ota/chunk") {
        const body = (await request.json()) as PutChunkBody;
        if (!body.versionCode || body.chunkIndex === undefined || !body.dataB64) {
          return jsonResponse({ error: "versionCode, chunkIndex, dataB64 required" }, 400);
        }
        await env.DB.prepare(
          `INSERT INTO ota_chunks (version_code, chunk_index, data_b64)
           VALUES (?1, ?2, ?3)
           ON CONFLICT(version_code, chunk_index) DO UPDATE SET data_b64 = excluded.data_b64`
        )
          .bind(body.versionCode, body.chunkIndex, body.dataB64)
          .run();
        return jsonResponse({ ok: true });
      }

      const body = (await request.json()) as PutReleaseBody;
      if (!body.versionCode || !body.versionName || !body.totalChunks || !body.sizeBytes) {
        return jsonResponse({ error: "Missing release metadata" }, 400);
      }
      await env.DB.prepare(
        `INSERT INTO ota_releases (id, version_code, version_name, changelog, total_chunks, size_bytes, updated_at)
         VALUES (1, ?1, ?2, ?3, ?4, ?5, ?6)
         ON CONFLICT(id) DO UPDATE SET
           version_code = excluded.version_code,
           version_name = excluded.version_name,
           changelog = excluded.changelog,
           total_chunks = excluded.total_chunks,
           size_bytes = excluded.size_bytes,
           updated_at = excluded.updated_at`
      )
        .bind(
          body.versionCode,
          body.versionName,
          body.changelog ?? "",
          body.totalChunks,
          body.sizeBytes,
          Date.now()
        )
        .run();
      return jsonResponse({ ok: true });
    }

    return jsonResponse({ error: "Not found" }, 404);
  },
};
