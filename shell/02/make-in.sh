#!/bin/bash
# make-in.sh: 실습용 수신 폴더 in 을 처음 상태로 다시 만든다
cd ~/work/02
rm -rf in
mkdir in
touch "in/거래 내역.csv" "in/거래" "in/내역.csv" "in/지점 코드.txt"
