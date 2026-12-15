#!/bin/bash
# WAS의 스레드 덤프를 받아 요청 처리 스레드(http-nio-8080-exec-*)를 하는 일별로 센다. 사용법: ./thread-summary.sh <컨테이너>
docker exec "$1" jcmd 1 Thread.print | awk '
  /^"http-nio-8080-exec-/ { if (name) print state; name=$1; state="기타" ; next }
  name && /borrowObject/                 { state="커넥션 대기" }
  name && /oracle\.jdbc/ && state=="기타" { state="DB 응답 대기" }
  name && /TaskQueue\.take|TaskQueue\.poll/ { state="요청 대기(유휴)" }
  name && /^$/ { print state; name="" }
' | sort | uniq -c
