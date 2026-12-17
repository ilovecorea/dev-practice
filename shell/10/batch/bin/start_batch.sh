#!/bin/bash
# 정산 배치 기동
. ../etc/batch.conf
PID_FILE=$RUN_DIR/settle.pid
TODAY=$(date +%Y%m%d)

if [ -f $PID_FILE ]; then
  echo "이미 실행 중입니다(PID 파일: $PID_FILE)"
  exit 1
fi

nohup $BATCH_HOME/bin/settle_job.sh $LOG_DIR/settle_$TODAY.log > /dev/null 2>&1 &
echo $! > $PID_FILE
echo "기동 완료(PID $(cat $PID_FILE))"
