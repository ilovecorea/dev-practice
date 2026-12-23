# Java 8 실습

"Java 8 실습" 시리즈의 예제 코드입니다. 모든 예제는 JDK 8에서 컴파일하고 실행해 확인했습니다.

## 준비물

- JDK 8 (실습에는 Temurin 8u514를 사용했습니다)
- 높은 버전과 비교하는 예제에는 JDK 11, 17, 25가 더 필요합니다
- 빌드 도구는 쓰지 않습니다. `javac` 와 `java` 명령으로 컴파일하고 실행합니다

## 전체 확인

`check.sh` 는 모든 예제를 JDK 8로 컴파일하고, 스스로 끝나는 예제(`ch01`~`ch08`, `ch11`, `ch12`, `ch13` 의 일부)를 실행해 종료 코드를 확인합니다. `ch14` 는 JDBC 드라이버가 `ch14/lib` 에 있을 때만 컴파일합니다. 실행한 출력은 `expected/` 의 기대 출력과 비교합니다. 기대 출력은 글에 실린 출력과 같습니다. `ch01` 의 예제는 JDK 판과 보안 설정을 출력하므로, 글과 같은 8u514일 때만 출력을 비교합니다. 일부러 컴파일 오류를 내는 예제(`ch01/Blank.java`, `ch04/errors/`)는 오류가 나는지 확인합니다.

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
| `ch01` | 버전 문자열과 업데이트 번호, 기능 확인. `Blank.java` 는 Java 8에서 컴파일 오류가 나는 예제 | `VersionInfo`, `UpdateNumber`, `FeatureCheck`, `ExerciseAnswer` |
| `ch02` | Java 25 문법(`java25/`)과 Java 8 문법(`java8/`)으로 쓴 같은 프로그램 | `VarDemo`, `TextBlockDemo`, `SwitchDemo`, `RecordDemo`, `PatternDemo`, `InterfaceDemo`, `ApiDemo`, `AsListDemo`, `ExerciseAnswer` |
| `ch03` | record 없이 작성한 데이터 클래스와 `equals`, `hashCode`, `toString`, `compareTo` | `MissingDemo`, `AccountDemo`, `DefensiveCopyDemo`, `ReflexiveNullDemo`, `TransitiveConsistentDemo`, `SymmetryDemo`, `HashCodeMissingDemo`, `MutableKeyDemo`, `CompareDemo`, `ToStringDemo`, `ExerciseAnswer` |
| `ch04` | 람다, 함수형 인터페이스, 메서드 참조, 함수 조합. `errors/` 는 일부러 컴파일 오류를 내는 예제 | `AnonymousToLambda`, `DiamondDemo`, `ThisDemo`, `FeePolicyDemo`, `FunctionDemo`, `PassFunctionDemo`, `MethodRefStepDemo`, `MethodRefDemo`, `ComparatorDemo`, `ComposeDemo`, `CaptureDemo`, `ExerciseAnswer` |
| `ch05` | 스트림, Collectors, Java 8에 없는 스트림 연산의 대체 코드. 모든 예제는 `Tx.java` 와 함께 컴파일한다 | `LoopToStream`, `StepDemo`, `LazyDemo`, `SelectDemo`, `MatchDemo`, `SumDemo`, `FlatMapDemo`, `CollectorsDemo`, `GroupingDemo`, `MissingOpsDemo`, `PitfallDemo`, `ExerciseAnswer` |
| `ch06` | Optional, 날짜·시간 API, Date·Calendar와의 변환 | `OptionalBasicDemo`, `OptionalOrElseDemo`, `OptionalErrorDemo`, `OptionalMissingDemo`, `DateTypeDemo`, `DateFieldDemo`, `PlusMonthsDemo`, `DaysBetweenDemo`, `MonthBoundaryDemo`, `FormatDemo`, `ParseDemo`, `DateConvertDemo`, `CalendarConvertDemo`, `SqlDateConvertDemo`, `ExerciseAnswer` |
| `ch07` | 컬렉션, 문자열, 파일 API의 대체 코드와 기본 문자 집합 | `CollectionFactoryDemo`, `ViewCopyDemo`, `MapMergeDemo`, `CollectionMethodDemo`, `StringDemo`, `SplitJoinDemo`, `FileDemo`, `StreamCopyDemo`, `CharsetMismatchDemo`, `CharsetDemo`, `ExerciseAnswer` |
| `ch08` | 스레드 풀, Future, 공유 변수의 동기화, CompletableFuture와 Java 8에 없는 메서드의 대체 코드 | `ExecutorDemo`, `PoolSizeDemo`, `SharedStateDemo`, `CompletableFutureDemo`, `CfMissingDemo`, `ExerciseAnswer` |
| `ch09` | JVM 기본값, 메타스페이스, GC 로그, OutOfMemoryError 재현 | `GcDemo`, `HeapOomDemo`, `OomThreadDemo`, `MetaspaceOomDemo` |
| `ch10` | 스레드 덤프, 힙 히스토그램, 힙 덤프, jstat, jcmd, jinfo로 진단할 대상 프로그램. `loader/` 는 클래스 로더 계층, 같은 클래스를 두 로더로 읽는 예제, 버전이 다른 라이브러리 충돌 예제 | `DiagDemo`, `loader/run.sh` |
| `ch11` | 제네릭 클래스와 메서드, 와일드카드, enum 코드 값, 어노테이션과 리플렉션. `RawTypeDemo` 는 `ClassCastException` 으로 끝나는 예제, `errors/` 는 컴파일 오류(`UncheckedWarn.java` 는 경고)를 내는 예제 | `GenericDemo`, `RawTypeDemo`, `WildcardDemo`, `EnumCodeDemo`, `EnumUseDemo`, `OrdinalDemo`, `AnnotationDemo`, `RepeatableDemo`, `ExerciseAnswer` |
| `ch12` | 정적 팩터리 메서드와 빌더, 상속과 컴포지션, 예외의 원인 보존과 예외를 삼키는 코드, 결과가 틀리는 API. `tools/` 는 equals와 hashCode를 Objects, Lombok, Commons Lang으로 만드는 예제다(아래 "ch12/tools 실행") | `FactoryDemo`, `BuilderDemo`, `CompositionDemo`, `CauseDemo`, `SwallowDemo`, `BoxingDemo`, `NumberDemo`, `RemoveSplitDemo`, `AsListDemo`, `ExerciseAnswer` |
| `ch13` | 가시성과 volatile, 공유 객체의 필드, 지연 초기화, ThreadLocal, 공유 HashMap, 반복 비용, 자원 누수. 스레드와 시간에 따라 결과가 달라지는 예제가 있다. `LeakDemo` 는 `bash -c "ulimit -n 256; java -cp out LeakDemo leak"` 으로 실행한다 | `VisibilityDemo`, `SingletonFieldDemo`, `LazyInitDemo`, `ThreadLocalDemo`, `SharedMapDemo`, `PerfDemo`, `LeakDemo`, `SuppressedDemo`, `ExerciseAnswer` |
| `ch14` | JDBC 조회, SQL 삽입, NULL과 날짜, 트랜잭션, 일괄 처리와 fetchSize. Oracle Database 19c와 JDBC 드라이버가 필요하다(아래 "ch14 실행") | `ch14/run.sh`, `ExerciseAnswer`(드라이버 없이 실행) |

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

## ch12/tools 실행

`ch12/tools` 는 Lombok과 Commons Lang jar가 필요합니다. jar는 저장소에 넣지 않았으므로 Maven Central에서 받습니다.

```bash
cd ch12/tools
mkdir -p lib
M=https://repo1.maven.org/maven2
curl -o lib/lombok-1.18.48.jar \
  $M/org/projectlombok/lombok/1.18.48/lombok-1.18.48.jar
curl -o lib/commons-lang3-3.22.0.jar \
  $M/org/apache/commons/commons-lang3/3.22.0/commons-lang3-3.22.0.jar
./run.sh
```

## ch14 실행

`ch14` 는 Docker로 띄운 Oracle Database 19c Enterprise Edition과 JDBC 드라이버 jar가 필요합니다. 드라이버는 저장소에 넣지 않았으므로 Maven Central에서 받습니다.

```bash
cd ch14
mkdir -p lib
M=https://repo1.maven.org/maven2
curl -o lib/ojdbc8-23.26.4.0.0.jar \
  $M/com/oracle/database/jdbc/ojdbc8/23.26.4.0.0/ojdbc8-23.26.4.0.0.jar
```

19c 이미지 `oracle/database:19.3.0-ee` 는 Oracle이 공개한 [docker-images](https://github.com/oracle/docker-images/tree/main/OracleDatabase/SingleInstance) 빌드 스크립트에 설치 파일을 넣어 직접 빌드합니다. 빌드한 이미지는 라이선스 조건상 다른 사람에게 배포할 수 없습니다. SYS 비밀번호는 `oracle_pwd` 파일로 넘기고, 처음 실행하면 데이터베이스를 만드느라 약 7분 걸립니다. 메모리는 노트북에서 다른 컨테이너와 함께 실행하려고 SGA 2048MB, PGA 512MB로 줄였습니다.

```bash
read -rs 'P?Database password: ' && printf '%s' "$P" > oracle_pwd && unset P
chmod 600 oracle_pwd
docker run -d --name java8-oracle -p 1581:1521 \
  -e ORACLE_SID=ORCLCDB -e ORACLE_PDB=ORCLPDB1 \
  -e ORACLE_CHARACTERSET=AL32UTF8 -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 \
  -e INIT_SGA_SIZE=2048 -e INIT_PGA_SIZE=512 \
  -v ./oracle_pwd:/run/secrets/oracle_pwd:ro \
  -v java8-oradata-19c:/opt/oracle/oradata \
  oracle/database:19.3.0-ee
until docker logs java8-oracle 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 10; done
docker exec -i java8-oracle sqlplus -s / as sysdba <<'EOF'
ALTER SESSION SET CONTAINER = ORCLPDB1;
CREATE USER bank IDENTIFIED BY bank QUOTA UNLIMITED ON users;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO bank;
EOF
./run.sh
```

`oracle_pwd` 파일에는 비밀번호가 들어 있으므로 저장소에 넣지 않습니다. `read` 의 `'P?…'` 프롬프트 표기는 zsh의 문법이고, bash에서는 `read -rsp 'Database password: ' P` 로 입력받습니다.

`run.sh` 는 `SetupDemo` 로 테이블을 다시 만든 뒤 나머지 예제를 실행합니다. 다른 드라이버로 실행하려면 `OJDBC` 에 jar 경로를 지정합니다. 접속 정보는 `-Ddb.url`, `-Ddb.user`, `-Ddb.password` 시스템 속성으로 바꿉니다. 기본 URL은 `jdbc:oracle:thin:@//localhost:1581/ORCLPDB1` 입니다.
