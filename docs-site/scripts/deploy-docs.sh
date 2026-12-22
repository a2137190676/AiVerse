#!/usr/bin/env bash
# 安全部署文档站到 www.aivapp.cn
# 规则：只新增/覆盖构建产物，绝不删除站点根目录里不属于构建产物的内容
#       （store/、*.php、api/、apk/、status/、百度验证 html、site-enhance*.js 等）。
# 仅清理 assets/ 目录里上一次构建残留的旧哈希文件。
# 先在仓库 docs-site 执行 npm run build，可在 dist 中生成完整官网静态页与文档站。
set -euo pipefail

SITE_ROOT="/var/www/html/aiverse"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="${1:-$(cd "$SCRIPT_DIR/.." && pwd)}"
DIST="$BUILD_DIR/.vitepress/dist"
STAMP="$(date +%Y%m%d-%H%M%S)"

[ -d "$DIST" ] || { echo "构建产物不存在: $DIST"; exit 1; }

echo "同步构建产物（不带 --delete）"
sudo rsync -a "$DIST/" "$SITE_ROOT/"

echo "清理 assets/ 中已不属于本次构建的旧哈希文件"
sudo rsync -a --delete "$DIST/assets/" "$SITE_ROOT/assets/"

sudo chown -R www-data:www-data "$SITE_ROOT"

echo "删除旧备份"
sudo rm -f "$HOME"/aiverse-site-backup-*.tar.gz

echo "备份当前站点 -> ~/aiverse-site-backup-$STAMP.tar.gz"
sudo tar -czf "$HOME/aiverse-site-backup-$STAMP.tar.gz" -C "$(dirname "$SITE_ROOT")" "$(basename "$SITE_ROOT")"

echo "部署完成 $STAMP"
