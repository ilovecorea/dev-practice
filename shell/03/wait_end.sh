#!/bin/bash
# 수신 완료 표시 파일(inbox/END)을 2초 간격으로 최대 3번 확인한다
try=1
until [ -f inbox/END ]; do
  if [ "$try" -ge 3 ]; then
    echo "수신 완료 파일이 없습니다" >&2
    exit 1
  fi
  echo "대기 ${try}회"
  try=$((try + 1))
  sleep 2
done
echo "수신 완료 확인"
