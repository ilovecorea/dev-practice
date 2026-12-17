#!/bin/bash
# ShellCheck 실습용: 경고가 나오도록 일부러 잘못 쓴 백업 스크립트
BASE=/home/ops/work/09

backup() {
  local today=$(date +%Y%m%d)
  cd $BASE/data
  tar czf $BASE/backup-$today.tar.gz $(ls *.csv)
  if [ $? -ne 0 ]; then
    echo "백업 실패"
    return 1
  fi
}

backup
