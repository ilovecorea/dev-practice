#!/usr/bin/env bash
# 3편의 Nexus에 폐쇄망 Nexus 역할을 하는 저장소를 더한다.
#   1) airgap-hosted : 반입한 파일을 올리는 Maven 호스티드 저장소(배포 정책 ALLOW_ONCE)
#   2) airgap-public : airgap-hosted 와 maven-releases 를 묶은 그룹. 프록시 저장소를 넣지 않는다.
#   3) build-dist    : Maven과 Gradle 배포판을 올리는 raw 호스티드 저장소
#   4) 역할 권한 추가 : maven-reader 는 airgap-public 과 build-dist 읽기,
#                       maven-deployer 는 airgap-hosted 와 build-dist 배포
# 3편의 nexus/setup-nexus.sh 를 먼저 실행해 두어야 한다. 관리자 비밀번호는 read -s 로 입력받는다.
set -euo pipefail

API=http://localhost:8081/service/rest/v1
printf 'admin 비밀번호: '; read -rs NEW_PW; echo

# 1) 반입 파일을 올리는 호스티드 저장소. 같은 경로의 파일은 한 번만 올라간다(ALLOW_ONCE).
curl -s -o /dev/null -w 'airgap-hosted 생성 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X POST $API/repositories/maven/hosted -d '{
  "name": "airgap-hosted", "online": true,
  "storage": {"blobStoreName": "default", "strictContentTypeValidation": true,
              "writePolicy": "ALLOW_ONCE"},
  "maven": {"versionPolicy": "RELEASE", "layoutPolicy": "PERMISSIVE"}
}'

# 2) 폐쇄망 그룹. 기관 아티팩트(maven-releases)를 먼저, 반입한 파일(airgap-hosted)을 나중에 찾는다.
curl -s -o /dev/null -w 'airgap-public 생성 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X POST $API/repositories/maven/group -d '{
  "name": "airgap-public", "online": true,
  "storage": {"blobStoreName": "default", "strictContentTypeValidation": false},
  "group": {"memberNames": ["maven-releases", "airgap-hosted"]}
}'

# 3) 배포판을 형식 없이 그대로 보관하는 raw 호스티드 저장소.
curl -s -o /dev/null -w 'build-dist 생성 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X POST $API/repositories/raw/hosted -d '{
  "name": "build-dist", "online": true,
  "storage": {"blobStoreName": "default", "strictContentTypeValidation": false,
              "writePolicy": "ALLOW_ONCE"}
}'

# 4) 역할에 권한을 더한다. 역할을 바꿀 때는 권한 목록 전체를 다시 보낸다.
curl -s -o /dev/null -w '역할 maven-reader 변경 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X PUT $API/security/roles/maven-reader -d '{
  "id": "maven-reader", "name": "maven-reader", "description": "maven-public, airgap-public, build-dist 읽기",
  "privileges": ["nx-repository-view-maven2-maven-public-read",
                 "nx-repository-view-maven2-maven-public-browse",
                 "nx-repository-view-maven2-airgap-public-read",
                 "nx-repository-view-maven2-airgap-public-browse",
                 "nx-repository-view-raw-build-dist-read",
                 "nx-repository-view-raw-build-dist-browse"],
  "roles": []
}'
curl -s -o /dev/null -w '역할 maven-deployer 변경 %{http_code}\n' -u "admin:$NEW_PW" \
  -H 'Content-Type: application/json' -X PUT $API/security/roles/maven-deployer -d '{
  "id": "maven-deployer", "name": "maven-deployer", "description": "호스티드 저장소 배포",
  "privileges": ["nx-repository-view-maven2-maven-releases-add",
                 "nx-repository-view-maven2-maven-releases-edit",
                 "nx-repository-view-maven2-maven-releases-read",
                 "nx-repository-view-maven2-maven-snapshots-add",
                 "nx-repository-view-maven2-maven-snapshots-edit",
                 "nx-repository-view-maven2-maven-snapshots-read",
                 "nx-repository-view-maven2-airgap-hosted-add",
                 "nx-repository-view-maven2-airgap-hosted-edit",
                 "nx-repository-view-maven2-airgap-hosted-read",
                 "nx-repository-view-raw-build-dist-add",
                 "nx-repository-view-raw-build-dist-edit",
                 "nx-repository-view-raw-build-dist-read"],
  "roles": ["maven-reader"]
}'
