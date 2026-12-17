#!/bin/bash
# bash-only.sh: POSIX sh에 없는 문법 두 가지를 쓴다
FILE_NAME=sales-20261217.csv
if [[ $FILE_NAME == *.csv ]]; then
  echo "CSV 파일입니다"
fi
source ./setenv.sh
