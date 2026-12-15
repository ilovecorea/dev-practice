#!/bin/sh
# 교체 실습에 쓸 새 서버 인증서(www-next)를 하나 더 만든다. make-certs.sh 를 먼저 실행해야 한다
set -e
cd "$(dirname "$0")/certs"
openssl req -newkey rsa:2048 -nodes -keyout www-next.key -out www-next.csr -subj "/C=KR/O=Lab/CN=www.lab.internal"
openssl x509 -req -in www-next.csr -CA inter.crt -CAkey inter.key -out www-next.crt -days 397 -extfile /dev/stdin <<X
subjectAltName=DNS:www.lab.internal,DNS:web1.lab.internal,DNS:web2.lab.internal
extendedKeyUsage=serverAuth
X
cat www-next.crt inter.crt > www-next-fullchain.crt
rm -f www-next.csr *.srl
