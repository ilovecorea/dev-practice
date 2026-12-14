#!/bin/bash
# 실습용 사설 인증기관(루트, 중간)을 만들고 서버 인증서 하나를 발급합니다.
# 사용법: ./make-ca.sh <작업 폴더>   예) ./make-ca.sh ~/crypto-lab/07
# 만든 개인 키는 작업 폴더에만 두고, 저장소에 넣지 않습니다.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
out=${1:?작업 폴더를 지정하세요}
umask 077
mkdir -p "$out"/root "$out"/inter/newcerts "$out"/server
cd "$out"

# 1. 루트 인증기관: P-384 키와 10년짜리 자체 서명 인증서
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-384 -out root/root.key
openssl req -x509 -new -key root/root.key -out root/root.pem -days 3650 \
  -subj "/C=KR/O=Lab/CN=Lab Root CA" \
  -addext "basicConstraints=critical,CA:TRUE" \
  -addext "keyUsage=critical,keyCertSign,cRLSign"

# 2. 중간 인증기관: CSR을 만들고 루트가 5년짜리 인증서를 발급
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out inter/inter.key
openssl req -new -key inter/inter.key -out inter/inter.csr -subj "/C=KR/O=Lab/CN=Lab Intermediate CA"
cat > inter/ext.cnf <<'EXT'
basicConstraints = critical, CA:TRUE, pathlen:0
keyUsage = critical, keyCertSign, cRLSign
subjectKeyIdentifier = hash
authorityKeyIdentifier = keyid
EXT
openssl x509 -req -in inter/inter.csr -CA root/root.pem -CAkey root/root.key \
  -CAcreateserial -out inter/inter.pem -days 1825 -extfile inter/ext.cnf

# 3. 중간 인증기관의 인증서 데이터베이스
cp "$here/ca.cnf" inter/ca.cnf
: > inter/index.txt
echo 1000 > inter/serial
echo 1000 > inter/crlnumber

# 4. 서버: 키와 CSR을 만들고 중간 인증기관이 90일짜리 인증서를 발급
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out server/server.key
openssl req -new -key server/server.key -out server/server.csr \
  -subj "/C=KR/O=Lab/CN=app.lab.test" \
  -addext "subjectAltName=DNS:app.lab.test,DNS:api.lab.test,IP:127.0.0.1"
(cd inter && openssl ca -batch -config ca.cnf -extensions server_cert \
  -in ../server/server.csr -out ../server/server.pem)
cat server/server.pem inter/inter.pem > server/fullchain.pem

openssl verify -CAfile root/root.pem -untrusted inter/inter.pem server/server.pem
