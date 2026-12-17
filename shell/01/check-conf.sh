#!/bin/bash
# check-conf.sh: 설정 파일이 없으면 멈춘다
if [ ! -f ./app.conf ]; then
  echo "app.conf가 없습니다"
  exit 1
fi
echo "설정 확인 완료"
