#!/usr/bin/env bash
# select-gradle-mirror.sh — 实测下载速度挑选 Gradle 分发包镜像，改写进 wrapper 配置。
# 背景：只做 HEAD 探测时，镜像返回 2xx 但实际下载中途卡住/超时（wrapper 直接失败）；这里对
# 镜像真实拉取分发包前 1 MiB 并测速。优先使用 AtomGit 自建分发，探测不通过再在其它镜像中选最快。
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

# 优先镜像：AtomGit 自建分发，真实下载探测通过即直接选用。
PRIORITY_URL="https://atomgit.com/aiverse/gradle-8.14/releases/download/8.14/${FILENAME}"

# 兜底镜像前缀：华为、腾讯、官方。优先镜像不可用时都测速后选最快的
# （GitHub Actions runner 在海外，官方源往往更快；国内网络则华为/腾讯更快）。
MIRRORS=(
  "https://mirrors.huaweicloud.com/gradle/"
  "https://mirrors.cloud.tencent.com/gradle/"
  "https://services.gradle.org/distributions/"
)

# 探测要求：最多 20 秒内真实下载到至少 256 KiB（range 请求失败忽略 range 时也按实际流量算）。
PROBE_MAX_TIME=20
PROBE_MIN_BYTES=262144
PROBE_SPEED=0

probe() {
  local URL="$1"
  local RESULT CODE BYTES SPEED OK
  RESULT=$(curl -sL --range 0-1048575 --max-time "$PROBE_MAX_TIME" -o /dev/null \
    -w '%{http_code} %{size_download} %{speed_download}' "$URL" 2>/dev/null || true)
  CODE=$(printf '%s' "$RESULT" | awk '{print $1}')
  BYTES=$(printf '%s' "$RESULT" | awk '{print $2}')
  SPEED=$(printf '%s' "$RESULT" | awk '{print $3}')
  CODE=${CODE:-000}; BYTES=${BYTES:-0}; SPEED=${SPEED:-0}
  OK=$(awk -v c="$CODE" -v b="$BYTES" -v min="$PROBE_MIN_BYTES" 'BEGIN { print ((c == 200 || c == 206) && b >= min) ? 1 : 0 }')
  if [ "$OK" = "1" ]; then
    echo "[mirror] 探测 $URL -> HTTP $CODE, ${BYTES}B, 速度 $(awk -v s="$SPEED" 'BEGIN { printf "%.2f", s / 1048576 }') MiB/s"
    PROBE_SPEED="$SPEED"
    return 0
  fi
  echo "[mirror] 探测 $URL -> HTTP $CODE, ${BYTES}B, 无效（要求 2xx 且实测下载 >= ${PROBE_MIN_BYTES}B）"
  return 1
}

pick_url=""
if probe "$PRIORITY_URL"; then
  pick_url="$PRIORITY_URL"
  echo "[mirror] 优先镜像可用，直接选用"
else
  echo "[mirror] 优先镜像不可用，改测其它镜像"
  pick_speed=0
  for PREFIX in "${MIRRORS[@]}"; do
    URL="${PREFIX}${FILENAME}"
    if probe "$URL"; then
      # speed_download 为整数比较，选最快；并列时保留先出现的
      if [ "${PROBE_SPEED%.*}" -gt "${pick_speed%.*}" ]; then
        pick_url="$URL"
        pick_speed="$PROBE_SPEED"
      fi
    fi
  done
fi

if [ -z "$pick_url" ]; then
  echo "[mirror] 所有镜像实测下载均不可用，停止构建" >&2
  exit 1
fi

# 重建配置：去掉旧 distributionUrl 行后追加选中的镜像（URL 原样写入，避免 sed 替换串解析反斜杠）。
{ grep -v '^distributionUrl=' "$PROPERTIES"; echo "distributionUrl=$pick_url"; } > "$PROPERTIES.tmp"
mv "$PROPERTIES.tmp" "$PROPERTIES"
echo "[mirror] 选用镜像: $pick_url"
grep '^distributionUrl=' "$PROPERTIES"