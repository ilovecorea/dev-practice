#!/bin/bash
# 짧은 옵션과 긴 옵션을 함께 받는다
verbose=0
biz_date=
while [ $# -gt 0 ]; do
  case $1 in
    -d|--date)
      if [ $# -lt 2 ]; then
        echo "오류: $1 옵션에 값이 필요합니다" >&2
        exit 2
      fi
      biz_date=$2
      shift 2
      ;;
    --date=*)
      biz_date=${1#--date=}
      shift
      ;;
    -v|--verbose) verbose=1; shift ;;
    -h|--help)
      echo "사용법: $0 [-v|--verbose] [-d|--date 기준일] 파일..."
      exit 0
      ;;
    --) shift; break ;;
    -*)
      echo "오류: 알 수 없는 옵션 $1" >&2
      exit 2
      ;;
    *) break ;;
  esac
done
echo "기준일=[$biz_date] verbose=$verbose 남은 인자 $#개: $*"
