#!/bin/bash
# 7편: 초기 관리자 비밀번호를 무작위 값으로 바꾼다.
# 비밀번호는 현재 폴더의 init.pw, admin.pw 파일에만 저장하고 화면에 출력하지 않는다.
# 권한 700 인 작업 폴더에서 실행한다.
set -euo pipefail
umask 077
N="http://localhost:${NEXUS_PORT:-18091}"
docker exec egov-nexus cat /nexus-data/admin.password > init.pw
openssl rand -hex 16 | tr -d '\n' > admin.pw
A="admin:$(cat init.pw)"
curl -s -o /dev/null -w "%{http_code}\n" -u "$A" \
  -X PUT -H 'Content-Type: text/plain' --data-binary @admin.pw \
  "$N/service/rest/v1/security/users"/admin/change-password
