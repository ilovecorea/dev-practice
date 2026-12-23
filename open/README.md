# 차세대 전환과 오픈 실습

Oracle Database 19c Enterprise Edition(19.19.0.0.0)에 이전 시스템(`ASIS`)과 새 시스템(`TOBE`) 스키마를 만들고, 데이터를 옮긴 뒤 건수와 금액을 대조하는 실습 파일입니다.

## 준비물

- Docker(Docker Compose 포함, Oracle 19c 컨테이너에 메모리 약 2GB)
- 직접 빌드한 19c 이미지 `oracle/database:19.3.0-ee`(빌드 방법은 [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install). 라이선스 조건상 이미지는 배포하지 않습니다)
- JDK 25(3편의 Java 이행 프로그램 `java/TrxMigrate.java` 만)

비밀번호 파일과 JDBC 드라이버는 저장소에 넣지 않습니다.

- `oracle_pwd.txt`: 실습용 Oracle 관리자 비밀번호 파일입니다. 아래 명령으로 만듭니다.
  ```bash
  (umask 077; cp oracle_pwd.txt.example oracle_pwd.txt)
  ```
- `lib/ojdbc17-23.26.4.0.0.jar`: 3편의 Java 이행 프로그램만 씁니다. 아래 명령으로 받습니다.
  ```bash
  mkdir -p lib
  curl -o lib/ojdbc17-23.26.4.0.0.jar https://repo1.maven.org/maven2/com/oracle/database/jdbc/ojdbc17/23.26.4.0.0/ojdbc17-23.26.4.0.0.jar
  ```

## 실행

명령은 모두 이 폴더에서 실행합니다. 컨테이너를 띄우고 SQL 파일을 번호 순서대로 실행합니다.

처음 실행하면 데이터베이스(CDB `ORCLCDB`, PDB `ORCLPDB1`)를 만드느라 5~7분 걸립니다. 준비가 끝났는지는 `docker compose logs oracle | grep READY` 로 확인합니다. `compose.yaml` 은 메모리를 SGA 2048MB, PGA 512MB로 지정하고, SQL 파일의 한글이 깨지지 않도록 `NLS_LANG` 을 `AMERICAN_AMERICA.AL32UTF8` 로 지정합니다. Mac의 1521 포트를 다른 프로그램이 쓰고 있으면 `ORACLE_PORT=1591 docker compose up -d` 처럼 포트를 바꿔 띄웁니다. 이때는 3편의 Java 이행 프로그램(`java/TrxMigrate.java`)의 접속 주소도 같은 포트로 바꿉니다. 19c 이미지로 만든 DB는 아카이브 로그 모드가 아니므로, 3편의 "명령 요약" 3번과 4번으로 아카이브 로그 모드로 바꿉니다. 3편 이후의 아카이브 로그 확인과 지우기 명령은 이 설정을 전제로 합니다. 파일마다 접속할 사용자와 실행 순서는 각 편의 "명령 요약" 표에 적혀 있습니다.

| 순번 | 할 일 | 명령 |
| --- | --- | --- |
| 1 | 컨테이너 실행 | `docker compose up -d` |
| 2 | 사용자 만들기 | `docker exec -i open-oracle sqlplus -s / as sysdba < db/01_create_users.sql` |
| 3 | `ASIS` 사용자로 SQL 실행 | `docker exec -i open-oracle sqlplus -s asis/asis123@ORCLPDB1 < db/<파일>` |
| 4 | `TOBE` 사용자로 SQL 실행 | `docker exec -i open-oracle sqlplus -s tobe/tobe123@ORCLPDB1 < db/<파일>` |
| 5 | Java 이행 프로그램 실행 | `java -cp lib/ojdbc17-23.26.4.0.0.jar java/TrxMigrate.java 1000` |
| 6 | 리허설 한 회차 실행 | `rehearsal/run.sh RUN3 db/13_trx_sql.sql` |
| 7 | 실습 환경 지우기 | `docker compose down -v` |

`rehearsal/run.sh` 는 단계별 로그를 `rehearsal/logs/` 에 남깁니다.
