# 이클립스 실습

"이클립스 실습" 시리즈에서 쓰는 프로젝트입니다. 실습 기준은 Eclipse IDE 2026-12와 JDK 8입니다.

## 준비물

- Eclipse IDE for Java Developers 2026-12
- JDK 8. 이클립스의 `Java > Installed JREs` 에 등록하고, 실행 환경 `JavaSE-1.8` 에 연결합니다.

## 프로젝트

| 폴더 | 내용 |
| --- | --- |
| `hello8/` | 준수 수준 1.8인 Java 프로젝트. 실행하면 `java.version` 과 `java.home` 을 출력합니다. |
| `shop8/` | 편집과 탐색 실습용 프로젝트. 인터페이스 하나와 구현 클래스 둘이 있고, 실행하면 주문 금액을 출력합니다. |
| `debug8/` | 디버깅 실습용 프로젝트. `DebugApp` 은 세 번째 계좌에서 0으로 나누는 예외가 발생하고, `Ticker` 는 원격 디버깅 실습용으로 2초마다 숫자를 출력합니다. |
| `maven8/` | Maven 프로젝트 가져오기 실습용. 의존성 하나와 JUnit 4 테스트가 있고, 이클립스 설정 파일은 넣지 않았습니다. `mvn clean test` 로 빌드합니다. |
| `gradle8/` | Gradle 프로젝트 가져오기 실습용. `maven8` 과 같은 소스를 Gradle Wrapper 8.14.8로 빌드합니다. `./gradlew test` 로 빌드합니다. |
| `git8/` | EGit 실습용 Git 저장소를 만드는 스크립트. `make-repos.sh` 로 원격 저장소와 동료의 로컬 저장소를 만들고, `mate-change.sh` 로 충돌을 일으킬 커밋을 먼저 push합니다. |
| `fmt8/` | 팀 공통 설정 실습 프로젝트. `.settings/` 에 포매터, 저장 동작, 인코딩, 줄바꿈 설정이 있고, `check-format.sh` 로 명령줄 포매터 검사를 실행합니다. |
| `plugin8/` | 폐쇄망 플러그인 설치 실습용 p2 미러 설정. `mirror.xml` 로 업데이트 사이트와 의존 플러그인을 폴더로 내려받습니다 |
| `trouble8/` | 문제 해결 실습용 확인 도구. `heap-check.sh` 로 `eclipse.ini` 의 힙 설정이 적용되는지, `LockCheck.java` 로 워크스페이스 잠금이 걸려 있는지 확인합니다 |

## 이클립스로 가져오기

1. 이 폴더의 프로젝트 폴더를 워크스페이스 폴더에 복사합니다.
2. 메뉴 `File > Import...` 에서 `General > Existing Projects into Workspace` 를 고릅니다.
3. `Select root directory` 에 워크스페이스 폴더를 지정하고 `Finish` 를 누릅니다.

## 이클립스 없이 실행하기

```bash
cd hello8
mkdir -p bin
javac -source 1.8 -target 1.8 -d bin src/com/example/hello/Hello.java
java -cp bin com.example.hello.Hello
```
