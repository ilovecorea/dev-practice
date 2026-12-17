#!/bin/bash
# 오래 걸리는 배치(신호 처리 후): 신호를 받으면 정리하고 128+N 으로 끝난다
set -euo pipefail
WORK=$(mktemp -d /tmp/long.XXXXXX)
cleanup() {
  rm -rf "$WORK"
  echo "정리: $WORK 삭제"
}
on_signal() {
  echo "신호 $1 받음, 처리한 단계: $(cat "$WORK/step")"
  exit "$2"
}
trap cleanup EXIT
trap 'on_signal INT 130' INT
trap 'on_signal TERM 143' TERM
trap 'on_signal HUP 129' HUP
echo "작업 폴더: $WORK (PID $$)"
for i in $(seq 1 30); do
  echo "$i" > "$WORK/step"
  sleep 1
done
