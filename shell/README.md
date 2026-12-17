# 셸 스크립트 실습 파일

velog "셸 스크립트 실습" 시리즈 10편의 실습 파일입니다. 편 번호 폴더(`01`~`10`)에는 각 편 본문의 here document로 만드는 스크립트와 데이터 파일이 그대로 들어 있습니다.

## 준비물

- Docker
- 이 폴더의 `Dockerfile`로 만든 이미지 `shell-lab:1`(Rocky Linux 9, bash 5.1, ksh93, dash, ShellCheck)

## 실행

| 순번 | 할 일 | 명령 |
| --- | --- | --- |
| 1 | 이미지 만들기 | `docker build -t shell-lab:1 .` |
| 2 | 컨테이너 띄우기 | `docker run -d --name shell-lab shell-lab:1` |
| 3 | 복사할 폴더 만들기 | `docker exec shell-lab mkdir -p /home/ops/work` |
| 4 | 실습 파일 복사 | `docker cp 03 shell-lab:/home/ops/work/03` |
| 5 | 컨테이너에 들어가기 | `docker exec -it shell-lab bash` |
| 6 | 멈춘 컨테이너 다시 시작 | `docker start shell-lab` |

`docker cp` 로 복사한 파일은 root 소유가 되므로, 들어가기 전에 `docker exec -u root shell-lab chown -R ops:ops /home/ops/work` 로 소유자를 바꿉니다.

10편은 `--init` 을 붙인 컨테이너를 따로 띄워 실습합니다. 띄우는 명령은 10편의 실습 준비 절에 있습니다.
