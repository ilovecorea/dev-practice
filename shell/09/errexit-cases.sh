#!/bin/bash
# set -e 가 멈추지 않는 경우를 차례로 실행한다
set -e

check_dir() {
  ls -d /data/in
  echo "check_dir: ls 다음 줄 실행"
}

count_err() {
  local n=$(grep -c ERROR /data/app.log)
  echo "count_err: n=[$n]"
}

echo "1) if 조건"
if ls -d /data/in; then echo "있음"; fi
echo "2) && 앞"
ls -d /data/in && echo "있음"
echo "3) if 조건에서 함수 호출"
if check_dir; then echo "check_dir 성공"; fi
echo "4) local 과 명령 치환"
count_err
echo "5) 명령 치환 안"
out=$(ls -d /data/in; echo "치환 안: ls 다음 줄 실행")
echo "out=[$out]"
echo "끝까지 실행"
