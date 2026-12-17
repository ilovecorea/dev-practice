# 파이썬 실습

Rocky Linux 9의 Python 3.9에서 표준 라이브러리만으로 파일, CSV, 로그를 다루고 두 데이터를 대조하는 실습 파일입니다. 폴더 이름(`01`~`10`)은 편 번호입니다.

## 준비물

- Docker
- 9편만: Oracle Database Free 이미지(`container-registry.oracle.com/database/free:23.26.4.0`)와 비밀번호 파일 `oracle_pwd`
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

10편의 테스트는 `10` 폴더에서 아래처럼 실행합니다.

```bash
PYTHONPATH=app python3 -m unittest discover -v -s tests
```

`01/match.py` 는 Python 3.10 문법이라 3.9에서 문법 오류가 나는 것을 보여 주는 예제입니다.
