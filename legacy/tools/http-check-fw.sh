#!/bin/bash
# 사용: tools/http-check-fw.sh [기본 주소]
# http-check.sh 의 요청에, 공통 모듈이 입력 오류를 처리하는 요청을 더해 보낸다.
BASE="${1:-http://localhost:8080}"
"$(dirname "$0")/http-check.sh" "$BASE" | sed 's/"timestamp":"[^"]*"/"timestamp":"-"/'

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

call() {   # 이름, curl 인자
  name="$1"; shift
  curl -s -o "$TMP/body" -D "$TMP/head" "$@"
  code=$(head -1 "$TMP/head" | awk '{print $2}')
  type=$(grep -i '^content-type:' "$TMP/head" | cut -d' ' -f2- | tr -d '\r')
  body=$(head -c 120 "$TMP/body" | tr -d '\r\n' | sed 's/"timestamp":"[^"]*"/"timestamp":"-"/')
  printf '%s\t%s\t%s\t%s\n' "$name" "$code" "$type" "$body"
}

call NO-TXCODE     -X POST "$BASE/tx.do" -d acctNo=11012345678901
call EMPTY-TXCODE  -X POST "$BASE/tx.do" -d txCode= -d acctNo=11012345678901
call NO-ACCTNO     -X POST "$BASE/tx.do" -d txCode=DP1001
call DP2001-NO-AMT -X POST "$BASE/tx.do" -d txCode=DP2001 -d acctNo=11012345678901
call DP2001-BAD-AMT -X POST "$BASE/tx.do" -d txCode=DP2001 -d acctNo=11012345678901 -d txAmt=abc
