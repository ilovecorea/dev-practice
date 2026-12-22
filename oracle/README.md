# Oracle SQL 실습

Oracle Database 19c Enterprise Edition(19.19.0.0.0)으로 진행하는 SQL 실습 파일입니다. 26ai에서만 실행되는 문법을 보여 주는 단계는 `only26ai.txt` 에 적어 두었고, 그 출력은 26ai Free(23.26.4.0)에서 실행한 결과입니다. 실습 데이터는 작은 계좌·거래 스키마이고, 3편에서 계정을, 4편에서 테이블을, 5편에서 데이터를 만듭니다.

## 준비물

| 순번 | 도구 | 확인한 버전 |
| --- | --- | --- |
| 1 | Docker(Compose 포함) | 직접 빌드한 이미지 `oracle/database:19.3.0-ee`, 설치 파일 `LINUX.ARM64_1919000_db_home.zip` |
| 2 | SQLcl(`sqlcl` 명령) | 26.3.2 |

## 이미지 빌드

19c 이미지는 Oracle이 배포하지 않으므로 직접 빌드합니다. 설치 파일은 Oracle 계정으로 로그인해 받고, 라이선스(Oracle Technology Network License Agreement)는 개발과 시험 목적의 사용만 허락하므로 이 저장소에 넣지 않습니다. 빌드 방법은 Oracle SQL 실습 2편에 있고, 순서는 아래와 같습니다. 마지막 `sed` 는 Apple Silicon에서 빌드가 실패하는 문제를 고치는 명령입니다.

```bash
mkdir -p ~/oracle19c && cd ~/oracle19c
git clone --depth 1 --filter=blob:none --sparse https://github.com/oracle/docker-images.git
cd docker-images
git sparse-checkout set OracleDatabase/SingleInstance/dockerfiles
cd OracleDatabase/SingleInstance/dockerfiles
mv ~/Downloads/LINUX.ARM64_1919000_db_home.zip 19.3.0/
sed -i '' 's|hostname libxcrypt-compat|hostname $(grep -q "release 9" /etc/oracle-release \&\& echo libxcrypt-compat)|' 19.3.0/setupLinuxEnv.sh
./buildContainerImage.sh -v 19.3.0 -e
```

## 데이터베이스 실행

비밀번호 파일을 만들고 컨테이너를 실행합니다. 처음 실행할 때 데이터베이스를 새로 만들므로 준비까지 7분 정도 걸립니다. 실습 SQL은 SYSTEM 비밀번호를 `Oracle_123` 으로 적었으므로, 비밀번호 파일에도 같은 값을 넣습니다(`oracle_pwd.example` 참고).

```bash
cp oracle_pwd.example oracle_pwd
chmod 600 oracle_pwd
docker compose up -d
until docker logs oracle19c 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 2; done
```

## 실습 파일

`chNN/` 폴더가 편 번호이고, 폴더 안의 `steps.txt` 가 실행 순서입니다. `step 계정 파일 기대출력` 줄은 그 계정으로 SQL 파일을 실행하는 단계이고, `echo … > 파일` 줄은 SQL 파일을 만드는 명령입니다. `expected/` 에는 글에 실린 출력이 있습니다. 5편 이후 편은 데이터를 처음 상태로 되돌리는 `seed.sql` 로 시작하고, 이 파일은 그 편 폴더에 함께 있습니다.

SQL 파일 하나를 직접 실행하려면 셸 함수 `run` 을 만들어 씁니다.

```bash
run() { echo exit | sqlcl -S "$1@//localhost:1522/ORCLPDB1" @"$2"; }
cd ch05
run bank/Bank_123 seed.sql
run bank/Bank_123 select.sql
```

## 전체 실행과 출력 비교

`verify.sh` 는 편마다 `steps.txt` 순서대로 실행하고, 글에 실린 출력 줄이 실제 출력에 같은 순서로 나오는지 확인합니다. 3편은 계정을 만드는 편이므로, 새로 만든 데이터베이스에서 시작합니다. 실행 날짜나 내부 번호처럼 실행할 때마다 바뀌는 단계는 `varies.txt` 에 적어 두었고 비교하지 않습니다.

```bash
./verify.sh            # 3편부터 11편까지
./verify.sh 10 11      # 지정한 편만
ORACLE_PORT=1539 ./verify.sh   # 다른 포트로 띄운 데이터베이스
```

26ai 전용 단계(`only26ai.txt`)는 실행하지 않습니다. 2026-12-22 새로 만든 19c 데이터베이스에서 전체를 실행했을 때 결과는 `같음 118건, 다름 0건, 비교 생략 8건, 26ai 전용 13건` 이었습니다.

## 처음 상태로 되돌리기

볼륨까지 지우면 데이터베이스를 새로 만듭니다.

```bash
docker compose down -v
```
