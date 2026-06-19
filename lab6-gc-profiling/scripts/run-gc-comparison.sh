#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

mkdir -p logs recordings

mvn -q -DskipTests package

JAR="$(find target -maxdepth 1 -name '*.jar' ! -name '*original*' | head -1)"

if [[ -z "$JAR" ]]; then
  echo "JAR не знайдено."
  exit 1
fi

for HEAP in 128m 256m 512m; do
  echo
  echo "=== Запуск із -Xmx${HEAP} ==="

  LOG_FILE="logs/gc-${HEAP}.log"
  APP_LOG="logs/app-${HEAP}.log"
  JFR_FILE="recordings/gc-${HEAP}.jfr"

  java \
    -Xms64m \
    -Xmx"${HEAP}" \
    -XX:+UseG1GC \
    -Xlog:gc*,safepoint:file="${LOG_FILE}":time,uptime,level,tags \
    -XX:StartFlightRecording=filename="${JFR_FILE}",duration=120s,settings=profile \
    -jar "$JAR" >"$APP_LOG" 2>&1 &

  PID=$!

  cleanup() {
    kill "$PID" 2>/dev/null || true
    wait "$PID" 2>/dev/null || true
  }

  trap cleanup EXIT

  echo "Очікування запуску застосунку..."
  for _ in {1..60}; do
    if curl -fsS http://localhost:8080/actuator/health >/dev/null; then
      break
    fi
    sleep 1
  done

  curl -fsS -X POST http://localhost:8080/profiling/gc/run \
    -H "Content-Type: application/json" \
    -d '{
      "cycles": 10,
      "objectsPerCycle": 10000,
      "payloadSizeKb": 4,
      "persistToDatabase": false,
      "requestGcAfterCycle": false
    }' > "logs/result-${HEAP}.json"

  cleanup
  trap - EXIT

  echo "Збережено:"
  echo "  ${LOG_FILE}"
  echo "  logs/result-${HEAP}.json"
  echo "  ${JFR_FILE}"
done

echo
echo "Порівняння завершено."
echo "Відкрийте *.jfr у Java Mission Control,"
echo "а GC-логи проаналізуйте командами:"
echo "grep -c 'Pause Young' logs/gc-128m.log"
echo "grep -c 'Pause Young' logs/gc-256m.log"
echo "grep -c 'Pause Young' logs/gc-512m.log"
