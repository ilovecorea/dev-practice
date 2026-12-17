#!/bin/bash
# 기준일을 받아 전송 제어 파일 만들기
BIZ_DATE=${1:?사용법: $0 기준일}
CNT=$(wc -l < trx.csv)
cat > "ctl_$BIZ_DATE.txt" <<EOF
FILE=trx_$BIZ_DATE.csv
COUNT=$CNT
CREATED=$(date '+%Y%m%d%H%M%S')
EOF
