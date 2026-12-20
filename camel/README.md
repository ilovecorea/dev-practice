# Apache Camel 실습

Apache Camel 3.14.10 예제입니다. 모든 예제는 JDK 8에서 컴파일하고 실행해 확인했습니다.

## 준비물

- JDK 8 (실습에는 Temurin 8u514를 사용했습니다)
- Gradle과 Maven은 따로 설치하지 않습니다. 폴더에 있는 `gradlew` 와 `mvnw` 를 씁니다
- Docker (Kafka 예제 `ch07` 에만 필요합니다)

macOS에서는 아래 명령으로 `JAVA_HOME` 을 지정합니다. 다른 운영체제에서는 JDK 8의 경로를 직접 적습니다.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
```

## 빌드, 실행, 테스트

두 도구 가운데 하나만 골라 씁니다. 실행할 때는 클래스 이름만 바꿉니다.

| 할 일 | Gradle | Maven |
| --- | --- | --- |
| 빌드 | `./gradlew installDist` | `./mvnw package -DskipTests` |
| 테스트 | `./gradlew test` | `./mvnw test` |
| 실행 | `$JAVA_HOME/bin/java -cp 'build/install/camel-practice/lib/*' com.example.camel.ch01.Main` | `$JAVA_HOME/bin/java -cp 'target/classes:target/lib/*' com.example.camel.ch01.Main` |

테스트는 브로커 같은 외부 환경 없이 실행됩니다. 실패를 일부러 재현하는 테스트가 있어, 통과해도 출력에 ERROR 로그와 스택 트레이스가 나옵니다.

## 예제

예제는 `src/main/java/com/example/camel/chNN` 에 있습니다. 실행 중에 만드는 파일은 `work` 폴더에 들어갑니다.

| 폴더 | 내용 | 실행할 클래스 |
| --- | --- | --- |
| `ch01` | 첫 라우트, CamelContext, direct, 파일 연계 비교, 시작 오류 | `Main`, `ContextDemo`, `DirectDemo`, `PlainFileCopy`, `CamelFileCopy`, `StartErrorDemo` |
| `ch02` | 본문·헤더·속성, 고정 길이 전문과 JSON, 타입 변환기, 변환 오류, 스트림 캐싱 | `ExchangeDemo`, `PatternDemo`, `ProcessorBeanDemo`, `BindyDemo`, `BindyKoreanDemo`, `ConverterDemo`, `ConvertErrorDemo`, `StreamDemo` |
| `ch03` | 조건별 라우팅, 나누기와 모으기, 일부 실패, 여러 곳에 보내기, 병렬 처리 | `ChoiceDemo`, `SplitDemo`, `AggregateDemo`, `SplitAggregateDemo`, `SplitFailDemo`, `MulticastDemo`, `ParallelDemo` |
| `ch04` | HTTP 중계와 오류 응답, 파일 읽기와 이동, 쓰는 중인 파일 | `MockBank`, `HttpRelay`, `FileBasic`, `PartialFile` |
| `ch05` | TCP 서버와 클라이언트, 길이 필드 코덱, 디코더 공유 오류, 비동기 전송, 거래번호로 응답 짝짓기 | `TcpServer`, `TcpClient`, `SharedDecoder`, `OneWay`, `Interleave` |
| `ch06` | 재시도, 이체 중복 처리, 실패 메시지 보관, 예외 처리 방법 비교, 서킷 브레이커 | `Retry`, `RetryPoint`, `TransferRetry`, `DeadLetter`, `HandledContinued`, `TryCatch`, `Breaker`, `BreakerNoFallback` |
| `ch07` | Kafka 송수신, 커밋 방식과 중복 수신, 멱등 소비자, 실패 토픽 | `OrderFlow`, `ConfigCheck`, `PaySender`, `PayConsumer`, `PayIdempotent`, `FailureRoutes` |
| `ch08` | 라우트 테스트, JMX 조회와 라우트 제어, 종료 처리 | `OperationApp`, `RouteAdmin`, `RouteControl`, `GracefulStop` |

`SplitDemo` 는 메모리 사용을 비교하는 예제이므로 힙을 제한해 실행합니다.

```bash
$JAVA_HOME/bin/java -Xmx64m -cp 'build/install/camel-practice/lib/*' com.example.camel.ch03.SplitDemo
$JAVA_HOME/bin/java -Xmx64m -cp 'build/install/camel-practice/lib/*' com.example.camel.ch03.SplitDemo stream
```

`ch04` 의 `HttpRelay` 는 `MockBank` 를, `ch05` 의 `TcpClient` 는 `TcpServer` 를 다른 터미널에서 먼저 실행한 뒤 실행합니다.

`ch07` 은 Kafka 브로커를 띄운 뒤 실행합니다.

```bash
docker run -d --name kafka-lab -p 9092:9092 apache/kafka:3.9.2
```

일부 클래스는 인자가 필요합니다.

| 클래스 | 인자 | 예 |
| --- | --- | --- |
| `HttpRelay` | 모의 서버 주소(기본값 `127.0.0.1`) | `HttpRelay 192.0.2.1` |
| `PartialFile` | `none`, `changed`, `done` 가운데 하나와 쓰는 간격(ms) | `PartialFile changed 1500` |
| `Interleave` | `default` 또는 `tran-no` | `Interleave tran-no` |
| `PaySender` | 토픽과 건수 | `PaySender camel-pay 10` |
| `PayConsumer` | `auto` 또는 `manual`, 강제 종료 위치 또는 `none` | `PayConsumer auto after:TX-06` |
| `PayIdempotent` | `memory`, `file`, `lazy` 가운데 하나, 강제 종료 위치 또는 `none` | `PayIdempotent file none` |
| `FailureRoutes` | `skip`, `break`, `dlt` 가운데 하나 | `FailureRoutes dlt` |
| `RouteAdmin` | JMX 포트와 `list`, 또는 `stop`·`start` 와 라우트 ID | `RouteAdmin 9182 list` |
| `GracefulStop` | 종료 제한 시간(초) | `GracefulStop 10` |

`RouteAdmin` 으로 조회하려면 `OperationApp` 을 JMX 포트를 열어 실행합니다.

```bash
$JAVA_HOME/bin/java \
  -Dcom.sun.management.jmxremote.port=9182 \
  -Dcom.sun.management.jmxremote.rmi.port=9182 \
  -Dcom.sun.management.jmxremote.host=127.0.0.1 \
  -Djava.rmi.server.hostname=127.0.0.1 \
  -Dcom.sun.management.jmxremote.authenticate=false \
  -Dcom.sun.management.jmxremote.ssl=false \
  -cp 'build/install/camel-practice/lib/*' com.example.camel.ch08.OperationApp
```
