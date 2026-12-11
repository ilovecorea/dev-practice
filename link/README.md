# 코어뱅킹 대외 연계 실습

고정 길이 전문을 Java 25로 직접 만들고 파싱한 뒤, 모의 대외 기관 서버와 소켓으로 주고받는 프로젝트입니다. 외부 라이브러리는 쓰지 않습니다.

| 순번 | 패키지 | 내용 | 편 |
| --- | --- | --- | --- |
| 1 | `com.example.link`, `mock` | 연결 확인 프로그램과 모의 대외 기관 서버 | 1편 |
| 2 | `message` | 고정 길이 전문 만들기와 파싱 | 2~3편 |
| 3 | `net` | 길이 헤더, 동기와 비동기 연계, 재전송과 망 취소, 타행 이체 | 4~7편 |
| 4 | `file` | 파일 연계와 대사 | 8편 |
| 5 | `linktest` | 시나리오 파일로 돌리는 연계 테스트 | 9편 |

## 준비물

- JDK 25

## 빌드

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다.

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드 | `./gradlew -q installDist` | `./mvnw -q compile` |
| 2 | 클래스 경로 | `build/install/link-practice/lib/*` | `target/classes` |

## 실행

아래 명령은 Gradle로 빌드했을 때의 명령입니다. Maven으로 빌드했으면 `-cp` 값을 `target/classes` 로 바꿉니다. 서버와 클라이언트는 서로 다른 터미널에서 실행하고, 서버는 Ctrl+C로 끝냅니다.

| 순번 | 편 | 서버(터미널 1) | 클라이언트(터미널 2) | 인자 |
| --- | --- | --- | --- | --- |
| 1 | 1편 | `mock.MockInstitution` | `LinkCheck` | |
| 2 | 2편 | | `message.FixedLengthDemo` | `build`, `build-utf8`, `length`, `numeric`, `overflow`, `unmappable` |
| 3 | 3편 | | `message.ParseDemo` | `describe`, `roundtrip`, `errors` |
| 4 | 4편 | | `net.StreamDemo` | `naive`, `framed`, `bad-header`, `cut` |
| 5 | 4편 | `net.TransferServer` | `net.TransferClient` | |
| 6 | 5편 | `net.AsyncTransferServer` | `net.MatchingClient` | `sync`, `async` |
| 7 | 6편 | `net.FailureServer` | `net.FailureClient` | `new-number`, `resend`, `cancel`, `cancel-applied`, `block` |
| 8 | 7편 | `net.InterbankServer` | `net.InterbankTransfer` | |
| 9 | 8편 | | `file.InstitutionFile` | `make`, `send`, `send-cut 505` |
| 10 | 8편 | | `file.DailyReconcile` | 없음 또는 `check` |
| 11 | 9편 | `linktest.ScenarioServer` | `linktest.LinkTest` | |

클래스 이름 앞에는 `com.example.link.` 을 붙입니다. 예를 들면 이렇습니다.

```bash
java -cp 'build/install/link-practice/lib/*' com.example.link.mock.MockInstitution
```

```bash
java -cp 'build/install/link-practice/lib/*' com.example.link.message.FixedLengthDemo build
```

## 환경 변수

| 순번 | 이름 | 뜻 | 기본값 |
| --- | --- | --- | --- |
| 1 | `MOCK_HOST` | 클라이언트가 접속할 서버 주소 | `localhost` |
| 2 | `MOCK_PORT` | 서버가 여는 포트이자 클라이언트가 접속할 포트 | 프로그램마다 9100~9600 |
| 3 | `TIMEOUT_MS` | 클라이언트가 응답을 기다리는 시간(밀리초) | 2000 또는 3000 |
| 4 | `MOCK_DELAY_MS` | `MockInstitution` 이 응답을 늦추는 시간(밀리초) | 0 |

## 실행 중에 생기는 파일

- `work/file-link/` 에는 8편의 파일 연계 예제 파일이 들어 있습니다. `InstitutionFile` 을 실행하면 다시 만들어집니다.
- `work/link-test/` 에는 9편의 연계 테스트가 주고받은 전문 로그를 남깁니다.
- `scenarios/link-test.txt` 는 9편의 시나리오 파일입니다.
