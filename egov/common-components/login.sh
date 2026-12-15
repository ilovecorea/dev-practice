#!/bin/bash
# 8편: 로그인 화면에서 CSRF 토큰을 받은 뒤 업무사용자로 로그인하고, 응답 코드와 이동할 주소를 출력한다.
#   사용: PW=<초기 비밀번호> ./login.sh [사용자 ID] [주소]
#   예)  PW=... ./login.sh TEST1 http://localhost:18088
# 초기 비밀번호는 공통컴포넌트 README 에 있다. 비밀번호를 이 파일에 적지 않는다.
set -euo pipefail
: "${PW:?PW 환경 변수에 비밀번호를 넣는다}"
ID="${1:-TEST1}"
BASE="${2:-http://localhost:18088}"
W=$(mktemp -d)
trap 'rm -rf "$W"' EXIT
curl -s -c "$W/j" -b "$W/j" "$BASE/uat/uia/egovLoginUsr.do" -o "$W/login.html"
T=$(grep -o '_csrf" value="[^"]*' "$W/login.html" | head -1 | sed 's/.*value="//')
curl -s -c "$W/j" -b "$W/j" -o /dev/null -w "%{http_code} %{redirect_url}\n" \
  -X POST "$BASE/uat/uia/actionLogin.do" \
  --data-urlencode "_csrf=$T" -d "userSe=USR&id=$ID" --data-urlencode "password=$PW"
