#!/bin/bash
# 실습 데이터를 처음 상태로 만든다: 폴더, 보낼 파일, 날짜가 지난 로그
cd "$HOME/work/10/batch" || exit
rm -rf log run out send archive
mkdir -p log run out send archive
printf '0101,12000\n0102,8000\n' > out/branch_20261216.dat
printf '0101,300\n0103,500\n' > "out/atm fee_20261216.dat"
for d in 20261124 20261130 20261201 20261208 20261215; do
  echo "$d 처리 기록" > "log/settle_$d.log"
  touch -d "$d 23:00" "log/settle_$d.log"
done
