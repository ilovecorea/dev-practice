#!/bin/bash
# 7편: EULA 에 동의한 Nexus 에 실습 설정을 만든다. change-admin-password.sh 를 실행한 폴더에서 실행한다.
#   - 표준프레임워크 저장소 프록시(egovframe-proxy)를 만들고 그룹 저장소 maven-public 에 추가
#   - 읽기 전용 역할(maven-read)과 developer 계정
#   - 반입용 호스티드 저장소(egov-offline, ALLOW_ONCE)와 올리기 전용 역할, deployer 계정
#   - Maven 설정 파일 settings-nexus.xml(maven-public), settings-offline.xml(egov-offline)
# 계정 비밀번호는 dev.pw, deployer.pw 파일에 저장한다. settings 파일에도 비밀번호가 들어가므로 umask 077 로 만든다.
set -euo pipefail
umask 077
PORT="${NEXUS_PORT:-18091}"
N="http://localhost:$PORT"
J='Content-Type: application/json'
A="admin:$(cat admin.pw)"

curl -s -o /dev/null -w "egovframe-proxy %{http_code}\n" -u "$A" -H "$J" \
  -X POST $N/service/rest/v1/repositories/maven/proxy -d '{
  "name":"egovframe-proxy","online":true,
  "storage":{"blobStoreName":"default","strictContentTypeValidation":true},
  "proxy":{"remoteUrl":"https://maven.egovframe.go.kr/maven/","contentMaxAge":1440,"metadataMaxAge":1440},
  "negativeCache":{"enabled":true,"timeToLive":1440},
  "httpClient":{"blocked":false,"autoBlock":true},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"PERMISSIVE"}}'
curl -s -o /dev/null -w "maven-public %{http_code}\n" -u "$A" -H "$J" \
  -X PUT $N/service/rest/v1/repositories/maven/group/maven-public -d '{
  "name":"maven-public","online":true,
  "storage":{"blobStoreName":"default","strictContentTypeValidation":true},
  "group":{"memberNames":["maven-releases","maven-snapshots","maven-central","egovframe-proxy"]}}'

curl -s -o /dev/null -w "maven-read %{http_code}\n" -u "$A" -H "$J" \
  -X POST $N/service/rest/v1/security/roles -d '{
  "id":"maven-read","name":"maven-read","description":"Maven read",
  "privileges":["nx-repository-view-maven2-*-read","nx-repository-view-maven2-*-browse"],"roles":[]}'
openssl rand -hex 12 | tr -d '\n' > dev.pw
jq -n --rawfile pw dev.pw '{userId:"developer",firstName:"dev",lastName:"user",
  emailAddress:"developer@example.com",password:$pw,status:"active",roles:["maven-read"]}' \
  | curl -s -o /dev/null -w "developer %{http_code}\n" -u "$A" -H "$J" \
    -X POST $N/service/rest/v1/security/users -d @-

curl -s -o /dev/null -w "egov-offline %{http_code}\n" -u "$A" -H "$J" \
  -X POST $N/service/rest/v1/repositories/maven/hosted -d '{
  "name":"egov-offline","online":true,
  "storage":{"blobStoreName":"default","strictContentTypeValidation":true,"writePolicy":"ALLOW_ONCE"},
  "maven":{"versionPolicy":"RELEASE","layoutPolicy":"STRICT"}}'
curl -s -o /dev/null -w "egov-offline-deploy %{http_code}\n" -u "$A" -H "$J" \
  -X POST $N/service/rest/v1/security/roles -d '{
  "id":"egov-offline-deploy","name":"egov-offline-deploy","description":"egov-offline upload",
  "privileges":["nx-repository-view-maven2-egov-offline-add","nx-repository-view-maven2-egov-offline-edit",
  "nx-repository-view-maven2-egov-offline-read","nx-repository-view-maven2-egov-offline-browse"],"roles":[]}'
openssl rand -hex 12 | tr -d '\n' > deployer.pw
jq -n --rawfile pw deployer.pw '{userId:"deployer",firstName:"deploy",lastName:"user",
  emailAddress:"deployer@example.com",password:$pw,status:"active",roles:["egov-offline-deploy"]}' \
  | curl -s -o /dev/null -w "deployer %{http_code}\n" -u "$A" -H "$J" \
    -X POST $N/service/rest/v1/security/users -d @-

sed -e "s#http://localhost:18091#$N#" -e "s#<password></password>#<password>$(cat dev.pw)</password>#" \
  "$(dirname "$0")/settings-nexus.xml.example" > settings-nexus.xml
sed 's#/repository/maven-public/#/repository/egov-offline/#' settings-nexus.xml > settings-offline.xml
echo "settings-nexus.xml, settings-offline.xml 을 만들었다"
