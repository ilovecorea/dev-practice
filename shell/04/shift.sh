#!/bin/bash
# 첫 인자는 기준일, 나머지는 지점 코드다
biz_date=$1
shift
echo "기준일 $biz_date, 지점 $#곳"
for b in "$@"; do echo "  지점 $b"; done
shift 5
echo "shift 5의 종료 코드 $?, 남은 인자 $#개"
