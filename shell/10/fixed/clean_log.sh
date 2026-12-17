#!/bin/bash
# 배치 로그 정리: 7일 지난 로그는 압축하고, 전월 압축 파일은 보관 폴더로 옮긴다
set -euo pipefail
BIN_DIR=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=SCRIPTDIR/../etc/batch.conf
. "$BIN_DIR/../etc/batch.conf"
BASE_DATE=${1:-$(date +%Y%m%d)}
if ! date -d "$BASE_DATE" > /dev/null 2>&1; then
  echo "기준일이 날짜가 아닙니다: $BASE_DATE" >&2
  exit 2
fi
PREV_MONTH=$(date -d "${BASE_DATE:0:6}01 -1 day" +%Y%m)

find "$LOG_DIR" -name '*.log' -mtime +7 -exec gzip {} +
mkdir -p "$ARC_DIR/$PREV_MONTH"
shopt -s nullglob
files=("$LOG_DIR"/*_"$PREV_MONTH"*.log.gz)
if [ ${#files[@]} -gt 0 ]; then
  mv "${files[@]}" "$ARC_DIR/$PREV_MONTH/"
fi
echo "로그 정리 완료(전월 $PREV_MONTH, 보관 ${#files[@]}건)"
