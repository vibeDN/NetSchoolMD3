import fs from "node:fs";

const WORKER_URL = process.env.WORKER_URL || "https://netschool-class-hw.fokus2082.workers.dev";
const APK_PATH = process.argv[2];
const VERSION_CODE = Number(process.argv[3] || 2);
const VERSION_NAME = process.argv[4] || "1.0.1";
const CHANGELOG = process.argv[5] || "OTA-обновления, Material You виджет со скроллом, общее ДЗ класса";

if (!APK_PATH || !fs.existsSync(APK_PATH)) {
  console.error("Usage: node publish_ota.mjs <apk_path> <versionCode> <versionName> [changelog]");
  process.exit(1);
}

const buf = fs.readFileSync(APK_PATH);
const CHUNK_SIZE = 450 * 1024;
const totalChunks = Math.ceil(buf.length / CHUNK_SIZE);

for (let i = 0; i < totalChunks; i++) {
  const slice = buf.subarray(i * CHUNK_SIZE, (i + 1) * CHUNK_SIZE);
  const res = await fetch(`${WORKER_URL}/ota/chunk`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      versionCode: VERSION_CODE,
      chunkIndex: i,
      dataB64: slice.toString("base64"),
    }),
  });
  if (!res.ok) throw new Error(`Chunk ${i} failed: ${res.status} ${await res.text()}`);
  console.log(`Uploaded chunk ${i + 1}/${totalChunks}`);
}

const relRes = await fetch(`${WORKER_URL}/ota/release`, {
  method: "PUT",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    versionCode: VERSION_CODE,
    versionName: VERSION_NAME,
    changelog: CHANGELOG,
    totalChunks,
    sizeBytes: buf.length,
  }),
});
if (!relRes.ok) throw new Error(`Release failed: ${relRes.status} ${await relRes.text()}`);
console.log("Published OTA release:", VERSION_NAME, `(${VERSION_CODE}),`, buf.length, "bytes");
