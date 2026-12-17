#!/bin/bash
# getopts로 -d 기준일, -v, -h 옵션을 받는다
verbose=0
biz_date=
while getopts "d:vh" opt; do
  case $opt in
    d) biz_date=$OPTARG ;;
    v) verbose=1 ;;
    h) echo "사용법: $0 [-v] [-d 기준일] 파일..."; exit 0 ;;
    *) echo "사용법: $0 [-v] [-d 기준일] 파일..." >&2; exit 2 ;;
  esac
done
echo "OPTIND=$OPTIND"
shift $((OPTIND - 1))
echo "기준일=[$biz_date] verbose=$verbose 남은 인자 $#개: $*"
