#!/bin/bash
# 정산 배치 기동
set -euo pipefail
BIN_DIR=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=SCRIPTDIR/../etc/batch.conf
. "$BIN_DIR/../etc/batch.conf"
PID_FILE=$RUN_DIR/settle.pid
TODAY=$(date +%Y%m%d)

is_running() {
  [ -f "$PID_FILE" ] || return 1
  ps -p "$(cat "$PID_FILE")" -o args= | grep -q settle_job
}

if is_running; then
  echo "이미 실행 중입니다(PID $(cat "$PID_FILE"))" >&2
  exit 1
fi
if [ -f "$PID_FILE" ]; then
  echo "남아 있던 PID 파일을 지웁니다(PID $(cat "$PID_FILE"))"
  rm -f "$PID_FILE"
fi

nohup "$BIN_DIR/settle_job.sh" "$LOG_DIR/settle_$TODAY.log" > /dev/null 2>&1 &
echo $! > "$PID_FILE"
sleep 1
if ! is_running; then
  echo "기동 실패" >&2
  exit 1
fi
echo "기동 완료(PID $(cat "$PID_FILE"))"
