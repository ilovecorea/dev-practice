# 전자정부 표준프레임워크 실습 심화

전자정부 표준프레임워크의 버전 업그레이드, 보안 패치 확인, 폐쇄망 빌드, 컨테이너 배포를 실습한 코드다.

## 준비물

- JDK 17 이상. 업그레이드 예제의 4.3.2 WAR를 업그레이드 전과 같은 환경에서 빌드하려면 JDK 8을 쓴다. 빌드 도구는 포함된 Wrapper(`./mvnw`)가 내려받는다.
- 인터넷 연결. 표준프레임워크 라이브러리는 Maven Central과 표준프레임워크 Maven 저장소(`https://maven.egovframe.go.kr/maven/`)에서 받는다.
- Docker. WAR를 Tomcat에 배포하거나, 이미지를 만들거나, Nexus를 실행할 때 쓴다.
- kind와 kubectl. 쿠버네티스 배포를 실습할 때 쓴다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `upgrade/board-4.3.2` | 공식 예제 `egovframe-web-sample` 의 `v4.1.0` 태그를 실행환경 4.3.2로 올린 프로젝트 |
| 2 | `upgrade/board-5.1.0` | `board-4.3.2` 를 실행환경 5.1.0, Java 17, Jakarta EE로 올린 프로젝트 |
| 3 | `redos` | `AntPathMatcher` 의 ReDoS 수정을 원본 5.3.39와 `5.3.39-egov.2` 로 비교하는 코드 |
| 4 | `board-app` | 코드 생성 MCP 서버로 만든 게시판에 Actuator, Dockerfile, 쿠버네티스 매니페스트(`k8s/`)를 더한 프로젝트 |
| 5 | `nexus` | 내부 Maven 저장소(Nexus)를 실행하고 설정하는 스크립트와 반입 파일을 올리는 스크립트 |
| 6 | `kind` | 실습용 kind 클러스터 설정과 글 등록 스크립트 |

Spring Modulith 공통컴포넌트와 Spring AI 예제는 표준프레임워크센터의 저장소를 그대로 받아 실행했으므로 이 폴더에 넣지 않았다.

## 업그레이드 예제

두 프로젝트는 같은 WAR 이름(`board-1.0.0.war`)을 쓰므로 하나씩 빌드한다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 4.3.2 WAR 빌드 | `./mvnw -f upgrade/board-4.3.2/pom.xml clean verify` |
| 2 | 5.1.0 WAR 빌드 | `./mvnw -f upgrade/board-5.1.0/pom.xml clean verify` |
| 3 | 4.3.2 WAR를 Tomcat 9에 배포 | `docker run -d --name egov43 -p 18092:8080 -v "$PWD/upgrade/board-4.3.2/target/board-1.0.0.war:/usr/local/tomcat/webapps/board.war:ro" tomcat:9.0-jdk8-temurin` |
| 4 | 5.1.0 WAR를 Tomcat 10.0에 배포 | `docker run -d --name egov51 -p 18091:8080 -v "$PWD/upgrade/board-5.1.0/target/board-1.0.0.war:/usr/local/tomcat/webapps/board.war:ro" tomcat:10.0-jdk17-temurin` |

배포한 뒤 `http://localhost:18092/board/egovSampleList.do` 와 `http://localhost:18091/board/egovSampleList.do` 에서 목록 화면을 확인한다. 5.1.0 WAR는 Tomcat 9에서 기동하지 않는다. Tomcat 9는 `javax.servlet` 을 쓰고, 5.1.0 WAR는 `jakarta.servlet` 을 쓰기 때문이다.

## ReDoS 비교

`run.sh` 는 원본 `spring-core` 5.3.39와 `5.3.39-egov.2` 를 `redos/lib/` 에 내려받은 뒤 같은 코드를 두 번 실행한다. 처리 시간은 실행하는 PC에 따라 다르다.

```bash
./redos/run.sh
```

## board-app과 쿠버네티스

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 빌드 | `./mvnw -f board-app/pom.xml clean package` |
| 2 | 이미지 만들기 | `docker build -t board-app:1.0.0 board-app` |
| 3 | 클러스터 만들기 | `kind create cluster --name egov --config kind/kind-egov.yaml` |
| 4 | 이미지를 노드에 넣기 | `kind load docker-image board-app:1.0.0 --name egov` |
| 5 | 배포 | `kubectl apply -k board-app/k8s` |
| 6 | 배포 완료 대기 | `kubectl -n egov rollout status deploy/board-app` |
| 7 | 클러스터 지우기 | `kind delete cluster --name egov` |

`board-app/k8s` 의 매니페스트는 실습을 마친 상태다. Pod 수는 2이고, ConfigMap에는 시간대(`TZ`)와 JVM 언어 설정(`JAVA_TOOL_OPTIONS`)이 들어 있다.

글 등록은 클러스터 안의 `curl` Pod에서 확인한다.

```bash
kubectl -n egov run client --image=curlimages/curl:8.17.0 --restart=Never --command -- sleep 3600
kubectl -n egov wait --for=condition=Ready pod/client
kubectl -n egov cp kind/post.sh client:/tmp/post.sh
kubectl -n egov exec client -- sh /tmp/post.sh http://board-app "첫 게시글"
```

`spring-boot-starter-actuator` 는 `pom.xml` 의 `dependencies` 맨 끝에 있다. 이 의존성을 `spring-boot-starter-web` 보다 앞에 두면 Logback이 함께 들어가 Log4j2와 충돌하고, 애플리케이션이 시작하지 못한다.

## Nexus

스크립트는 권한 700인 작업 폴더에서 실행한다. 비밀번호는 그 폴더의 `*.pw` 파일과 `settings-*.xml` 파일에만 저장된다.

```bash
mkdir -m 700 -p ~/egov-nexus && cd ~/egov-nexus
```

Nexus를 실행하고 관리자 비밀번호를 바꾼다. `<이 폴더>` 에는 이 저장소의 `egov-adv-practice` 폴더 경로를 넣는다.

```bash
<이 폴더>/nexus/start.sh
<이 폴더>/nexus/change-admin-password.sh
```

Nexus는 최종 사용자 라이선스 계약(EULA)에 동의해야 저장소 요청을 처리한다. 아래 명령으로 계약서 주소를 확인하고, 계약 내용을 읽은 뒤 동의한다.

```bash
N=http://localhost:18091
A="admin:$(cat admin.pw)"
curl -s -u "$A" $N/service/rest/v1/system/eula > eula.json
jq -r '.accepted, .disclaimer' eula.json
jq '.accepted=true' eula.json | curl -s -o /dev/null -w "%{http_code}\n" \
  -u "$A" -H 'Content-Type: application/json' \
  -X POST $N/service/rest/v1/system/eula -d @-
```

동의한 뒤 저장소와 계정, Maven 설정 파일을 만든다.

```bash
<이 폴더>/nexus/configure.sh
```

반입한 로컬 저장소는 `deployer` 계정으로 호스티드 저장소에 올린다.

```bash
NEXUS_USER=deployer NEXUS_PASSWORD="$(cat deployer.pw)" \
  <이 폴더>/nexus/upload-repo.sh m2-nexus http://localhost:18091/repository/egov-offline
```
