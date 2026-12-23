# 금융 시스템 인프라 실습

Docker Compose로 작은 서버 구성을 띄우고, 장애를 일부러 일으켜 인프라 동작을 확인하는 실습 파일입니다.

## 준비물

- Docker(Docker Compose 포함). Java 코드도 `eclipse-temurin:25-jdk` 컨테이너 안에서 실행하므로 따로 설치하지 않아도 됩니다.
- Lima(`raid` 폴더의 RAID 실습만. macOS는 `brew install lima`)
- Oracle Database 19c 이미지 `oracle/database:19.3.0-ee`(루트와 `pool` 폴더만). 이 이미지는 배포할 수 없으므로, [Oracle SQL 실습 2편](https://velog.io/@ilovecorea/oracle-02-install)의 방법으로 직접 빌드합니다. 볼륨이 비어 있으면 컨테이너가 데이터베이스(CDB `ORCLCDB`, PDB `ORCLPDB1`)를 새로 만들므로 처음 실행할 때 6분 안팎이 걸립니다. 준비가 끝나면 `docker logs <컨테이너>` 에 `DATABASE IS READY TO USE!` 가 나옵니다. 노트북에서 다른 실습과 함께 띄울 수 있게 SGA는 2048MB, PGA는 512MB로 지정했습니다.

비밀번호, 개인 키, 인증서 파일은 저장소에 넣지 않습니다.

- `oracle_pwd.txt`: 실습용 Oracle 관리자 비밀번호 파일입니다. `oracle_pwd.txt.example` 을 복사해 만들거나, 아래 명령으로 만듭니다.
  ```bash
  (umask 077; cp oracle_pwd.txt.example oracle_pwd.txt)
  ```
- `dns/certs/`, `dns/server/`: `dns/make-certs.sh` 가 만듭니다.

## 실행

명령은 표의 폴더에서 실행합니다. 각 폴더의 `compose.yaml` 로 실습 환경을 띄우고, 끝나면 `docker compose down -v` 로 지웁니다. 루트와 `pool` 폴더에서 `-v` 를 붙이면 Oracle 데이터베이스 볼륨도 지워지므로, 다음에 띄울 때 데이터베이스를 다시 만듭니다.

| 폴더 | 내용 | 실행 |
| --- | --- | --- |
| `.`(루트), `db`, `was`, `web` | 웹 서버, WAS, Oracle Database 19c로 만든 기본 구성 | `docker compose up -d --build` 후 `docker exec -i infra-db sqlplus -s / as sysdba < db/01_setup.sql` |
| `mem`, `srv` | 메모리와 CPU 지표 확인 | `docker run --rm -v $PWD/mem:/app -w /app eclipse-temurin:25-jdk java Alloc.java` |
| `raid` | 루프 장치로 만든 디스크로 RAID 구성과 디스크 장애 | Lima 가상 머신 안에서 `sudo ./raid-lab.sh` |
| `stor` | 백업 방식별 크기와 복구 시간 비교 | 컨테이너 안에서 `./backup-lab.sh`, `./restore-lab.sh` |
| `tcp` | TCP 연결, 시간 초과, 연결 거부 | `docker compose up -d` 후 `java Connect.java <호스트> <포트>` |
| `fw` | 구간별 방화벽 정책과 연결 점검 | `docker compose up -d`, `./policy-v1.sh`, `./check.sh` |
| `lb` | HAProxy 부하 분산, 상태 검사, 세션 유지 | `docker compose up -d`, `./loop.sh` |
| `dns` | 내부 DNS, 캐시 시간, 인증서 교체와 체인 | `./make-certs.sh`, `docker compose up -d`, `./check-cert.sh <호스트>` |
| `pool` | Tomcat 스레드 풀, 연결 대기열, DB 커넥션 풀 고갈 | `docker compose up -d`, `./burst.sh <N> <경로>` |
| `ha` | 액티브-스탠바이와 액티브-액티브, Tomcat 세션 복제 | `docker compose up -d`, `./kill-at.sh <초> <컨테이너>` |
| `dr` | PostgreSQL 비동기와 동기 복제, 재해복구센터 전환 | `docker compose up -d`, `./delay.sh 20`, `./sync.sh on`, `./failover.sh` |
| `airgap` | Nexus로 라이브러리를 반입해 폐쇄망에서 Maven 빌드 | `docker compose up -d nexus-out build-out`, `./nexus-anon.sh ag-nexus-out`, `./nexus-eula.sh ag-nexus-out` |

`airgap` 의 `nexus-eula.sh` 는 Sonatype Nexus Community Edition의 최종 사용자 라이선스(EULA)를 수락합니다. 실행하기 전에 EULA 원문을 읽고 소프트웨어 사용 기준에 맞는지 확인합니다.
