#!/usr/bin/env bash
# 처음 실행한 Nexus에 3편의 설정을 REST API로 적용한다.
#   1) 관리자(admin) 비밀번호 변경
#   2) EULA 동의(내용을 보여 주고 yes 를 입력해야 진행한다)
#   3) 프록시 저장소 egovframe-proxy, gradle-plugins-proxy 생성
#   4) maven-public 그룹의 멤버 순서 지정
#   5) 역할 maven-reader, maven-deployer 와 계정 dev, ci-deploy 생성
# 비밀번호는 화면에 출력하지 않고 read -s 로 입력받는다.
# 준비물: docker, curl, python3(JSON을 만들 때 쓴다)
set -euo pipefail

N=http://localhost:8081
API=$N/service/rest/v1
USERS_API=$API/security/users   # 계정 API

# JSON 문자열 안에 비밀번호를 안전하게 넣으려고 python3 으로 따옴표 처리를 한다.
json_str() { python3 -c 'import json,sys; print(json.dumps(sys.argv[1]))' "$1"; }

# 1) 관리자 비밀번호 변경. 처음 비밀번호는 /nexus-data/admin.password 에 있다.
INIT=$(docker exec nexus cat /nexus-data/admin.password)
printf '새 admin 비밀번호: '; read -rs NEW_PW; echo
curl -s -o /dev/null -w 'admin 비밀번호 변경 %{http_code}\n' -u "admin:$INIT" \
  -X PUT -H 'Content-Type: text/plain' --data "$NEW_PW" \
  "$USERS_API/admin/change-password"

# 2) EULA 동의. 3.77.0부터는 동의하기 전에는 관리자 계정으로도 저장소 요청이 403으로 막힌다.
EULA=$(curl -s -u "admin:$NEW_PW" $API/system/eula)
echo "$EULA"
printf 'EULA 내용을 확인했고 동의하면 yes 를 입력한다: '; read -r ANSWER
if [ "$ANSWER" != "yes" ]; then
  echo "EULA에 동의하지 않아 멈춘다."; exit 1
fi
# 받은 응답에서 accepted 만 true 로 바꿔 보낸다.
echo "$EULA" | python3 -c 'import json,sys; d=json.load(sys.stdin); d["accepted"]=True; print(json.dumps(d))' \
  | curl -s -o /dev/null -w 'EULA 동의 %{http_code}\n' -u "admin:$NEW_PW" \
      -H 'Content-Type: application/json' -X POST $API/system/eula -d @-

# 3) 프록시 저장소. remoteUrl 의 파일을 대신 받아 보관한다.
#    contentMaxAge -1: 받은 아티팩트는 다시 확인하지 않는다(릴리스 파일은 바뀌지 않는다).
#    metadataMaxAge 1440: maven-metadata.xml 은 하루마다 다시 확인한다.
make_proxy() {
  curl -s -o /dev/null -w "프록시 $1 생성 %{http_code}\n" -u "admin:$NEW_PW" \
    -H 'Content-Type: application/json' -X POST $API/repositories/maven/proxy -d '{
    "name": "'"$1"'",
    "online": true,
    "storage": {"blobStoreName": "default", "strictContentTypeValidation": true},
    "proxy": {"remoteUrl": "'"$2"'",
              "contentMaxAge": -1, "metadataMaxAge": 1440},
    "negativeCache": {"enabled": true, "timeToLive": 1440},
    "httpClient": {"blocked": false, "autoBlock": true},
    "maven": {"versionPolicy": "RELEASE", "layoutPolicy": "PERMISSIVE"}
  }'
}
make_proxy egovframe-proxy https://maven.egovframe.go.kr/maven/
make_proxy gradle-plugins-proxy https://plugins.gradle.org/m2/

# 4) 그룹 멤버 순서. 호스티드 저장소를 먼저, 프록시 저장소를 나중에 둔다.
#    Nexus는 첫 번째 멤버부터 차례로 찾는다.
curl -s -o /dev/null -w 'maven-public 그룹 변경 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X PUT \
  $API/repositories/maven/group/maven-public -d '{
  "name": "maven-public", "online": true,
  "storage": {"blobStoreName": "default", "strictContentTypeValidation": false},
  "group": {"memberNames": ["maven-releases", "maven-snapshots", "maven-central",
                           "egovframe-proxy", "gradle-plugins-proxy"]}
}'

# 5) 역할. 권한 이름은 nx-repository-view-maven2-<저장소>-<동작> 꼴이다.
#    maven-reader: maven-public 그룹을 읽기만 한다(개발자).
curl -s -o /dev/null -w '역할 maven-reader 생성 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X POST $API/security/roles -d '{
  "id": "maven-reader", "name": "maven-reader", "description": "maven-public 읽기",
  "privileges": ["nx-repository-view-maven2-maven-public-read",
                 "nx-repository-view-maven2-maven-public-browse"],
  "roles": []
}'
#    maven-deployer: maven-reader 의 권한에 더해 호스티드 저장소에 배포한다(CI 서버).
curl -s -o /dev/null -w '역할 maven-deployer 생성 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X POST $API/security/roles -d '{
  "id": "maven-deployer", "name": "maven-deployer", "description": "호스티드 저장소 배포",
  "privileges": ["nx-repository-view-maven2-maven-releases-add",
                 "nx-repository-view-maven2-maven-releases-edit",
                 "nx-repository-view-maven2-maven-releases-read",
                 "nx-repository-view-maven2-maven-snapshots-add",
                 "nx-repository-view-maven2-maven-snapshots-edit",
                 "nx-repository-view-maven2-maven-snapshots-read"],
  "roles": ["maven-reader"]
}'

# 계정. 사용자 ID, 비밀번호, 역할을 보낸다.
make_user() {
  local id=$1 role=$2 pw
  printf '%s 계정 비밀번호: ' "$id"; read -rs pw; echo
  curl -s -o /dev/null -w "계정 $id 생성 %{http_code}\n" -u "admin:$NEW_PW" \
    -H 'Content-Type: application/json' -X POST "$USERS_API" -d '{
    "userId": "'"$id"'", "firstName": "'"$id"'", "lastName": "user",
    "emailAddress": "'"$id"'@example.com", "password": '"$(json_str "$pw")"',
    "status": "active", "roles": ["'"$role"'"]
  }'
}
make_user dev maven-reader
make_user ci-deploy maven-deployer
