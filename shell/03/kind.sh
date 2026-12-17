#!/bin/bash
# 파일 이름의 확장자로 종류를 판정한다
for f in "$@"; do
  case $f in
    *.csv|*.CSV)    kind=거래 ;;
    *.txt)          kind=안내 ;;
    *.[Dd][Aa][Tt]) kind=원장 ;;
    *.bak|*~)       kind=백업 ;;
    *)              kind=모름 ;;
  esac
  echo "$f: $kind"
done
