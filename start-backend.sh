#!/usr/bin/env bash
# 启动后端 (HealthVcan 康复信息平台)
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
export JAVA_HOME="${JAVA_HOME:-/d/EclipseAdoptium/jdk-17}"
MVN="$ROOT/tools/apache-maven-3.9.9/bin/mvn"
cd "$ROOT/backend"
exec "$MVN" -Dfile.encoding=UTF-8 spring-boot:run
