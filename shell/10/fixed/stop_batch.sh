#!/bin/bash
# 정산 배치 중지
set -euo pipefail
BIN_DIR=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=SCRIPTDIR/../etc/batch.conf
. "$BIN_DIR/../etc/batch.conf"
PID_FILE=$RUN_DIR/settle.pid

if [ ! -f "$PID_FILE" ]; then
  echo "PID 파일이 없습니다(실행 중이 아님)"
  exit 0
fi
PID=$(cat "$PID_FILE")
if ! ps -p "$PID" -o args= | grep -q settle_job; then
  echo "PID $PID 는 정산 배치가 아닙니다. PID 파일만 지웁니다"
  rm -f "$PID_FILE"
  exit 0
fi

kill -TERM "$PID"
for _ in 1 2 3 4 5 6 7 8 9 10; do
  if ! kill -0 "$PID" 2>/dev/null; then
    rm -f "$PID_FILE"
    echo "중지 완료(PID $PID)"
    exit 0
  fi
  sleep 1
done
echo "10초 안에 끝나지 않았습니다(PID $PID)" >&2
exit 1
