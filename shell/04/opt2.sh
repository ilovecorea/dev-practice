#!/bin/bash
# 옵션 문자열 앞에 콜론을 붙이고, 오류 메시지를 직접 출력한다
verbose=0
biz_date=
while getopts ":d:vh" opt; do
  case $opt in
    d) biz_date=$OPTARG ;;
    v) verbose=1 ;;
    h) echo "사용법: $0 [-v] [-d 기준일] 파일..."; exit 0 ;;
    :) echo "오류: -$OPTARG 옵션에 값이 필요합니다" >&2; exit 2 ;;
    \?) echo "오류: 알 수 없는 옵션 -$OPTARG" >&2; exit 2 ;;
  esac
done
shift $((OPTIND - 1))
echo "기준일=[$biz_date] verbose=$verbose 남은 인자 $#개: $*"
