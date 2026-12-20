#!/usr/bin/env bash
# 실습용 CA와 서버 인증서를 work/ch07 에 만든다. 실습에서만 쓰고 운영에는 쓰지 않는다.
set -euo pipefail
cd "$(dirname "$0")/.."

# macOS의 /usr/bin/openssl은 LibreSSL이므로 Homebrew로 설치한 OpenSSL을 쓴다.
if [ -z "${OPENSSL:-}" ]; then
  OPENSSL=openssl
  if command -v brew > /dev/null; then OPENSSL="$(brew --prefix openssl)/bin/openssl"; fi
fi
"$OPENSSL" version

umask 077                       # 개인 키를 본인만 읽을 수 있게 만든다
rm -rf work/ch07 && mkdir -p work/ch07 && cd work/ch07

# 1) 실습용 CA: 자기 키로 서명한 루트 인증서
"$OPENSSL" req -x509 -newkey rsa:2048 -nodes -days 365 -keyout ca.key -out ca.crt \
  -subj "/C=KR/O=Lab/CN=Netty Lab CA" 2> /dev/null

# 2) 서버 인증서 발급: issue <파일 이름> <인증서의 이름(SAN)>
issue() {
  "$OPENSSL" req -new -newkey rsa:2048 -nodes -keyout "$1.key" -out "$1.csr" \
    -subj "/C=KR/O=Lab/CN=$1" 2> /dev/null
  printf 'subjectAltName=%s\nextendedKeyUsage=serverAuth\n' "$2" > "$1.ext"
  "$OPENSSL" x509 -req -in "$1.csr" -CA ca.crt -CAkey ca.key -CAcreateserial \
    -days 90 -extfile "$1.ext" -out "$1.crt" 2> /dev/null
}
issue server "DNS:localhost,IP:127.0.0.1"   # 접속 주소와 이름이 같은 인증서
issue wrong  "DNS:other.lab.test"           # 접속 주소와 이름이 다른 인증서

"$OPENSSL" verify -CAfile ca.crt server.crt wrong.crt
"$OPENSSL" x509 -in server.crt -noout -subject -issuer -enddate -ext subjectAltName
ls *.crt *.key
