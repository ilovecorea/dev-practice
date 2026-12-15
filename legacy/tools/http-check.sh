#!/bin/bash
# 사용: tools/http-check.sh [기본 주소]
# 같은 요청을 보내고 상태 코드, Content-Type, 응답 본문을 한 줄씩 출력한다.
BASE="${1:-http://localhost:8080}"
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

call() {   # 이름, curl 인자
  name="$1"; shift
  curl -s -o "$TMP/body" -D "$TMP/head" "$@"
  code=$(head -1 "$TMP/head" | awk '{print $2}')
  type=$(grep -i '^content-type:' "$TMP/head" | cut -d' ' -f2- | tr -d '\r')
  body=$(head -c 120 "$TMP/body" | tr -d '\r\n')
  printf '%s\t%s\t%s\t%s\n' "$name" "$code" "$type" "$body"
}

call DP1001       -X POST "$BASE/tx.do" -d txCode=DP1001 -d acctNo=11012345678901
call DP3001       -X POST "$BASE/tx.do" -d txCode=DP3001 -d acctNo=12012345678902 -d baseDt=20270101
call DP3001-E3001 -X POST "$BASE/tx.do" -d txCode=DP3001 -d acctNo=12012345678903 -d baseDt=20270101
call UNKNOWN-TX   -X POST "$BASE/tx.do" -d txCode=XX9999
call KOREAN-PARAM -X POST "$BASE/tx.do" -d txCode=DP1001 --data-urlencode acctNo=가나다
call GET          "$BASE/tx.do"
call NO-SUFFIX    -X POST "$BASE/tx" -d txCode=DP1001 -d acctNo=11012345678901
