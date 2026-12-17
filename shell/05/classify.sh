#!/bin/bash
# 수신 파일 이름에서 지점과 날짜를 뽑아 옮길 경로를 출력하기(옮기지는 않음)
SRC_DIR=${1:-recv}
for f in "$SRC_DIR"/*; do
  name=${f##*/}                   # 경로를 뺀 파일 이름
  base=${name%.*}                 # 확장자를 뺀 이름
  ext=${name##*.}; ext=${ext,,}   # 확장자를 소문자로
  case $base in
    TRX_????_????????) ;;
    *) echo "건너뜀: $name"; continue ;;
  esac
  br=${base:4:4}
  ymd=${base: -8}
  echo "$name -> done/${ymd:0:6}/$br/$base.$ext"
done
