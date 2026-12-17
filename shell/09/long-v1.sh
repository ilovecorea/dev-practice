#!/bin/bash
# 오래 걸리는 배치(신호 처리 전): 끝날 때만 작업 폴더를 지운다
set -euo pipefail
WORK=$(mktemp -d /tmp/long.XXXXXX)
trap 'rm -rf "$WORK"; echo "정리: $WORK 삭제"' EXIT
echo "작업 폴더: $WORK (PID $$)"
for i in $(seq 1 30); do
  echo "$i" > "$WORK/step"
  sleep 1
done
