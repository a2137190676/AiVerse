#!/usr/bin/env node
/**
 * AiVerse 发布后同步到 Cloudflare R2（aiverse-dl 桶）
 *
 * 用法（在仓库根目录，GitHub Release 已发布之后）：
 *   CF_API_TOKEN=... CF_ACCOUNT_ID=... GITHUB_TOKEN=... \
 *     node scripts/publish-r2.mjs --tag v1.0.7-rc4 --dist dist
 *
 * 可选参数：
 *   --bucket <name>   默认 aiverse-dl
 *   --repo <owner/name>  默认 yhdmgf/AiVerse
 *   --dry-run         只生成清单并打印，不上传
 *
 * 行为：
 *   1. 用 GITHUB_TOKEN 拉取最近 20 个 Releases，生成 update.json（GitHub API 兼容数组）
 *   2. 把 dist/ 里与当前 Release 资产同名的 APK 上传到
 *        releases/download/<tag>/<文件名>
 *   3. 最后上传 update.json 到桶根目录
 *   4. R2 最多保留最近 99 个版本的 APK，超过时删除最旧版本
 */

import { readFileSync, existsSync, statSync } from 'node:fs';
import { join } from 'node:path';

const args = process.argv.slice(2);
const opt = (name, fallback) => {
  const i = args.indexOf(`--${name}`);
  return i >= 0 && args[i + 1] ? args[i + 1] : fallback;
};
const hasFlag = (name) => args.includes(`--${name}`);

const TAG = opt('tag');
const DIST = opt('dist', 'dist');
const BUCKET = opt('bucket', 'aiverse-dl');
const REPO = opt('repo', 'yhdmgf/AiVerse');
const DRY = hasFlag('dry-run');
const MANIFEST_LIMIT = 20;
/** R2 中保留的版本总数上限：超过 99 个版本时删除最旧的，确保总存储不超过 10 GB 免费额度。 */
const R2_KEEP_RELEASES = 99;

const CF_TOKEN = process.env.CF_API_TOKEN;
const CF_ACCOUNT = process.env.CF_ACCOUNT_ID;
const GH_TOKEN = process.env.GITHUB_TOKEN || process.env.GH_TOKEN;

if (!TAG) {
  console.error('missing --tag (e.g. --tag v1.0.7-rc4)');
  process.exit(2);
}
if (!DRY && (!CF_TOKEN || !CF_ACCOUNT)) {
  console.error('missing CF_API_TOKEN / CF_ACCOUNT_ID');
  process.exit(2);
}

const R2_API = `https://api.cloudflare.com/client/v4/accounts/${CF_ACCOUNT}/r2/buckets/${BUCKET}/objects`;

async function gh(path) {
  const res = await fetch(`https://api.github.com${path}`, {
    headers: {
      accept: 'application/vnd.github+json',
      'user-agent': 'aiverse-publish-r2',
      ...(GH_TOKEN ? { authorization: `Bearer ${GH_TOKEN}` } : {}),
    },
  });
  if (!res.ok) throw new Error(`GitHub ${path} -> HTTP ${res.status}`);
  return res.json();
}

async function putObject(key, body, contentType) {
  const url = `${R2_API}/${key}`;
  const res = await fetch(url, {
    method: 'PUT',
    headers: {
      authorization: `Bearer ${CF_TOKEN}`,
      'content-type': contentType,
    },
    body,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`R2 PUT ${key} -> HTTP ${res.status}: ${text.slice(0, 200)}`);
  }
  const json = await res.json();
  if (!json.success) throw new Error(`R2 PUT ${key}: ${JSON.stringify(json.errors)}`);
  return json.result;
}

const R2_BUCKET_API = `https://api.cloudflare.com/client/v4/accounts/${CF_ACCOUNT}/r2/buckets/${BUCKET}`;

async function cf(method, path) {
  const res = await fetch(`${R2_BUCKET_API}${path}`, {
    method,
    headers: { authorization: `Bearer ${CF_TOKEN}` },
  });
  const json = await res.json().catch(() => ({}));
  if (!res.ok || json.success === false) {
    throw new Error(`R2 ${method} ${path} -> HTTP ${res.status}: ${JSON.stringify(json.errors ?? json).slice(0, 200)}`);
  }
  return json.result;
}

function cleanManifest(releases) {
  return releases.slice(0, MANIFEST_LIMIT).map((r) => ({
    tag_name: r.tag_name,
    name: r.name ?? null,
    body: r.body ?? '',
    prerelease: !!r.prerelease,
    draft: !!r.draft,
    published_at: r.published_at ?? null,
    assets: (r.assets || []).map((a) => ({
      name: a.name,
      size: a.size ?? 0,
      digest: a.digest ?? null,
      content_type: a.content_type ?? null,
      browser_download_url: a.browser_download_url,
    })),
  }));
}

const release = await gh(`/repos/${REPO}/releases/tags/${encodeURIComponent(TAG)}`);
const recentReleases = await gh(`/repos/${REPO}/releases?per_page=${R2_KEEP_RELEASES}`);
const manifest = cleanManifest(recentReleases);

console.log(`release ${TAG}: ${release.assets.length} asset(s), manifest ${manifest.length} release(s)`);

const uploaded = [];
for (const asset of release.assets) {
  const file = join(DIST, asset.name);
  if (!existsSync(file)) {
    console.log(`  skip (not in ${DIST}): ${asset.name}`);
    continue;
  }
  const size = statSync(file).size;
  if (asset.size && size !== asset.size) {
    console.warn(`  size mismatch for ${asset.name}: local ${size} vs github ${asset.size} (will still upload)`);
  }
  const key = `releases/download/${TAG}/${asset.name}`;
  if (DRY) {
    console.log(`  [dry-run] would upload ${key} (${size} bytes)`);
  } else {
    const body = readFileSync(file);
    const result = await putObject(key, body, asset.content_type || 'application/octet-stream');
    console.log(`  uploaded ${key} (${result.size} bytes)`);
  }
  uploaded.push(key);
}

if (DRY) {
  console.log('  [dry-run] would upload update.json, latest:', manifest[0]?.tag_name);
  process.exit(0);
}

const manifestResult = await putObject(
  'update.json',
  Buffer.from(JSON.stringify(manifest), 'utf8'),
  'application/json; charset=utf-8'
);
console.log(`update.json uploaded (${manifestResult.size} bytes), latest=${manifest[0]?.tag_name}`);

// R2 中最多保留最近 R2_KEEP_RELEASES 个版本的 APK，超过 99 个版本时清理最旧的。
const keepTags = new Set(recentReleases.slice(0, R2_KEEP_RELEASES).map((r) => r.tag_name));
if (DRY) {
  console.log(`  [dry-run] would prune old releases beyond the latest ${R2_KEEP_RELEASES} releases`);
} else {
  const objects = (await cf('GET', `/objects?prefix=releases/download/&per_page=1000`)) || [];
  let pruned = 0;
  for (const obj of objects) {
    const m = /^releases\/download\/([^/]+)\//.exec(obj.key || '');
    if (!m) continue;
    const tag = decodeURIComponent(m[1]);
    if (keepTags.has(tag)) continue;
    await cf('DELETE', `/objects/${obj.key}`);
    pruned++;
    console.log(`  pruned old object: ${obj.key}`);
  }
  console.log(`prune done: removed ${pruned} old object(s), kept ${objects.length - pruned}`);
}
console.log('done');