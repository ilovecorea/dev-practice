#!/usr/bin/env bash
# 실습용 인증기관, 브로커 인증서, 클라이언트 truststore 를 work/ 에 만든다.
set -euo pipefail
cd "$(dirname "$0")"
KT="${JAVA_HOME:?JAVA_HOME 을 지정하세요}/bin/keytool"
mkdir -p work
[ -f work/passwords.env ] || cp passwords.env.example work/passwords.env
. work/passwords.env
rm -f work/*.p12 work/*.crt work/*.csr
opt=(-storetype PKCS12 -storepass "$STORE_PASSWORD")

make_ca() {    # $1: 파일 이름, $2: 인증기관 이름
  "$KT" -genkeypair -alias ca -keyalg RSA -keysize 2048 -validity 3650 \
    -dname "CN=$2" -ext bc:c=ca:true -ext ku:c=keyCertSign \
    -keystore "work/$1.p12" "${opt[@]}"
  "$KT" -exportcert -rfc -alias ca -file "work/$1.crt" \
    -keystore "work/$1.p12" "${opt[@]}"
}
make_ca ca practice-ca
make_ca other-ca other-ca      # 브로커 인증서와 상관없는 인증기관

# 브로커 인증서. 클라이언트가 접속하는 이름을 SAN 에 적는다.
"$KT" -genkeypair -alias broker -keyalg RSA -keysize 2048 -validity 365 \
  -dname "CN=kafka-broker" -keystore work/broker.p12 "${opt[@]}"
"$KT" -certreq -alias broker -file work/broker.csr \
  -keystore work/broker.p12 "${opt[@]}"
"$KT" -gencert -alias ca -rfc -validity 365 \
  -ext "san=dns:localhost" -ext "eku=serverAuth,clientAuth" \
  -infile work/broker.csr -outfile work/broker.crt \
  -keystore work/ca.p12 "${opt[@]}"
"$KT" -importcert -noprompt -alias ca -file work/ca.crt \
  -keystore work/broker.p12 "${opt[@]}"
"$KT" -importcert -alias broker -file work/broker.crt \
  -keystore work/broker.p12 "${opt[@]}"

# 인증기관 인증서만 든 truststore. 하나는 다른 인증기관만 신뢰한다.
"$KT" -importcert -noprompt -alias ca -file work/ca.crt \
  -keystore work/truststore.p12 "${opt[@]}"
"$KT" -importcert -noprompt -alias ca -file work/other-ca.crt \
  -keystore work/other-truststore.p12 "${opt[@]}"

# 관리 명령이 쓸 접속 설정
cat > work/admin.properties <<EOF
security.protocol=SASL_SSL
sasl.mechanism=SCRAM-SHA-256
sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule \
  required username="admin" password="$ADMIN_PASSWORD";
ssl.truststore.location=/practice/work/truststore.p12
ssl.truststore.type=PKCS12
ssl.truststore.password=$STORE_PASSWORD
EOF
rm -f work/*.csr
ls work
