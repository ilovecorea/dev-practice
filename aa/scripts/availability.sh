#!/bin/bash
# 가용률 목표를 한 달(30일)과 한 해(365일)의 허용 중단 시간으로 바꾼다.
# 사용: ./scripts/availability.sh 99 99.9 99.95 99.99
for a in "$@"; do
  awk -v a="$a" 'BEGIN {
    down = 1 - a / 100
    printf "가용률 %6s%%  월 %7.1f분  연 %6.2f시간\n", a, down * 30 * 24 * 60, down * 365 * 24
  }'
done
