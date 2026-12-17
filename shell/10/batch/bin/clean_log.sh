#!/bin/bash
# 배치 로그 정리: 7일 지난 로그는 압축하고, 전월 압축 파일은 보관 폴더로 옮긴다
cd $(dirname $0)
. ../etc/batch.conf
BASE_DATE=${1:-$(date +%Y%m%d)}
PREV_MONTH=$(( ${BASE_DATE:0:6} - 1 ))

find $LOG_DIR -name "*.log" -mtime +7 -exec gzip {} \;
mkdir -p $ARCHIVE_DIR/$PREV_MONTH
mv $LOG_DIR/*_$PREV_MONTH*.log.gz $ARCHIVE_DIR/$PREV_MONTH/
echo "로그 정리 완료(전월 $PREV_MONTH)"
