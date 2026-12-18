#!/usr/bin/env bash
# select-gradle-mirror.sh — 依次实测完整下载 Gradle 分发包，按「官方 → GitCode → 腾讯云」回退。
# 背景：只做 HEAD 探测时，镜像返回 2xx 但实际下载中途卡住/超时（wrapper 直接失败）；这里对
# 每个候选源真实完整下载分发包，连接超时 3 秒、60 秒内未完整下载即自动切换下一个源。
set -euo pipefail

cd "$(dirname "$0")/.."

PROPERTIES="gradle/wrapper/gradle-wrapper.properties"
if [ ! -f "$PROPERTIES" ]; then
  echo "[mirror] 找不到 $PROPERTIES" >&2
  exit 1
fi

# 从现有 distributionUrl 取分发包文件名（如 gradle-8.14-all.zip），版本升级后自动跟随，不硬编码。
CUR_URL=$(grep '^distributionUrl=' "$PROPERTIES" | sed 's/^distributionUrl=//; s/\\//g')
FILENAME=$(basename "$CUR_URL")
if [ -z "$FILENAME" ] || [ "$FILENAME" = "/" ]; then
  echo "[mirror] 无法从 $PROPERTIES 解析分发包文件名: $CUR_URL" >&2
  exit 1
fi

# 候选源前缀，顺序即优先级：官方 → GitCode 自建分发 → 腾讯云。
CANDIDATES=(
  "https://services.gradle.org/distributions/"
  "https://gitcode.com/aiverse/gradle-8.14/releases/download/8.14/"
  "https://mirrors.cloud.tencent.com/gradle/"
)

# 每个源的要求：3 秒内建立连接，60 秒内完整下载完分发包；超时或失败自动切换下一个源。
CONNECT_TIMEOUT=3
MAX_TIME=60

probe() {
  local URL="$1"
  local RESULT RC CODE BYTES TIME SPEED OK
  set +e
  RESULT=$(curl -fsSL --connect-timeout "$CONNECT_TIMEOUT" --max-time "$MAX_TIME" -o /dev/null \
    -w '%{http_code} %{size_download} %{time_total} %{speed_download}' "$URL" 2>/dev/null)
  RC=$?
  set -e
  CODE=$(printf '%s' "$RESULT" | awk '{print $1}')
  BYTES=$(printf '%s' "$RESULT" | awk '{print $2}')
  TIME=$(printf '%s' "$RESULT" | awk '{print $3}')
  SPEED=$(printf '%s' "$RESULT" | awk '{print $4}')
  CODE=${CODE:-000}; BYTES=${BYTES:-0}; TIME=${TIME:-0}; SPEED=${SPEED:-0}
  OK=$(awk -v rc="$RC" -v c="$CODE" -v b="$BYTES" 'BEGIN { print (rc == 0 && c == 200 && b > 0) ? 1 : 0 }')
  if [ "$OK" = "1" ]; then
    echo "[mirror] 探测 $URL -> HTTP $CODE, 完整下载 ${BYTES}B, 耗时 ${TIME}s, 速度 $(awk -v s="$SPEED" 'BEGIN { printf "%.2f", s / 1048576 }') MiB/s"
    return 0
  fi
  echo "[mirror] 探测 $URL -> 失败（curl 退出码 $RC, HTTP $CODE, 下载 ${BYTES}B, 耗时 ${TIME}s；要求 ${CONNECT_TIMEOUT}s 内连接且 ${MAX_TIME}s 内完整下载），尝试下一个源"
  return 1
}

pick_url=""
for PREFIX in "${CANDIDATES[@]}"; do
  URL="${PREFIX}${FILENAME}"
  if probe "$URL"; then
    pick_url="$URL"
    break
  fi
done

if [ -z "$pick_url" ]; then
  echo "[mirror] 所有候选源均无法在 ${MAX_TIME}s 内完整下载，停止构建" >&2
  exit 1
fi

# 重建配置：去掉旧 distributionUrl 行后追加选中的镜像（URL 原样写入，避免 sed 替换串解析反斜杠）。
{ grep -v '^distributionUrl=' "$PROPERTIES"; echo "distributionUrl=$pick_url"; } > "$PROPERTIES.tmp"
mv "$PROPERTIES.tmp" "$PROPERTIES"
echo "[mirror] 选用镜像: $pick_url"
grep '^distributionUrl=' "$PROPERTIES"