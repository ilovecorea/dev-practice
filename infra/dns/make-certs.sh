#!/bin/sh
# 실습용 인증서를 만든다: 루트 CA, 중간 CA, www.lab.internal 서버 인증서(만료된 것과 새것)
set -e
cd "$(dirname "$0")/certs"
S='/C=KR/O=Lab'
# 루트 CA (10년)
openssl req -x509 -newkey rsa:2048 -nodes -keyout root.key -out root.crt -days 3650 \
  -subj "$S/CN=Lab Root CA" -addext basicConstraints=critical,CA:TRUE -addext keyUsage=critical,keyCertSign,cRLSign
# 중간 CA (5년), 루트 CA가 서명
openssl req -newkey rsa:2048 -nodes -keyout inter.key -out inter.csr -subj "$S/CN=Lab Intermediate CA"
openssl x509 -req -in inter.csr -CA root.crt -CAkey root.key -out inter.crt -days 1825 \
  -extfile /dev/stdin <<X
basicConstraints=critical,CA:TRUE,pathlen:0
keyUsage=critical,keyCertSign,cRLSign
X
# 서버 인증서 두 장, 중간 CA가 서명. old 는 2026-12-01에 만료, new 는 397일
for n in old new; do
  openssl req -newkey rsa:2048 -nodes -keyout www-$n.key -out www-$n.csr -subj "$S/CN=www.lab.internal"
  if [ $n = old ]; then V="-not_before 20251201000000Z -not_after 20261201000000Z"; else V="-days 397"; fi
  openssl x509 -req -in www-$n.csr -CA inter.crt -CAkey inter.key -out www-$n.crt $V -extfile /dev/stdin <<X
subjectAltName=DNS:www.lab.internal,DNS:web1.lab.internal,DNS:web2.lab.internal
extendedKeyUsage=serverAuth
X
  cat www-$n.crt inter.crt > www-$n-fullchain.crt
done
rm -f *.csr *.srl
ls
