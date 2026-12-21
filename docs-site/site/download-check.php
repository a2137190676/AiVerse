<?php
/**
 * download-check.php — 服务端探测 GitCode Release 文件是否可访问。
 *
 * GET ?tag=<tag>&name=<file>.apk
 * 返回 {"ok":true|false,"status":<上游 HTTP 状态码>}
 * 仅允许探测本仓库固定 GitCode 地址，不接受任意 URL，避免 SSRF。
 * 2xx / 3xx（含正常静态跳转）视为可访问；403、404、超时等视为不可访问。
 */
declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, max-age=0');
header('X-Content-Type-Options: nosniff');

if (($_SERVER['REQUEST_METHOD'] ?? 'GET') !== 'GET') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'status' => 0, 'error' => 'method_not_allowed']);
    exit;
}

$tag = isset($_GET['tag']) && is_string($_GET['tag']) ? trim($_GET['tag']) : '';
$name = isset($_GET['name']) && is_string($_GET['name']) ? trim($_GET['name']) : '';

if (!preg_match('/^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$/', $tag) ||
    !preg_match('/^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$/', $name) ||
    strtolower(substr($name, -4)) !== '.apk') {
    http_response_code(400);
    echo json_encode(['ok' => false, 'status' => 0, 'error' => 'invalid_request']);
    exit;
}

$url = 'https://gitcode.com/aiverse/aiverse/releases/download/'
    . rawurlencode($tag) . '/' . rawurlencode($name);

function aiverse_probe_head(string $url): array
{
    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_NOBODY         => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HEADER         => false,
        CURLOPT_FOLLOWLOCATION => true,
        CURLOPT_MAXREDIRS      => 5,
        CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT        => 12,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_USERAGENT      => 'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36 AiVerse-DownloadCheck/1.0',
        CURLOPT_HTTPHEADER     => ['Accept: application/octet-stream,*/*;q=0.8'],
    ]);
    curl_exec($ch);
    $errno = curl_errno($ch);
    $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    curl_close($ch);
    return [$errno, $status];
}

function aiverse_probe_range(string $url): array
{
    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_NOBODY         => false,
        CURLOPT_RETURNTRANSFER => false,
        CURLOPT_FOLLOWLOCATION => true,
        CURLOPT_MAXREDIRS      => 5,
        CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT        => 12,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_RANGE          => '0-0',
        CURLOPT_USERAGENT      => 'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36 AiVerse-DownloadCheck/1.0',
        CURLOPT_HTTPHEADER     => ['Accept: application/octet-stream,*/*;q=0.8'],
        CURLOPT_WRITEFUNCTION  => static function ($ch, string $data): int {
            return strlen($data);
        },
    ]);
    curl_exec($ch);
    $errno = curl_errno($ch);
    $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    curl_close($ch);
    return [$errno, $status];
}

[$errno, $status] = aiverse_probe_head($url);

// 个别 CDN 可能不支持 HEAD，此时用 1 字节 Range GET 再确认，避免误判。
if ($errno === 0 && in_array($status, [405, 501], true)) {
    [$errno, $status] = aiverse_probe_range($url);
}

$ok = ($errno === 0 && $status >= 200 && $status < 400);
echo json_encode([
    'ok'     => $ok,
    'status' => $status,
], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);