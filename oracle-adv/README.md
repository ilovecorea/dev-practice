# Oracle 실습 심화

Oracle AI Database 26ai Free(컨테이너 이미지 `23.26.4.0`)로 진행하는 Oracle 심화 실습 파일입니다. SQL은 컨테이너 안의 SQL*Plus로 실행하므로 Mac에 Oracle 클라이언트를 따로 설치하지 않아도 됩니다.

## 준비물

| 순번 | 도구 | 쓰는 곳 |
| --- | --- | --- |
| 1 | Docker Desktop(또는 Docker Engine과 Compose) | 모든 편 |
| 2 | JDK 25 | 12편 JDBC 예제(`jdbc/`) |

## 데이터베이스 실행

비밀번호 파일을 만들고 컨테이너를 실행합니다. 실습 SQL은 SYSTEM 비밀번호를 `Oracle_123` 으로 적었으므로, 비밀번호 파일에도 같은 값을 넣습니다(`oracle_pwd.example` 참고). 컨테이너 이름은 `oracle-adv` 이고 호스트 포트는 1523입니다.

```bash
cp oracle_pwd.example oracle_pwd
chmod 600 oracle_pwd
docker compose up -d
until docker logs oracle-adv 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 2; done
```

## 실습 데이터

1편의 두 파일이 실습 계정 `bank` 와 고객 500명, 계좌 1,000개, 거래 50만 건을 만듭니다. 2편 이후 편은 이 데이터에서 시작합니다.

```bash
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 oracle-adv sqlplus -s / as sysdba < sql/01-schema.sql
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 oracle-adv sqlplus -s bank/Bank_123@localhost:1521/FREEPDB1 < sql/01-data.sql
```

## 실습 파일

`sql/` 의 파일 이름 앞 두 자리가 편 번호입니다. 관리자 권한이 필요한 파일은 `/ as sysdba` 로, 나머지는 실습 계정으로 실행합니다. 어느 계정으로 실행하는지는 글의 명령을 따릅니다.

```bash
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 oracle-adv sqlplus -s / as sysdba < sql/01-instance.sql
```

`jdbc/` 는 12편의 JDBC 예제이고, 실행 방법은 `jdbc/README.md` 에 있습니다.

## 처음 상태로 되돌리기

볼륨까지 지우면 데이터베이스를 새로 만듭니다.

```bash
docker compose down -v
```
