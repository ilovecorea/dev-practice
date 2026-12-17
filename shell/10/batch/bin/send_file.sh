#!/bin/bash
# 파일 전송 래퍼: 보낼 파일을 확인한 뒤 전송한다(실습에서는 sftp 대신 cp)
. /home/ops/work/10/batch/etc/batch.conf
BASE_DATE=$1
FILES=$(ls $OUT_DIR/*_$BASE_DATE.dat)
if [ -z "$FILES" ]; then
  echo "보낼 파일이 없습니다"
  exit 1
fi
for f in $FILES; do
  cp $f $SEND_DIR/
done
echo "전송 완료: $(echo $FILES | wc -w)건"
