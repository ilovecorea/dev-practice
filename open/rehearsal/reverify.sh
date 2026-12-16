#!/bin/bash
# 이행 검증(25~27)만 다시 실행한다. 사용: rehearsal/reverify.sh <회차>
set -u
RUN="$1"
for f in db/25_verify_arith.sql db/26_verify_rows.sql db/27_verify_rules.sql; do
  { echo "DEFINE run = '$RUN'"; sed '/^DEFINE run/d' "$f"; } \
    | docker exec -i open-oracle sqlplus -s tobe/tobe123@FREEPDB1 > /dev/null
done
echo "$RUN 이행 검증 다시 실행 완료"
