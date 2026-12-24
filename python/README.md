# 파이썬 실습

Rocky Linux 9의 Python 3.9에서 표준 라이브러리만으로 파일, CSV, 로그를 다루고 두 데이터를 대조하는 실습 파일입니다. 폴더 이름(`01`~`10`)은 편 번호입니다.

## 준비물

- Docker
- 9편만: 직접 빌드한 Oracle Database 19c Enterprise Edition 이미지 `oracle/database:19.3.0-ee` 와 비밀번호 파일 `oracle_pwd`(아래 "9편의 Oracle 컨테이너")
- 10편만: 인터넷이 되는 곳에서 받은 `openpyxl`, `et_xmlfile` wheel 파일(저장소에는 넣지 않았습니다)

## 실행

실습 이미지를 만들고 컨테이너를 띄웁니다. `python-lab:1` 은 Python 3.9, `python-lab-36:1` 은 비교용 Python 3.6입니다.

```bash
docker build -t python-lab:1 .
docker build -t python-lab-36:1 -f Dockerfile.py36 .
docker run -d --name python-lab python-lab:1
```

편 폴더를 컨테이너의 `~/work` 로 복사하고 소유자를 `ops` 로 바꿉니다. 아래는 3편의 예입니다.

```bash
docker exec python-lab mkdir -p /home/ops/work
docker cp 03 python-lab:/home/ops/work/
docker exec -u root python-lab chown -R ops:ops /home/ops/work/03
docker exec -it python-lab bash -c 'cd ~/work/03 && exec bash'
```

### 9편의 Oracle 컨테이너

19c 이미지 `oracle/database:19.3.0-ee` 는 Oracle이 공개한 [docker-images](https://github.com/oracle/docker-images/tree/main/OracleDatabase/SingleInstance) 빌드 스크립트에 설치 파일을 넣어 직접 빌드합니다. 빌드한 이미지는 라이선스 조건상 다른 사람에게 배포할 수 없습니다. 실습에서 만든 데이터베이스의 버전은 19.19.0.0.0입니다.

SYS 비밀번호는 `oracle_pwd` 파일로 넘깁니다. 처음 실행할 때는 데이터베이스를 만드느라 약 7분 걸립니다. 메모리는 노트북에서 다른 컨테이너와 함께 실행하려고 SGA 2048MB, PGA 512MB로 줄였습니다.

아래 명령은 `09` 폴더를 `python-lab` 에 복사한 뒤 이 폴더(`Dockerfile` 이 있는 폴더)에서 실행합니다.

```bash
read -rs 'P?Database password: ' && printf '%s' "$P" > oracle_pwd && unset P
chmod 600 oracle_pwd
docker run -d --name python-oracle \
  -e ORACLE_SID=ORCLCDB -e ORACLE_PDB=ORCLPDB1 \
  -e ORACLE_CHARACTERSET=AL32UTF8 -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 \
  -e INIT_SGA_SIZE=2048 -e INIT_PGA_SIZE=512 \
  -v ./oracle_pwd:/run/secrets/oracle_pwd:ro \
  -v python-oradata-19c:/opt/oracle/oradata \
  oracle/database:19.3.0-ee
until docker logs python-oracle 2>&1 | grep -q 'DATABASE IS READY TO USE!'; do sleep 10; done
docker exec -w /home/ops/work/09 python-lab python3 gen_source.py
docker cp python-lab:/home/ops/work/09/load.sql .
for f in 09/setup.sql load.sql 09/inject.sql 09/export.sql; do
  docker cp "$f" python-oracle:/tmp/
  docker exec python-oracle sqlplus -S / as sysdba "@/tmp/$(basename "$f")"
done
for f in db_account.csv db_tx.csv; do
  docker cp python-oracle:/tmp/$f .
  docker cp $f python-lab:/home/ops/work/09/
done
docker exec -w /home/ops/work/09 python-lab python3 verify.py
```

일부러 넣은 차이가 있으므로 `verify.py` 는 `차이 12건` 을 출력하고 종료 코드 1로 끝납니다. `oracle_pwd` 파일에는 비밀번호가 들어 있으므로 저장소에 넣지 않습니다. `read` 의 `'P?…'` 프롬프트 표기는 zsh의 문법이고, bash에서는 `read -rsp 'Database password: ' P` 로 입력받습니다.

### 10편의 테스트

10편의 테스트는 `10` 폴더에서 아래처럼 실행합니다.

```bash
PYTHONPATH=app python3 -m unittest discover -v -s tests
```

`01/match.py` 는 Python 3.10 문법이라 3.9에서 문법 오류가 나는 것을 보여 주는 예제입니다.
