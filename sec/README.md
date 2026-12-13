# 금융 서비스 보안 실습

일부러 취약하게 만든 작은 인터넷뱅킹 앱(Spring Boot 4.2, H2)을 고쳐 나간 최종 코드다. 입력값 검증, 인증과 세션, ARIA 암호화와 키 관리, 로그의 개인정보 처리, HTTPS, 로그인 요청 수 제한이 들어 있고, SpotBugs(FindSecBugs)와 OWASP Dependency-Check로 점검한다.

이 앱은 실습용이다. 이 컴퓨터(`127.0.0.1`)에서만 접속하게 설정되어 있고, 운영 환경에 그대로 쓰지 않는다.

## 준비물

- JDK 25. 빌드 도구는 포함된 Wrapper(`./gradlew`, `./mvnw`)가 내려받는다.
- `openssl`, `keytool`(JDK에 포함), `curl`

## 빌드

Gradle(`build.gradle`)과 Maven(`pom.xml`) 설정이 함께 들어 있고, 어느 쪽으로 실행해도 같은 테스트 5건과 같은 정적 분석이 실행된다. 둘 가운데 하나를 골라 쓴다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드, 테스트, 정적 분석(소명한 항목 제외) | `./gradlew build` | `./mvnw verify` |
| 2 | 정적 분석 전체 결과(빌드를 멈추지 않음) | `./gradlew build -PfullReport` | `./mvnw verify -DfullReport` |
| 3 | 라이브러리 취약점 점검 | `./gradlew dependencyCheckAnalyze` | `./mvnw dependency-check:check` |
| 4 | 폐쇄망에서 취약점 점검 | `./gradlew dependencyCheckAnalyze -PodcData=<DB 폴더>` | `./mvnw dependency-check:check -DodcData=<DB 폴더>` |
| 5 | SBOM(CycloneDX) 만들기 | `./gradlew cyclonedxDirectBom` | `./mvnw cyclonedx:makeBom` |

결과가 생기는 위치는 도구마다 다르다.

| 순번 | 결과 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 실행할 jar | `build/libs/sec-practice-0.1.0.jar` | `target/sec-practice-0.1.0.jar` |
| 2 | 정적 분석 보고서 | `build/reports/spotbugs/` | `target/spotbugsXml.xml` |
| 3 | 취약점 점검 보고서 | `build/reports/dependency-check-report.html` | `target/dependency-check-report.html` |

취약점 점검은 처음 실행할 때 NVD 데이터를 내려받으므로 시간이 오래 걸린다.

## 실행 준비

앱은 DB 비밀번호, 암호화한 데이터 키, TLS 인증서를 jar 밖의 `~/.bank-secret` 에서 읽고, 데이터 키를 푸는 KEK는 환경 변수 `BANK_CRYPTO_KEK` 로 받는다. 이 파일들은 저장소에 넣지 않으므로 처음 한 번 만든다. 아래 명령은 이 폴더에서 Maven으로 한 번 빌드한 뒤에 실행한다. Gradle만 썼으면 `BC` 줄을 `BC=$(find ~/.gradle/caches -name 'bcprov-jdk18on-1.87.jar' | head -1)` 로 바꾼다.

```bash
umask 077
mkdir -p ~/.bank-secret
openssl rand -base64 32 > ~/.bank-kek
export BANK_CRYPTO_KEK=$(cat ~/.bank-kek)
BC=$(find ~/.m2/repository -name 'bcprov-jdk18on-1.87.jar' | head -1)
cat > ~/.bank-secret/bank-secret.properties <<EOT
spring.datasource.password=$(openssl rand -base64 24)
bank.crypto.current=v1
bank.crypto.data-keys.v1=$(java -cp "$BC" tools/KeyTool.java new)
bank.crypto.index-key=$(java -cp "$BC" tools/KeyTool.java new)
EOT
KP=$(openssl rand -hex 16)
keytool -genkeypair -alias bank -keyalg EC -groupname secp256r1 -sigalg SHA256withECDSA \
    -validity 365 -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1" \
    -keystore ~/.bank-secret/bank-tls.p12 -storetype PKCS12 -storepass "$KP"
echo "server.ssl.key-store-password=$KP" >> ~/.bank-secret/bank-secret.properties
keytool -exportcert -rfc -alias bank -keystore ~/.bank-secret/bank-tls.p12 -storepass "$KP" > bank-ca.pem
```

DB는 처음 시작할 때 `data/bank.mv.db` 로 만들어지고, 별도 설정 파일의 비밀번호가 DB 비밀번호가 된다. 키를 새로 만들었으면 `data/` 폴더를 지우고 시작한다.

## 실행과 점검

```bash
export BANK_CRYPTO_KEK=$(cat ~/.bank-kek)
java -jar target/sec-practice-0.1.0.jar
```

다른 터미널에서 웹 애플리케이션 점검 스크립트를 실행한다. 테스트 고객은 `kim01`(비밀번호 `kim1234!`)과 `lee02`(비밀번호 `lee5678!`)다.

```bash
criteria/web-check.sh https://localhost:18090 bank-ca.pem
```

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `src/main` | 로그인, 계좌 조회, 연락처 변경, 거래내역 파일, 안내 문구 기능과 보안 조치 |
| 2 | `src/test` | 암호 알고리즘 시험 벡터, 키 랩 무결성, 로그인 요청 수 제한, 안내 문구 테스트 |
| 3 | `criteria` | 정적 분석 제외 필터, 취약점 소명 파일, 발견 항목 분류 스크립트, 웹 점검 스크립트 |
| 4 | `tools` | 데이터 키를 KEK로 암호화하는 `KeyTool.java`, 해시 속도를 측정하는 `HashSpeed.java` |
| 5 | `attack` | CSRF 공격을 재현하는 HTML |
| 6 | `statements` | 거래내역 파일 예제 |
