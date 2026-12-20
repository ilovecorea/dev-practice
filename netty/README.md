# Netty 실습

Java 8과 Netty 4.1로 TCP 서버와 클라이언트를 만드는 예제입니다. 편마다 `chNN` 패키지가 있고, 패키지끼리는 서로 참조하지 않습니다.

## 준비물

- JDK 8 (실습에는 Temurin 1.8.0_514를 사용했습니다)
- Gradle과 Maven은 설치하지 않아도 됩니다. Wrapper(`gradlew`, `mvnw`)가 들어 있습니다

## 빌드, 실행, 테스트

Gradle과 Maven 설정이 함께 들어 있습니다. 둘 가운데 하나만 쓰면 됩니다. 명령은 이 폴더에서 실행합니다.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)   # macOS. 리눅스에서는 JDK 8 경로를 적는다
```

| 순번 | 하는 일 | Gradle | Maven |
| --- | --- | --- | --- |
| 1 | 빌드 | `./gradlew -q installDist` | `./mvnw -q package` |
| 2 | 클래스 경로 | `build/install/netty-practice/lib/*` | `target/classes:target/lib/*` |
| 3 | 테스트 | `./gradlew test` | `./mvnw test` |
| 4 | 한 편만 테스트 | `./gradlew test --tests 'com.example.netty.ch03.*'` | `./mvnw test -Dtest='com/example/netty/ch03/*'` |

클래스 이름 앞에 패키지를 붙여 실행합니다. 서버 예제는 Ctrl+C로 끝냅니다.

```bash
# Gradle로 빌드했을 때
$JAVA_HOME/bin/java -cp 'build/install/netty-practice/lib/*' com.example.netty.ch01.EchoServer

# Maven으로 빌드했을 때
$JAVA_HOME/bin/java -cp 'target/classes:target/lib/*' com.example.netty.ch01.EchoServer
```

## 예제

| 패키지 | 내용 | 실행할 클래스와 인자 |
| --- | --- | --- |
| `ch01` | 에코 서버와 클라이언트, Java 소켓 서버와 스레드 수 비교 | `EchoServer`, `EchoClient`, `SocketEchoServer`, `ThreadCountDemo` |
| `ch02` | 이벤트 루프를 막는 코드와 고친 코드 | `LoopShareDemo`, `SlowServer [block, executor, schedule]`, `LatencyClient`, `SyncInLoopDemo [sync, listener]` |
| `ch03` | ByteBuf의 인덱스, 참조 카운트, 메모리 누수 | `IndexDemo`, `SliceCopyDemo`, `HeapDirectDemo`, `RefCntDemo`, `LeakServer [leak, release, simple]`, `AutoReleaseDemo [wrong, retain]` |
| `ch04` | 파이프라인과 핸들러 | `OrderDemo`, `PipelineServer [no-error]`, `WriteFailDemo`, `SharableServer [sharable]` |
| `ch05` | 길이 필드로 전문을 구분하는 코덱 | `StickyServer`, `FrameParamDemo`, `AsciiHeaderDemo`, `TransferServer`, `RawClient 포트 [normal, too-long, bad-header]` |
| `ch06` | 클라이언트의 타임아웃과 재연결 | `MockServer`를 먼저 띄우고 `OrderMatchDemo`, `MatchDemo`, `TimeoutDemo`, `PoolDemo [leak]`. `ReconnectDemo`는 단독 실행 |
| `ch07` | HTTP와 TLS | `ApiServer 포트 [인증서 개인키]`, `TlsClient 포트 CA인증서(또는 default) default(또는 verify)`. 인증서는 `ch07/make-certs.sh`로 만든다 |
| `ch08` | 설정 점검과 장애 진단 | `ShowDefaults`, `LineServer 포트 워커수 유휴초`, `HoldClient 포트 연결수 초`, `StreamServer 포트 naive(또는 flow)`, `SlowReader 포트 초`, `GracefulServer 포트 loop-only(또는 ordered)` |
