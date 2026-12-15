#!/bin/bash
# 실습용 Nexus Community Edition의 최종 사용자 라이선스(EULA)를 REST API로 수락한다.
# 실습한 Nexus 3.99.2 Community Edition은 EULA를 수락하기 전에는 저장소 요청을 거부한다(HTTP 403).
# 수락 요청에는 GET 으로 받은 안내 문구(disclaimer)를 그대로 넣어야 한다.
# 사용법: ./nexus-eula.sh <컨테이너 이름>
c=$1
pw=$(docker exec "$c" cat /nexus-data/admin.password)
docker exec -e PW="$pw" "$c" sh -c '
u=http://localhost:8081/service/rest/v1/system/eula
body=$(curl -s -u "admin:$PW" $u | sed "s/\"accepted\" *: *false/\"accepted\" : true/")
curl -s -o /dev/null -w "EULA 수락 HTTP %{http_code}\n" -u "admin:$PW" -X POST -H "Content-Type: application/json" $u -d "$body"
curl -s -u "admin:$PW" $u | grep -o "\"accepted\" *: *[a-z]*"'
