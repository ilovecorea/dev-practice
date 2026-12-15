#!/bin/sh
# 영업일 마감 작업을 의존 관계 순서대로 실행한다. 작업 하나가 DONE이 아니면 거기서 멈춘다.
# 사용법: ./closing/run-closing.sh 2027-03-25
set -eu
DATE=$1
DEP=${DEPOSIT_URL:-http://localhost:8081}
LOAN=${LOAN_URL:-http://localhost:8082}

run() {
  out=$(curl -s -X POST "$1/closing/jobs/$2?date=$DATE")
  echo "$out"
  case "$out" in
    *'"status":"DONE"'*) ;;
    *) echo "중단: $2"; exit 1 ;;
  esac
}

run "$DEP" BULK_CREDIT
run "$LOAN" AUTO_TRANSFER
run "$LOAN" OUTBOX_RELAY
run "$LOAN" DELINQUENCY
run "$DEP" BALANCE_CLOSE
run "$LOAN" RECON
