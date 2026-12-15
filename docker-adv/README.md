# Docker 실습 심화

Docker 실습 심화 2, 3, 5~8편에서 만드는 파일입니다. 1편과 4편은 명령만 실행하므로 파일이 없습니다.

`chNN` 폴더 아래의 폴더 이름은 글에서 만든 작업 폴더 이름과 같습니다. 파일은 글에서 처음 만든 내용 그대로입니다. 글에서 파일을 고치는 단계(5편의 `sed`, `echo >>` 등)는 글의 명령대로 직접 실행합니다.

| 순번 | 폴더 | 편 | 들어 있는 파일 |
| --- | --- | --- | --- |
| 1 | `ch02/adv02-cgroup/` | 2편 cgroup | CPU 사용량을 계산하는 `cpu-use`, `Dockerfile` |
| 2 | `ch03/adv03-app/` | 3편 overlayfs | `hello.sh`, `Dockerfile`, `Dockerfile.other` |
| 3 | `ch05/buildkit/` | 5편 BuildKit | `app.py`, `requirements.txt`, `Dockerfile.slow`, `Dockerfile`, `Dockerfile.cache` |
| 4 | `ch06/app/` | 6편 rootless | `USER` 를 지정한 `Dockerfile` |
| 5 | `ch06/tools/` | 6편 rootless | setuid 실습용 `Dockerfile`, seccomp 프로필 `no-chmod.json` |
| 6 | `ch07/adv07/` | 7편 공급망 보안 | `upgrade/Dockerfile`, 서명 실습용 `app/Dockerfile`, `app2/Dockerfile` |
| 7 | `ch08/adv08-health/` | 8편 문제 해결 | HEALTHCHECK를 추가한 `Dockerfile` |

## 준비물

- Docker(Docker Desktop, OrbStack 등)

1편, 3편, 4편의 실습은 대부분 `--privileged` 로 실행한 실습 컨테이너 안에서 진행합니다. 6편의 userns-remap과 rootless 모드 실습도 `--privileged` 로 실행한 `docker:dind` 컨테이너에서 진행합니다. `--privileged` 컨테이너는 Docker 가상 머신의 커널과 장치를 제한 없이 다룰 수 있으므로, 실습에만 쓰고 마치면 지웁니다.

실습에는 맥의 5005번 포트(5편 레지스트리), 8005번과 8006번 포트(5편 앱), 5007번 포트(7편 레지스트리), 18080번 포트(8편 포트 충돌)를 씁니다.

## 실행

편마다 그 편의 폴더로 이동한 뒤 글의 명령을 실행합니다. 아래는 편별로 처음 실행하는 명령입니다.

| 순번 | 편 | 폴더 | 명령 |
| --- | --- | --- | --- |
| 1 | 1편 | 없음 | `docker run -d --privileged --name ns-lab ubuntu:24.04 sleep infinity` |
| 2 | 2편 | `ch02/adv02-cgroup` | `docker build -t adv02-stress:1 .` |
| 3 | 3편 | 없음 | `docker run -d --privileged --name adv03-lab ubuntu:24.04 sleep infinity` |
| 4 | 3편 | `ch03/adv03-app` | `docker build -t adv03-app:1 .` |
| 5 | 4편 | 없음 | `docker run -d --privileged --pid=host --name adv04-lab ubuntu:24.04 sleep infinity` |
| 6 | 5편 | `ch05/buildkit` | `docker build -f Dockerfile.slow -t adv05-slow .` |
| 7 | 6편 | `ch06/app` | `docker build -t adv06-app:1 .` |
| 8 | 6편 | `ch06/tools` | `docker build -t adv06-tools:1 .` |
| 9 | 7편 | `ch07/adv07` | `docker build -t adv07-py:upgraded upgrade` |
| 10 | 8편 | `ch08/adv08-health` | `docker build -q -t adv08-health:1 .` |

3편은 "컨테이너의 파일 시스템 확인하기" 절부터 `ch03/adv03-app` 을 씁니다. 7편은 Trivy 검사와 cosign 서명을 모두 `ch07/adv07` 에서 실행합니다. cosign 키(`cosign.key`, `cosign.pub`)와 서명 설정 파일(`signing-config.json`)은 글의 명령으로 이 폴더에 만듭니다.
