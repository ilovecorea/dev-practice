#!/bin/bash
# 수신 폴더에서 기준일의 지점별 거래 파일을 점검한다
# 사용법: check_recv.sh [-v] -d 기준일 수신폴더 지점코드...
. "$(dirname "$0")/lib/common.sh" || exit 1

usage() {
  echo "사용법: $(basename "$0") [-v] -d 기준일(YYYYMMDD) 수신폴더 지점코드..."
  exit "$1"
}

# 지점 파일을 확인한다. 정상이면 0, 파일이 없으면 1, 빈 파일이면 2를 돌려준다
check_branch() {
  local dir=$1 date=$2 branch=$3
  local f=$dir/txn_${date}_${branch}.csv
  [ -f "$f" ] || return 1
  [ -s "$f" ] || return 2
  return 0
}

verbose=0
biz_date=
while getopts ":d:vh" opt; do
  case $opt in
    d) biz_date=$OPTARG ;;
    v) verbose=1 ;;
    h) usage 0 ;;
    :) die "-$OPTARG 옵션에 값이 필요합니다" ;;
    \?) die "알 수 없는 옵션: -$OPTARG" ;;
  esac
done
shift $((OPTIND - 1))
if [ -z "$biz_date" ] || [ $# -lt 2 ]; then
  usage 2 >&2
fi
in_dir=$1
shift
[ -d "$in_dir" ] || die "폴더가 없습니다: $in_dir"

bad=0
for b in "$@"; do
  check_branch "$in_dir" "$biz_date" "$b"
  case $? in
    0) [ "$verbose" -eq 1 ] && log INFO "지점 $b 정상" ;;
    1) log WARN "지점 $b 파일 없음"; bad=$((bad + 1)) ;;
    2) log WARN "지점 $b 빈 파일"; bad=$((bad + 1)) ;;
  esac
done
log INFO "점검 지점 $#곳, 문제 ${bad}곳"
[ "$bad" -eq 0 ]
