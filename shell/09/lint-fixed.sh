#!/bin/bash
# ShellCheck 경고를 고친 백업 스크립트
BASE=/home/ops/work/09

backup() {
  local today
  today=$(date +%Y%m%d)
  cd "$BASE/data" || return
  if ! tar czf "$BASE/backup-$today.tar.gz" -- *.csv; then
    echo "백업 실패"
    return 1
  fi
}

backup
