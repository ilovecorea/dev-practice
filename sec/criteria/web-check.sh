#!/bin/bash
# 10편: 실행 중인 실습 앱을 웹 애플리케이션 점검 항목별로 확인한다.
# 사용: criteria/web-check.sh <기준 주소> <CA 인증서 파일>
#   예: criteria/web-check.sh https://localhost:18090 ~/bank-ca.pem
# 결과는 "항목코드 확인 내용: 기대값, 실제값, 판정" 꼴로 한 줄씩 출력한다.
set -u
B="$1"; CA="$2"
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
c() { curl -s --cacert "$CA" "$@"; }
code() { c -o /dev/null -w '%{http_code}' "$@"; }
check() { # check <항목코드> <내용> <기대값> <실제값>
  if [ "$3" = "$4" ]; then r="양호"; else r="확인 필요"; fi
  printf '%s %s: 기대 %s, 실제 %s, %s\n' "$1" "$2" "$3" "$4" "$r"
}

# 로그인해 세션 쿠키와 CSRF 토큰을 받는다(테스트 계정 kim01).
T=$(c -c "$W/s.txt" -D "$W/h.txt" -d 'loginId=kim01&password=kim1234!' "$B/login" | sed -n 's/.*"csrfToken":"\([^"]*\)".*/\1/p')
[ -n "$T" ] || { echo "로그인 실패: 1분 뒤 다시 실행하거나 계정 잠금을 확인한다"; exit 1; }

check CI "안내 문구에 환경 변수 조회식"       0   "$(c "$B/notice?name=%24%7Benv%3APATH%7D" | grep -c '/usr/bin')"
check SI "계좌 조회에 SQL 조건 삽입"          404 "$(code -b "$W/s.txt" "$B/account?no=1%27%20OR%20%271%27%3D%271")"
check DI "디렉터리 목록"                      404 "$(code "$B/static/")"
check EP "없는 주소의 오류 응답에 trace"      0   "$(c "$B/nope" | grep -c 'trace')"
check IL "응답 헤더의 Server, X-Powered-By"   0   "$(c -D - -o /dev/null "$B/" | grep -ci '^server:\|^x-powered-by:')"
check XS "이름에 script 태그"                 0   "$(c "$B/hello?name=%3Cscript%3E" | grep -c '<script>')"
check CF "CSRF 토큰 없이 연락처 변경"         403 "$(code -b "$W/s.txt" -d 'phone=010-0000-0000&password=kim1234!' "$B/phone")"
check IA "비밀번호 없이 연락처 변경"          400 "$(code -b "$W/s.txt" -H "X-CSRF-TOKEN: $T" -d 'phone=010-0000-0000' "$B/phone")"
check IN "다른 고객의 계좌 조회"              404 "$(code -b "$W/s.txt" "$B/account?no=110-987-654321")"
check FD "경로 문자가 든 파일 이름"           400 "$(code -b "$W/s.txt" "$B/statements?file=..%2Fbuild.gradle")"
check FD "다른 고객의 거래내역 파일"          403 "$(code -b "$W/s.txt" "$B/statements?file=lee02-202612.txt")"
check SN "HTTP로 접속"                        400 "$(curl -s -o /dev/null -w '%{http_code}' "${B/https:/http:}/")"
check SN "세션 쿠키의 Secure 속성"            1   "$(grep -i '^set-cookie: JSESSIONID' "$W/h.txt" | grep -c 'Secure')"
check AE "관리 화면 주소(/actuator)"          404 "$(code "$B/actuator")"
check AE "관리 화면 주소(/h2-console)"        404 "$(code "$B/h2-console")"
check WM "PUT 요청"                           405 "$(code -X PUT "$B/accounts")"
check WM "TRACE 요청"                         405 "$(code -X TRACE "$B/")"
# 자동화 공격은 요청 수 제한을 소진하므로 마지막에 확인한다. 로그인 1번을 포함해 11번째 요청이 거부되어야 한다.
for i in $(seq 1 9); do code -d "loginId=nouser$i&password=x" "$B/login" > /dev/null; done
check AU "1분 안의 11번째 로그인 요청"        429 "$(code -d 'loginId=nouser10&password=x' "$B/login")"
