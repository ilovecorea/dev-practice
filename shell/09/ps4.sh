#!/bin/sh
# PS4 로 추적 출력에 줄 번호를 붙여 본다
n=0
for b in 0101 0102; do
  n=$((n + 1))
done
echo "n=$n"
