# Oracle 실습 심화 12편: JDBC 예제

Java 25와 Oracle JDBC 드라이버(`ojdbc17` 23.26.4.0.0)로 1편에서 만든 Oracle Database 19c `oracle-adv` 컨테이너(PDB `ORCLPDB1`)에 접속하는 예제입니다.

## 준비물

- JDK 25
- 1편의 `oracle-adv` 컨테이너(호스트 포트 1523)와 실습 계정 `bank`
- 9편의 `09-grant.sql` 로 준 `V$MYSTAT`, `V$STATNAME` 조회 권한

## 실행

| 예제 | Gradle | Maven |
| --- | --- | --- |
| 접속 정보 | `./gradlew -q run -Pmain=ConnectInfo` | `./mvnw -q compile exec:java -Dmain=ConnectInfo` |
| 리터럴과 바인드 변수 | `./gradlew -q run -Pmain=LiteralVsBind` | `./mvnw -q compile exec:java -Dmain=LiteralVsBind` |
| 배치 INSERT | `./gradlew -q run -Pmain=BatchInsert` | `./mvnw -q compile exec:java -Dmain=BatchInsert` |
| 페치 크기 | `./gradlew -q run -Pmain=FetchSize` | `./mvnw -q compile exec:java -Dmain=FetchSize` |
| 오류 번호 | `./gradlew -q run -Pmain=ErrorCode` | `./mvnw -q compile exec:java -Dmain=ErrorCode` |

배치 INSERT와 오류 번호 예제는 끝에서 롤백하므로 데이터가 바뀌지 않습니다.
