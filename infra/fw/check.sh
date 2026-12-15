#!/bin/bash
# 구간 사이 연결을 모두 점검한다. 사용법: ./check.sh
check() {   # check <출발 컨테이너> <목적지 IP> <포트> <설명>
  if out=$(docker exec "$1" nc -vz -w 2 "$2" "$3" 2>&1); then r="허용"; else
    case "$out" in *refused*) r="거부";; *) r="응답 없음";; esac; fi
  echo "$r  $4"
}
check user 10.52.0.10 80   "외부망 -> 웹 80"
check user 10.53.0.20 8080 "외부망 -> WAS 8080"
check user 10.54.0.30 1521 "외부망 -> DB 1521"
check web  10.53.0.20 8080 "DMZ 웹 -> WAS 8080"
check web  10.54.0.30 1521 "DMZ 웹 -> DB 1521"
check was  10.54.0.30 1521 "업무망 WAS -> DB 1521"
check was  10.52.0.10 80   "업무망 WAS -> 웹 80"
