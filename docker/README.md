# Docker 실습

Docker 실습 3~8편에서 만드는 파일입니다. 1편과 2편은 명령만 실행하므로 파일이 없습니다.

`chNN` 폴더에는 그 편을 끝냈을 때의 실습 폴더가 그대로 들어 있습니다. 그래서 폴더 하나만 받아도 그 편의 명령을 실행할 수 있습니다. 앞 편에서 만든 파일은 뒤 편 폴더에도 들어 있습니다.

| 순번 | 폴더 | 편 | 들어 있는 파일 |
| --- | --- | --- | --- |
| 1 | `ch03/` | 3편 Dockerfile | `hello-java/App.java`, `Dockerfile` |
| 2 | `ch04/` | 4편 멀티 스테이지 빌드 | `Dockerfile.multistage`, `Dockerfile.alpine`, `layer-test/` |
| 3 | `ch05/` | 5편 볼륨 | 방문 횟수를 파일에 기록하는 `App.java`, `Dockerfile.volume` |
| 4 | `ch06/` | 6편 네트워크 | nginx 프록시 설정 `proxy/default.conf` |
| 5 | `ch07/` | 7편 Compose | `compose.yaml`, 이름을 다시 조회하게 고친 `proxy/default.conf` |
| 6 | `ch08/` | 8편 레지스트리 | 레지스트리의 이미지를 쓰게 고친 `compose.yaml` |

## 준비물

- Docker(Docker Desktop, OrbStack 등)와 Docker Compose

실습에는 맥의 8090번 포트(프록시)와 5001번 포트(레지스트리)를 씁니다.

## 실행

편마다 그 편의 폴더로 이동한 뒤 글의 명령을 실행합니다. 아래는 편별로 처음 실행하는 명령입니다.

| 순번 | 폴더 | 명령 |
| --- | --- | --- |
| 1 | `ch03/hello-java` | `docker build -t hello-java:1.0 .` |
| 2 | `ch04/hello-java` | `docker build -f Dockerfile.multistage -t hello-java:2.0 .` |
| 3 | `ch05/hello-java` | `docker build -f Dockerfile.alpine -t hello-java:3.0 .` |
| 4 | `ch06` | `docker build -f hello-java/Dockerfile.alpine -t hello-java:3.0 hello-java` |
| 5 | `ch07` | `docker compose up -d` |
| 6 | `ch08` | 아래 "8편 실행 순서" 참고 |

7편은 실행한 뒤 프록시에 요청을 보내 확인합니다.

```bash
curl localhost:8090
```

```text
hello from f50159f53d37 (1)
```

`from` 뒤의 값은 컨테이너 ID라서 실행할 때마다 다릅니다.

### 8편 실행 순서

`ch08/compose.yaml` 은 레지스트리(`localhost:5001`)에 올린 이미지를 씁니다. 그래서 레지스트리를 먼저 실행하고 이미지를 올린 뒤에 Compose를 실행합니다.

```bash
docker run -d --name registry -p 5001:5000 -v registry-data:/var/lib/registry registry:3
```

```bash
docker build -f hello-java/Dockerfile.alpine -t hello-java:3.0 hello-java
```

```bash
docker tag hello-java:3.0 localhost:5001/hello-java:3.0
```

```bash
docker push localhost:5001/hello-java:3.0
```

```bash
docker compose up -d
```

## 정리

Compose로 실행한 컨테이너와 볼륨은 아래 명령으로 지웁니다.

```bash
docker compose down -v
```

8편의 레지스트리 컨테이너와 볼륨은 따로 지웁니다.

```bash
docker rm -f registry
```

```bash
docker volume rm registry-data
```
