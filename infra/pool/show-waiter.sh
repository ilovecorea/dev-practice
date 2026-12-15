#!/bin/bash
# 스레드 덤프 파일에서 커넥션을 기다리는 첫 번째 요청 처리 스레드의 스택을 출력한다. 사용법: ./show-waiter.sh <덤프 파일>
awk '/^"http-nio-8080-exec-/ { b="" } { b = b $0 "\n" } /^$/ { if (b ~ /borrowObject/) { printf "%s", b; exit } b="" }' "$1" | head -12
