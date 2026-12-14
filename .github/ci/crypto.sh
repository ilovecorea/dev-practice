#!/bin/bash
# crypto 폴더: Java 예제를 모두 컴파일하고, 2편 그림 스크립트를 실행하고, 7편 스크립트로 사설 인증기관을 만든 뒤
# 9편의 TlsCheck 로 신뢰 저장소가 있을 때와 없을 때의 접속 결과를 확인한다.
set -euo pipefail
openssl version
java -version 2>&1 | head -1

work="$(mktemp -d)"
trap '[ -n "${srv:-}" ] && kill "$srv" 2>/dev/null; rm -rf "$work"' EXIT

# 1. Java 예제 컴파일
for f in */*.java; do
  javac -d "$work/classes" "$f"
done

# 2. ECB와 CBC 그림 만들기(2편)
mkdir "$work/ecb"
python3 02-symmetric/ecb_image.py "$work/ecb"
ls "$work/ecb"

# 3. 사설 인증기관을 만들고 서버 인증서 체인을 검증
./07-private-ca/make-ca.sh "$work/ca" > /dev/null
cd "$work/ca"
openssl verify -CAfile root/root.pem -untrusted inter/inter.pem server/server.pem

# 4. TLS 서버를 띄우고 TlsCheck 로 접속
openssl s_server -accept 4433 -cert server/server.pem -key server/server.key \
  -cert_chain inter/inter.pem -www > "$work/srv.log" 2>&1 &
srv=$!
sleep 2
keytool -importcert -noprompt -alias lab-root -file root/root.pem \
  -keystore "$work/truststore.p12" -storepass changeit > /dev/null

check="$OLDPWD/09-keystore/TlsCheck.java"
without="$(java "$check" https://127.0.0.1:4433/)"
echo "$without"
grep -q "PKIX path building failed" <<< "$without"

with="$(java -Djavax.net.ssl.trustStore="$work/truststore.p12" -Djavax.net.ssl.trustStorePassword=changeit "$check" https://127.0.0.1:4433/)"
echo "$with"
[ "$with" = "HTTP 200" ]
