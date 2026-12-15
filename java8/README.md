# Java 8 실습

"Java 8 실습" 시리즈의 예제 코드입니다. 모든 예제는 JDK 8에서 컴파일하고 실행해 확인했습니다.

## 준비물

- JDK 8 (실습에는 Temurin 8u514를 사용했습니다)
- 높은 버전과 비교하는 예제에는 JDK 11, 17, 25가 더 필요합니다
- 빌드 도구는 쓰지 않습니다. `javac` 와 `java` 명령으로 컴파일하고 실행합니다

## 전체 확인

`check.sh` 는 모든 예제를 JDK 8로 컴파일하고, 스스로 끝나는 예제(`ch01`~`ch08`)를 실행해 종료 코드를 확인합니다. 실행한 출력은 `expected/` 의 기대 출력과 비교합니다. 기대 출력은 글에 실린 출력과 같습니다. `ch01` 의 예제는 JDK 판과 보안 설정을 출력하므로, 글과 같은 8u514일 때만 출력을 비교합니다. 일부러 컴파일 오류를 내는 예제(`ch01/Blank.java`, `ch04/errors/`)는 오류가 나는지 확인합니다.

```bash
./check.sh
```

스크립트는 JDK 8을 환경 변수 `J8`, `JAVA_HOME_8_X64`, macOS의 `/usr/libexec/java_home -v 1.8` 순서로 찾습니다. 리눅스에서는 `J8` 에 JDK 8의 경로를 지정합니다.

```bash
J8=/usr/lib/jvm/temurin-8-jdk-amd64 ./check.sh
```

JDK 25가 있으면(`J25`, `JAVA_HOME_25_X64`, `/usr/libexec/java_home -v 25`) `ch02/java25` 도 컴파일하고 실행합니다.

## 예제 하나씩 실행

편마다 `chNN` 폴더가 있습니다. 폴더에서 Java 8의 `javac` 로 컴파일한 뒤 실행합니다.

```bash
cd ch01
javac -encoding UTF-8 *.java
java VersionInfo
```

| 폴더 | 내용 | 실행할 클래스 |
| --- | --- | --- |
| `ch01` | 버전 문자열과 업데이트 번호, 기능 확인. `Blank.java` 는 Java 8에서 컴파일 오류가 나는 예제 | `VersionInfo`, `UpdateNumber`, `FeatureCheck` |
| `ch02` | Java 25 문법(`java25/`)과 Java 8 문법(`java8/`)으로 쓴 같은 프로그램 | `VarDemo`, `TextBlockDemo`, `SwitchDemo`, `RecordDemo`, `PatternDemo`, `InterfaceDemo`, `ApiDemo` |
| `ch03` | record 없이 작성한 데이터 클래스와 `equals`, `hashCode`, `toString`, `compareTo` | `MissingDemo`, `AccountDemo`, `DefensiveCopyDemo`, `SymmetryDemo`, `HashCodeMissingDemo`, `MutableKeyDemo`, `ToStringDemo`, `CompareDemo` |
| `ch04` | 람다, 함수형 인터페이스, 메서드 참조, 함수 조합. `errors/` 는 일부러 컴파일 오류를 내는 예제 | `AnonymousToLambda`, `ThisDemo`, `FeePolicyDemo`, `FunctionDemo`, `MethodRefDemo`, `ComposeDemo`, `CaptureDemo` |
| `ch05` | 스트림, Collectors, Java 8에 없는 스트림 연산의 대체 코드. 모든 예제는 `Tx.java` 와 함께 컴파일한다 | `LoopToStream`, `LazyDemo`, `OperationDemo`, `CollectorsDemo`, `MissingOpsDemo`, `PitfallDemo` |
| `ch06` | Optional, 날짜·시간 API, Date·Calendar와의 변환 | `OptionalDemo`, `OptionalMissingDemo`, `DateTypeDemo`, `DateCalcDemo`, `FormatDemo`, `LegacyConvertDemo` |
| `ch07` | 컬렉션, 문자열, 파일 API의 대체 코드와 기본 문자 집합 | `CollectionFactoryDemo`, `CollectionMethodDemo`, `StringDemo`, `FileDemo`, `CharsetDemo` |
| `ch08` | 스레드 풀, Future, 공유 변수의 동기화, CompletableFuture와 Java 8에 없는 메서드의 대체 코드 | `ExecutorDemo`, `PoolSizeDemo`, `SharedStateDemo`, `CompletableFutureDemo`, `CfMissingDemo` |
| `ch09` | JVM 기본값, 메타스페이스, GC 로그, OutOfMemoryError 재현 | `GcDemo`, `HeapOomDemo`, `OomThreadDemo`, `MetaspaceOomDemo` |
| `ch10` | 스레드 덤프, 힙 히스토그램, 힙 덤프, jstat, jcmd, jinfo로 진단할 대상 프로그램. `loader/` 는 클래스 로더 계층, 같은 클래스를 두 로더로 읽는 예제, 버전이 다른 라이브러리 충돌 예제 | `DiagDemo`, `loader/run.sh` |

`ch02` 는 두 폴더의 같은 이름 클래스를 각 JDK로 컴파일해 출력을 비교합니다.

```bash
cd ch02
mkdir -p out8 out25
J8=$(/usr/libexec/java_home -v 1.8 --failfast)
J25=$(/usr/libexec/java_home -v 25 --failfast)
$J25/bin/javac -encoding UTF-8 -d out25 java25/VarDemo.java && $J25/bin/java -cp out25 VarDemo > out25/VarDemo.txt
$J8/bin/javac -encoding UTF-8 -d out8 java8/VarDemo.java && $J8/bin/java -cp out8 VarDemo > out8/VarDemo.txt
diff out25/VarDemo.txt out8/VarDemo.txt
```

`ch09` 의 예제는 힙과 메타스페이스의 크기를 제한해 실행하고, `ch10` 의 `DiagDemo` 는 끝나지 않으므로 진단이 끝나면 `Ctrl+C` 로 종료합니다.

```bash
cd ch09
javac -encoding UTF-8 -d out *.java
java -Xms32m -Xmx32m -XX:+PrintGCDetails -cp out GcDemo
java -XX:MaxMetaspaceSize=16m -cp out MetaspaceOomDemo
cd ../ch10
javac -encoding UTF-8 -d out DiagDemo.java
java -Xms256m -Xmx256m -cp out DiagDemo
```

`ch10/loader` 의 예제는 `run.sh` 가 컴파일과 실행을 모두 합니다. 두 번째와 세 번째 예제는 일부러 `ClassCastException` 과 `NoSuchMethodError` 를 냅니다.

```bash
cd ch10/loader
./run.sh
```
