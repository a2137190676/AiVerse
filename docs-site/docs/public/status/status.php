<?php
/**
 * status.php — AiVerse 服务状态页数据接口。
 * GET /api/status
 * 数据来自本机 SQLite（/opt/aiverse-status/status.db），由 probe.sh 每 5 分钟写入一次。
 * 对外只暴露聚合结果，不暴露原始探测日志与内部地址。
 */

declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
header('Access-Control-Allow-Origin: https://www.aivapp.cn');

const DB_PATH   = '/opt/aiverse-status/status.db';
const CELL_SEC  = 10800;   // 3 小时一格
const CELLS     = 56;      // 7 天 = 56 格
const WINDOW    = 15 * 86400;
const MONITOR_ID = 'm-www';
const MONITOR_NAME = '官网首页 www.aivapp.cn';
const MONITOR_NAME_EN = 'Official site www.aivapp.cn';

function fail(string $msg): void {
    http_response_code(503);
    echo json_encode(['error' => $msg], JSON_UNESCAPED_UNICODE);
    exit;
}

/** 以 Asia/Shanghai 的 3 小时整点对齐，计算当前格下标 */
function cell_start(int $ts): int {
    $off = timezone_offset_get(new DateTimeZone('Asia/Shanghai'), new DateTime('@' . $ts));
    return (int)(floor(($ts + $off) / CELL_SEC) * CELL_SEC - $off);
}

try {
    $pdo = new PDO('sqlite:' . DB_PATH, null, null, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
    ]);
} catch (Throwable $e) {
    fail('db unavailable');
}

$now = time();

// 最近一次探测结果
$last = $pdo->query("SELECT ts, ok, code, ms FROM checks ORDER BY ts DESC LIMIT 1")->fetch();

// 7 天窗口内的原始探测
$from = cell_start($now) - (CELLS - 1) * CELL_SEC;
$rows = $pdo->prepare("SELECT ts, ok, code, ms FROM checks WHERE ts >= :f ORDER BY ts ASC");
$rows->execute([':f' => $from]);
$checks = $rows->fetchAll();

// 聚合到格子
$cells = [];
for ($i = 0; $i < CELLS; $i++) {
    $s = $from + $i * CELL_SEC;
    $cells[$s] = ['total' => 0, 'ok' => 0];
}
foreach ($checks as $c) {
    $s = cell_start((int)$c['ts']);
    if (isset($cells[$s])) {
        $cells[$s]['total']++;
        if ((int)$c['ok'] === 1) $cells[$s]['ok']++;
    }
}

$history = [];
$known = 0; $okTotal = 0; $allTotal = 0;
foreach ($cells as $s => $agg) {
    $status = 'UNKNOWN';
    $isKnown = $agg['total'] > 0;
    if ($isKnown) {
        $known++;
        $allTotal += $agg['total'];
        $okTotal  += $agg['ok'];
        $ratio = $agg['ok'] / $agg['total'];
        if ($agg['ok'] === 0)        $status = 'DOWN';
        elseif ($ratio < 0.98)       $status = 'DEGRADED';
        else                         $status = 'UP';
    }
    $history[] = [
        'start_ts' => $s,
        'end_ts'   => $s + CELL_SEC,
        'status'   => $status,
        'known'    => $isKnown,
    ];
}

$uptime = $allTotal > 0 ? round($okTotal / $allTotal * 100, 2) : null;
$cur = $last ? ((int)$last['ok'] === 1 ? 'UP' : 'DOWN') : 'UNKNOWN';

// 15 天内的事件：把连续失败（间隔不超过 20 分钟）合并成一次
$incidents = [];
$gf = $pdo->prepare("SELECT ts, ok, code, ms FROM checks WHERE ts >= :f ORDER BY ts ASC");
$gf->execute([':f' => $now - WINDOW]);
$gap = 20 * 60;
$run = null;
foreach ($gf->fetchAll() as $c) {
    $t = (int)$c['ts'];
    if ((int)$c['ok'] === 0) {
        if ($run === null) {
            $run = ['start' => $t, 'end' => $t, 'n' => 1, 'code' => (int)$c['code']];
        } else {
            if ($t - $run['end'] <= $gap) { $run['end'] = $t; $run['n']++; }
            else { $incidents[] = $run; $run = ['start' => $t, 'end' => $t, 'n' => 1, 'code' => (int)$c['code']]; }
        }
    } elseif ($run !== null) {
        $incidents[] = $run; $run = null;
    }
}
if ($run !== null) $incidents[] = $run;

$out = [];
$k = 0;
foreach ($incidents as $r) {
    $k++;
    $resolved = ($r['end'] < $now - $gap) ? $r['end'] : null;
    $out[] = [
        'incident_id' => 10000 + $k,
        'title'       => MONITOR_NAME . ' 探测失败',
        'title_en'    => MONITOR_NAME_EN . ' probe failed',
        'status'      => $resolved ? 'resolved' : 'open',
        'state'       => $resolved ? 'RESOLVED' : 'INVESTIGATING',
        'started_at'  => $r['start'],
        'resolved_at' => $resolved,
        'affected'    => [['monitor_id' => MONITOR_ID, 'name' => MONITOR_NAME, 'name_en' => MONITOR_NAME_EN, 'impact' => 'DOWN']],
        'updates'     => [[
            'at'    => $r['start'],
            'state' => 'INVESTIGATING',
            'body'  => '探测节点请求失败：HTTP ' . $r['code'] . '，持续 ' . $r['n'] . ' 次采样。',
        ]],
    ];
}

echo json_encode([
    'service'             => 'aiverse',
    'generated_at'        => $now,
    'data_state'          => $last ? 'live' : 'collecting',
    'timezone'            => 'Asia/Shanghai',
    'history_cell_seconds'=> CELL_SEC,
    'history_cells'       => CELLS,
    'partial'             => $known < CELLS,
    'monitors'            => [[
        'monitor_id'   => MONITOR_ID,
        'name'         => MONITOR_NAME,
        'name_en'      => MONITOR_NAME_EN,
        'status'       => $cur,
        'uptime'       => $uptime,
        'known_cells'  => $known,
        'total_cells'  => CELLS,
        'last_check_at'=> $last ? (int)$last['ts'] : null,
        'last_latency_ms' => $last ? (int)$last['ms'] : null,
        'history'      => $history,
    ]],
    'incidents'           => array_reverse($out),
    'maintenances'        => [],
], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
