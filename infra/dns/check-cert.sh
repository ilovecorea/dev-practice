#!/bin/bash
# 서버가 보내는 인증서의 주체, 발급자, 만료일, 일련번호와 받은 인증서 수를 출력한다. 사용법: ./check-cert.sh <호스트>
docker exec cli sh -c "echo | openssl s_client -connect $1:443 -servername www.lab.internal -showcerts 2>/dev/null > /tmp/s.txt
  echo \"받은 인증서 수: \$(grep -c 'BEGIN CERTIFICATE' /tmp/s.txt)\"
  openssl x509 -in /tmp/s.txt -noout -subject -issuer -enddate -serial
  openssl x509 -in /tmp/s.txt -noout -checkend 2592000 && echo '30일 안에 만료되지 않음' || echo '30일 안에 만료됨(또는 이미 만료)'"
