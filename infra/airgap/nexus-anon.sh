#!/bin/bash
# 실습용 Nexus에서 익명 접근을 켠다. 처음 기동하면 익명 접근이 꺼져 있다.
# 관리자 임시 비밀번호는 컨테이너 안의 admin.password 파일에서 읽고, 화면에 출력하지 않는다.
# 사용법: ./nexus-anon.sh <컨테이너 이름>
c=$1
pw=$(docker exec "$c" cat /nexus-data/admin.password)
docker exec -e PW="$pw" "$c" sh -c 'curl -s -o /dev/null -w "익명 접근 설정 HTTP %{http_code}\n" -u "admin:$PW" -X PUT \
  -H "Content-Type: application/json" http://localhost:8081/service/rest/v1/security/anonymous \
  -d "{\"enabled\":true,\"userId\":\"anonymous\",\"realmName\":\"NexusAuthorizingRealm\"}"'
