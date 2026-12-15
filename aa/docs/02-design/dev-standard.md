# 개발 표준 가이드

- 문서 번호: AA-DE-04
- 버전: 1.1
- 작성: AA / 검토: QA
- 적용 대상: 수신 시스템 온라인 애플리케이션(Java 25, Spring Boot 4.2)

## 1. 패키지

| 규칙 ID | 규칙 | 검사 |
| --- | --- | --- |
| PKG-01 | 최상위 패키지는 `com.example.deposit` 으로 한다. | 6편 ArchUnit |
| PKG-02 | 아키텍처 정의서의 계층마다 패키지를 하나씩 둔다. 채널은 `channel`, 거래 처리는 `transaction`, 데이터 접근은 `data`, 공통은 `common`, 대외 연계는 `external` 이다. | 6편 ArchUnit |
| PKG-03 | 호출은 채널에서 거래 처리로, 거래 처리에서 데이터 접근, 공통, 대외 연계로만 한다. 반대 방향으로 호출하지 않는다. | 6편 ArchUnit |

## 2. 명명

| 규칙 ID | 대상 | 규칙 | 예 |
| --- | --- | --- | --- |
| NAM-01 | 클래스 | 명사, 단어마다 첫 글자 대문자 | `WithdrawService` |
| NAM-02 | 메서드 | 동사로 시작, 첫 글자 소문자 | `withdraw`, `findBalance` |
| NAM-03 | 상수 | 모두 대문자, 단어 사이 밑줄 | `TRACE_ID` |
| NAM-04 | 계층별 클래스 | 채널 `~Controller`, 거래 처리 `~Service`, 데이터 접근 `~Repository`, 대외 연계 `~Client` | `AccountRepository` |
| NAM-05 | 조회 메서드 | 한 건은 `find~`, 여러 건은 `findAll~`, 건수는 `count~` | `findBalance` |
| NAM-06 | 약어 | 표준 단어 사전에 등록한 약어만 쓴다. 등록한 약어도 단어로 보고 첫 글자만 대문자로 쓴다. | `AccountNo` |

## 3. 예외와 오류 코드

| 규칙 ID | 규칙 |
| --- | --- |
| EXC-01 | 업무 규칙을 어긴 요청은 `BizException` 에 `ErrorCode` 를 담아 던진다. |
| EXC-02 | `Exception`, `Throwable`, `RuntimeException` 을 catch 하지 않는다. 모든 예외는 `GlobalExceptionHandler` 한 곳에서 오류 응답으로 바꾼다. |
| EXC-03 | 예외를 잡았으면 처리하거나 다시 던진다. 빈 catch 블록을 두지 않는다. |
| EXC-04 | 오류 응답에는 오류 코드, 메시지, 거래 추적 ID만 담는다. 예외 이름, 스택 트레이스, 서버 주소, SQL은 담지 않는다. |
| EXC-05 | 오류 코드는 `업무약어-E일련번호` 형식이다. 일련번호는 세 자리다. 업무 오류는 `DEP`, 시스템 오류는 `SYS` 로 시작한다. `ErrorCodeTest` 가 검사한다. |

## 4. 로그

| 규칙 ID | 규칙 |
| --- | --- |
| LOG-01 | `System.out`, `System.err` 를 쓰지 않는다. 로그는 SLF4J로 남긴다. |
| LOG-02 | `printStackTrace()` 를 쓰지 않는다. 스택 트레이스는 ERROR 로그의 마지막 인자로 예외를 넘겨 남긴다. |
| LOG-03 | 모든 로그 줄에 거래 추적 ID를 남긴다. 거래 추적 ID는 `TraceIdFilter` 가 요청마다 만든다. |
| LOG-04 | 계좌번호, 주민등록번호, 카드번호는 `Masking` 으로 가린 뒤 로그에 남긴다. 비밀번호는 가려서도 남기지 않는다. |
| LOG-05 | 거래 시작과 완료는 INFO, 업무 오류는 WARN, 시스템 오류는 ERROR로 남긴다. DEBUG는 운영 환경에서 끈다. |

## 5. 의존성 주입

| 규칙 ID | 규칙 | 검사 |
| --- | --- | --- |
| DI-01 | 의존 객체는 생성자로 주입한다. 필드에 `@Autowired`, `@Value`, `@Inject`, `@Resource` 를 붙이지 않는다. 테스트 코드는 대상에서 뺀다. | 8편 ArchUnit(필드 주입), 코드 리뷰(setter 주입) |

## 변경 이력

| 버전 | 날짜 | 내용 |
| --- | --- | --- |
| 1.0 | 2026-12-09 | 최초 작성 |
| 1.1 | 2026-12-13 | DI-01 추가, EXC-05에 일련번호 자릿수와 검사 방법 추가(코드 리뷰 결과 S-001, S-002) |
