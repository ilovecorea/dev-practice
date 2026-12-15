#!/bin/bash
# 인증서와 키를 바꾸고, 설정 검사를 통과한 웹 서버만 다시 읽게 한다. 사용법: ./replace-cert.sh <인증서 파일> <키 파일>
cp "$1" server/server.crt
cp "$2" server/server.key
for w in web1 web2; do
  if docker exec $w nginx -t >/dev/null 2>&1; then
    echo "$w: 설정 검사 통과, 다시 읽기"
    docker exec $w nginx -s reload 2>&1
  else
    echo "$w: 설정 검사 실패, 다시 읽지 않음"
    docker exec $w nginx -t 2>&1 | tail -2
  fi
done
