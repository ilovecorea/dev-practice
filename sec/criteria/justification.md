# SpotBugs 진단 결과 소명서

- 대상: sec-practice 0.1.0 (Java 25, Spring Boot 4.2.0)
- 도구: SpotBugs 4.10.5, FindSecBugs 1.14.0 (effort MAX, reportLevel LOW)
- 결과 만들기: `./gradlew -q spotbugsMain -PfullReport` 후 `sh criteria/classify.sh build/reports/spotbugs/main.xml`
- 판정: 정탐(고친다), 오탐(위험이 없음을 소명한다), 해당 없음(보안약점이 아니라 점검할 대상을 알리는 항목)
- 제외 필터: `criteria/spotbugs-exclude.xml` 의 주석 번호가 아래 소명 번호다.

| 소명 번호 | 위치 | 도구 항목 | 우선순위 | 진단 기준 | 판정 | 근거 | 확인 방법 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | AccountCrypto.java:58 `unwrap` | CIPHER_INTEGRITY (CWE-353) | 1 | 행정안전부 기준에 없음 | 오탐 | ARIAWrap은 RFC 3394 키 랩으로, 복호화할 때 무결성을 확인한다. | `KeyWrapIntegrityTest`: 한 바이트를 바꾼 값은 `InvalidKeyException: checksum failed` |
| 2 | CsrfInterceptor.java:26 `preHandle` | SERVLET_HEADER (CWE-807) | 3 | 15. 보안기능 결정에 사용되는 부적절한 입력값 | 오탐 | 헤더 값은 세션에 저장한 토큰과 비교하는 데만 쓰고, 처리 여부는 서버에 저장한 토큰으로 정한다. | 틀린 토큰으로 변경 요청: 403, 로그인 응답의 토큰: 처리됨 |
| 3 | AccountController.java:40 `accounts` | CRLF_INJECTION_LOGS (CWE-117) | 3 | OWASP A09 | 오탐 | 로그 값은 세션의 로그인 ID, 계좌 수, 가린 계좌번호이고 요청 파라미터가 아니다. 세션의 로그인 ID는 `LoginController.java:59` 가 로그인에 성공했을 때 저장한다. | 코드 확인 |
| 4 | ErrorAdvice.java:31 `handle` | CRLF_INJECTION_LOGS (CWE-117) | 3 | OWASP A09 | 오탐 | 로그 값은 서버가 만든 UUID다. | 코드 확인 |
| 5 | KeyRotationRunner.java:47 `run` | CRLF_INJECTION_LOGS (CWE-117) | 3 | OWASP A09 | 오탐 | 로그 값은 같은 메서드에서 DB를 읽어 센 키 버전별 건수와 설정의 현재 키 버전이다. | 코드 확인 |
| 6 | 생성자 5개, 6건 | EI_EXPOSE_REP2 (CWE-374) | 2 | 행정안전부 기준에 없음 | 오탐 | Spring이 생성자로 주입하는 `JdbcTemplate` 과 `TransactionTemplate` 빈을 필드에 저장한다. 외부 코드가 넘기는 객체가 아니다. | 코드 확인 |
| 7 | 컨트롤러 4개, 7건 | SPRING_ENDPOINT (CWE 없음) | 3 | CWE 없음 | 해당 없음 | 보안약점이 아니라 외부에서 호출할 수 있는 메서드를 알리는 항목이다. 요청 주소마다 3~7편에서 재현 요청으로 점검했다. | 각 편의 재현 결과 |
