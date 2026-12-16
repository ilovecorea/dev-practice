#!/bin/bash
# 리허설을 단계 순서대로 실행하고, 단계마다 시작과 끝 시각을 REHEARSAL_LOG 에 기록한다.
# 사용: rehearsal/run.sh <회차> <거래 내역 이행 스크립트>
#   예: rehearsal/run.sh RUN3 db/13_trx_sql.sql
# open-practice 폴더에서 실행한다. 단계가 실패하면 그 자리에서 멈춘다.
set -u
RUN="$1"; TRX="$2"
mkdir -p rehearsal/logs

step() {
  local no="$1" name="$2" file="$3"
  printf '%2s. %s ... ' "$no" "$name"
  {
    echo "WHENEVER SQLERROR EXIT FAILURE"
    echo "DEFINE run = '$RUN'"
    echo "INSERT INTO rehearsal_log (run_tag, step_no, step_name, started_at) VALUES ('$RUN', $no, '$name', SYSTIMESTAMP);"
    echo "COMMIT;"
    # 스크립트 안의 DEFINE run 줄은 빼고, 위에서 정한 회차를 쓴다.
    sed '/^DEFINE run/d' "$file"
    echo ""
    echo "UPDATE rehearsal_log SET ended_at = SYSTIMESTAMP WHERE run_tag = '$RUN' AND step_no = $no;"
    echo "COMMIT;"
    echo "EXIT"
  } | docker exec -i open-oracle sqlplus -s tobe/tobe123@FREEPDB1 > "rehearsal/logs/$RUN-$no.log" 2>&1
  if [ $? -ne 0 ]; then
    echo "실패 (rehearsal/logs/$RUN-$no.log)"
    exit 1
  fi
  echo "완료"
}

docker exec -i open-oracle sqlplus -s tobe/tobe123@FREEPDB1 > /dev/null <<SQL
DELETE FROM rehearsal_log WHERE run_tag = '$RUN';
COMMIT;
SQL

step 1 "이행 전 상태로 되돌리기"  db/12_reset_tobe.sql
step 2 "정제 대상 기록"           db/21_cleanse_extract.sql
step 3 "고객과 계좌 이행"         db/22_migrate_master_v2.sql
step 4 "거래 내역 이행"           "$TRX"
step 5 "통계 정보 수집"           db/43_gather_stats.sql
step 6 "건수와 합계 대조"         db/25_verify_arith.sql
step 7 "전수 대조"                db/26_verify_rows.sql
step 8 "업무 규칙 검증"           db/27_verify_rules.sql
step 9 "결산이자 처리"            db/36_tobe_settle_run.sql
step 10 "결산이자 대조"           db/37_compare_settle.sql
