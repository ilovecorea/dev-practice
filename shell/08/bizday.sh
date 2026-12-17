#!/bin/bash
# 영업일 계산: 기준일(없으면 어제)과 직전, 다음 영업일을 출력한다.
# 사용: ./bizday.sh [기준일(YYYYMMDD)]
set -euo pipefail
cd "$(dirname "$0")"
HOLIDAYS=holidays.txt    # 공휴일 목록, 한 줄에 YYYYMMDD 하나

# 여덟 자리 숫자이고 실제로 있는 날짜인지 확인한다.
check_date() {
    [[ $1 =~ ^[0-9]{8}$ ]] && [ "$(date -d "$1" +%Y%m%d 2>/dev/null)" = "$1" ]
}

# 월~금(%u 1~5)이고 공휴일 목록에 없으면 영업일이다.
is_bizday() {
    [ "$(date -d "$1" +%u)" -le 5 ] && ! grep -qx "$1" "$HOLIDAYS"
}

# $1 날짜에서 $2 방향(-1 또는 +1)으로 가장 가까운 영업일을 찾는다.
near_bizday() {
    local d=$1
    d=$(date -d "$d $2 day" +%Y%m%d)
    until is_bizday "$d"; do
        d=$(date -d "$d $2 day" +%Y%m%d)
    done
    echo "$d"
}

# 목록 파일이 없으면 grep이 실패하고, 모든 평일이 영업일로 계산된다.
[ -r "$HOLIDAYS" ] || { echo "공휴일 목록 없음: $HOLIDAYS" >&2; exit 2; }

biz_date=${1:-$(date -d yesterday +%Y%m%d)}
check_date "$biz_date" || { echo "날짜 오류: $biz_date" >&2; exit 2; }

if is_bizday "$biz_date"; then kind=영업일; else kind=휴일; fi
echo "기준일      $biz_date $(date -d "$biz_date" +%a) $kind"
echo "직전 영업일 $(near_bizday "$biz_date" -1)"
echo "다음 영업일 $(near_bizday "$biz_date" +1)"
