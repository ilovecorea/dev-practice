#!/bin/bash
# 파일 전송 래퍼: 보낼 파일을 확인한 뒤 전송한다(실습에서는 sftp 대신 cp)
set -euo pipefail
BIN_DIR=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=SCRIPTDIR/../etc/batch.conf
. "$BIN_DIR/../etc/batch.conf"
BASE_DATE=${1:?사용법: send_file.sh 기준일(YYYYMMDD)}

shopt -s nullglob
files=("$OUT_DIR"/*_"$BASE_DATE".dat)
if [ ${#files[@]} -eq 0 ]; then
  echo "보낼 파일이 없습니다(기준일 $BASE_DATE)" >&2
  exit 1
fi
for f in "${files[@]}"; do
  cp "$f" "$SEND_DIR/"
done
echo "전송 완료: ${#files[@]}건"
