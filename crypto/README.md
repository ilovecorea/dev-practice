# 암호화와 인증서 실습

openssl 명령과 짧은 Java 코드로 해시, 암호화, 전자 서명, 인증서, TLS를 실습하는 파일입니다.

## 준비물

- OpenSSL 4.1 이상(macOS는 `brew install openssl@4`. macOS의 `/usr/bin/openssl` 은 LibreSSL이라 옵션이 다릅니다)
- Java 25
- Python 3(2편 `ecb_image.py` 를 실행할 때)
- Docker(리눅스 서버에서 확인하는 명령을 실행할 때)

개인 키, 인증서, HMAC 키 같은 파일은 저장소에 넣지 않습니다. 실습에서 명령으로 만들어 사용합니다.

## 실행

| 폴더 | 내용 | 실행 |
| --- | --- | --- |
| `01-hash` | 파일의 SHA-256 해시값과 HMAC-SHA256 값 출력 | `java HashCheck.java <파일> <HMAC 키 문자열>` |
| `02-symmetric` | AES-256-GCM 암호화, 위변조한 암호문의 복호화 실패 확인 | `java GcmCheck.java <파일> <키 16진수 64글자> <IV 16진수 24글자>` |
| `02-symmetric` | 같은 그림을 ECB와 CBC로 암호화한 PNG 만들기 | `python3 ecb_image.py <출력 폴더>` |
| `03-rsa` | openssl로 OAEP(SHA-256) 암호화한 데이터를 Java로 복호화, MGF1 해시 설정 비교 | `java RsaOaepCheck.java <PKCS#8 DER 개인 키> <암호문 파일>` |
| `04-signature` | openssl로 만든 PKCS#1 v1.5 서명과 PSS 서명을 Java로 검증 | `java SignCheck.java <공개 키 DER> <파일> <PKCS#1 v1.5 서명> <PSS 서명>` |
| `05-ecc` | openssl로 만든 Ed25519 서명과 ECDSA 서명을 Java로 검증, P1363 형식 서명 길이 확인 | `java EccSignCheck.java <파일> <Ed25519 공개 키 DER> <Ed25519 서명> <EC 공개 키 DER> <ECDSA 서명> <EC 개인 키 DER>` |
| `07-private-ca` | 루트, 중간 인증기관을 만들고 서버 인증서 하나를 발급하는 스크립트와 openssl ca 설정 | `./make-ca.sh <작업 폴더>` |
| `09-keystore` | HTTPS 주소에 접속해 응답 코드나 인증서 오류를 원인 예외까지 출력 | `java -Djavax.net.ssl.trustStore=<p12> -Djavax.net.ssl.trustStorePassword=<비밀번호> TlsCheck.java <주소>` |
