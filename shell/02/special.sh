#!/bin/bash
# special.sh: 특수 변수 $0, $$, $! 를 출력한다
echo "스크립트 이름(\$0): $0"
echo "스크립트가 있는 디렉터리: $(dirname "$0")"
echo "이 스크립트의 PID(\$\$): $$"
sleep 60 &
echo "백그라운드 sleep의 PID(\$!): $!"
ps -o pid,ppid,comm -p "$!"
kill "$!"
