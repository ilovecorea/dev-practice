#!/bin/bash
# 신호를 받는 시점 확인: 앞쪽은 sleep 을 그대로, 뒤쪽은 wait 로 기다린다
trap 'echo "$(date +%T) TERM 받음"; exit 143' TERM
echo "$(date +%T) 시작 (PID $$)"
if [ "${1:-}" = wait ]; then
  sleep 10 &
  wait $!
else
  sleep 10
fi
echo "$(date +%T) 끝"
