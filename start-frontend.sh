#!/usr/bin/env bash
# 启动前端 (HealthVcan 康复信息平台)
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT/frontend"
[ -d node_modules ] || npm install
exec npm run dev
