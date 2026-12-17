#!/bin/bash
# local i 줄을 지우면 함수 안의 반복 변수 i가 바깥 반복의 i를 바꾼다
count_files() {
  local i
  cnt=0
  for i in 1 2 3 4 5; do
    cnt=$((cnt + 1))
  done
}
for i in 101 102 103; do
  count_files
  echo "지점 $i: ${cnt}건"
done
