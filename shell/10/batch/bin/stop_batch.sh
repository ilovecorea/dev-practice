#!/bin/bash
# 정산 배치 중지
. ../etc/batch.conf
PID=$(ps -ef | grep settle_job | awk '{print $2}')
kill $PID
rm -f $RUN_DIR/settle.pid
echo "중지 완료"
