#!/bin/bash
# 인자와 환경 변수에 기본값 정하기
BIZ_DATE=${1:-$(date -d yesterday +%Y%m%d)}
: "${OUT_DIR:=/tmp/out}"
SRC_DIR=${SRC_DIR:?SRC_DIR 환경 변수를 지정하세요}
echo "기준일=$BIZ_DATE 수신=$SRC_DIR 출력=$OUT_DIR 옵션=${DEBUG:+-x}"
