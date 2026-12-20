# Kafka 실습

"Kafka 실습" 시리즈의 예제 코드입니다. 모든 예제는 JDK 8에서 컴파일하고 실행해 확인했습니다.

## 준비물

- JDK 8 (실습에는 Temurin 8u514를 사용했습니다)
- Docker와 Docker Compose
- Kafka 3.9.2 이미지 `apache/kafka:3.9.2`
- Gradle과 Maven은 설치하지 않아도 됩니다. 폴더의 Wrapper(`gradlew`, `mvnw`)를 씁니다

## 브로커 실행

예제는 `localhost:9092` 의 브로커 한 대를 씁니다.

```bash
docker run -d --name kafka-lab -p 9092:9092 apache/kafka:3.9.2
docker logs kafka-lab | grep "Server started"
```

브로커를 여러 대 쓰거나 설정을 바꾸는 편은 편별 폴더의 Compose 파일로 클러스터를 따로 띄웁니다.

```bash
docker compose -f ch03/compose.yaml up -d
docker compose -f ch03/compose.yaml down
```

## 빌드와 실행

두 도구 가운데 하나만 골라 씁니다. 명령은 이 폴더에서 실행합니다.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)   # macOS. 리눅스에서는 JDK 8의 경로를 지정합니다
```

| 할 일 | Gradle | Maven |
| --- | --- | --- |
| 빌드 | `./gradlew -q installDist` | `./mvnw -q package` |
| 실행 | `$JAVA_HOME/bin/java -cp 'build/install/kafka-practice/lib/*' com.example.kafka.ch01.Main` | `$JAVA_HOME/bin/java -cp 'target/classes:target/lib/*' com.example.kafka.ch01.Main` |
| 테스트 | `./gradlew test` | `./mvnw test` |

테스트는 브로커 없이 실행됩니다. `ch03` 의 스크립트는 Gradle로 빌드한 결과를 사용합니다.

## 폴더

| 폴더 | 내용 |
| --- | --- |
| `src/main/java/com/example/kafka/chNN` | 편별 예제 |
| `src/test/java/com/example/kafka/chNN` | 편별 테스트 |
| `chNN` | 편별 Compose 파일과 스크립트 |

## 편별 예제

실행 명령의 클래스 이름만 바꿉니다. 대부분 토픽 이름과 건수 같은 인자를 받습니다. 인자는 각 클래스 맨 위 주석과 글에 있습니다.

| 폴더 | 내용 | 실행할 클래스 |
| --- | --- | --- |
| `ch01` | 첫 생산자와 소비자 | `Main`, `FirstProducer`, `FirstConsumer` |
| `ch02` | 토픽과 파티션, 키와 순서, 로그 압축 | `TopicAdmin`, `OrderDemo`, `ExpandPartition`, `CompactDemo` |
| `ch03` | `acks` 와 유실, 멱등 생산자, 전송 실패, 배치 | `LossProducer`, `IdempotenceConfig`, `SendStyles`, `DeliveryTimeout`, `LargeMessage`, `BatchBench`, `TopicCheck` |
| `ch04` | 소비자 그룹, 오프셋 커밋, 중복 처리 | `Seed`, `AssignDemo`, `CommitDemo`, `ResetDemo`, `DedupConsumer` |
| `ch05` | 리밸런싱과 지연 | `Seed`, `ShowDefaults`, `RebalanceDemo`, `SlowConsumer`, `Member`, `LagDemo` |
| `ch06` | 트랜잭션과 DB 저장 | `Seed`, `PlainTransfer`, `TxTransfer`, `Reader`, `FencingDemo`, `DbSink` |
| `ch07` | 복제와 브로커 장애(`ch07/compose.yaml`) | `SendLoop`, `LeaderWatch`, `MinIsrDemo` |
| `ch08` | TLS, SASL, ACL(`ch08/compose.yaml`) | `SecureSend`, `SecureReceive`, `AuthErrors` |
| `ch09` | 지표, 지연, 디스크(`ch09/compose.yaml`) | `JmxView`, `LagWatch`, `OrderConsumer`, `DiskCheck`, `BigMessage` |

`ch08` 은 비밀번호 파일과 인증서를 먼저 만듭니다. `passwords.env.example` 의 값은 실습용이므로 실제 환경에서 쓰지 않습니다. 만드는 순서는 글의 8편과 `ch08/make-certs.sh` 에 있습니다.

## 정리

```bash
docker rm -f kafka-lab
```
