#!/usr/bin/env bash
# probe.sh — 每 5 分钟探测一次官网首页，把结果写进 SQLite。
set -uo pipefail

DB_DIR=/opt/aiverse-status
DB="$DB_DIR/status.db"
TARGET="${1:-https://www.aivapp.cn/}"
UA="AiVerse-Status-Probe/1.0 (+https://www.aivapp.cn/status)"

mkdir -p "$DB_DIR"

if [ ! -f "$DB" ]; then
  sqlite3 "$DB" "CREATE TABLE checks(id INTEGER PRIMARY KEY AUTOINCREMENT, ts INTEGER NOT NULL, ok INTEGER NOT NULL, code INTEGER NOT NULL, ms INTEGER NOT NULL, err TEXT);"
  sqlite3 "$DB" "CREATE INDEX idx_checks_ts ON checks(ts);"
  sqlite3 "$DB" "CREATE INDEX idx_checks_ok ON checks(ok, ts);"
fi

# 探测：跟随跳转，最多 15 秒，记录状态码与总耗时
OUT=$(curl -sS -o /dev/null -L --max-time 15 \
      -A "$UA" -H "Cache-Control: no-cache" \
      -w '%{http_code} %{time_total}' "$TARGET" 2>/tmp/probe.err || true)
CODE=$(echo "$OUT" | awk '{print $1}')
SEC=$(echo "$OUT" | awk '{print $2}')
ERR=$(head -c 200 /tmp/probe.err 2>/dev/null | tr '\n' ' ' | sed 's/"/\\"/g')

CODE=${CODE:-0}
MS=$(awk -v s="${SEC:-0}" 'BEGIN{printf "%d", s*1000}')
[ "$MS" -le 0 ] && MS=15000

if [ "$CODE" -ge 200 ] && [ "$CODE" -lt 400 ]; then OK=1; else OK=0; fi

NOW=$(date +%s)
sqlite3 "$DB" "INSERT INTO checks(ts,ok,code,ms,err) VALUES($NOW,$OK,$CODE,$MS,'$ERR');"

# 只保留 30 天，避免库无限增长
sqlite3 "$DB" "DELETE FROM checks WHERE ts < $NOW - 30*86400;" 2>/dev/null || true
