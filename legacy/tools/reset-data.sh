#!/bin/bash
# 사용: tools/reset-data.sh   (실습 폴더에서 실행)
# 거래 내역을 지우고 계좌를 03_data.sql 과 회귀 검증용 계좌 301개의 처음 상태로 되돌린다.
set -e
cd "$(dirname "$0")/.."
SQL="docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 legacy-oracle sqlplus -s legacy/legacy123@//localhost:1521/FREEPDB1"
printf 'DELETE FROM tx_hst;\nDELETE FROM acct_mst;\nDELETE FROM cmm_cd;\nCOMMIT;\n' | $SQL > /dev/null
$SQL < db/03_data.sql > /dev/null
$SQL < tools/regression-accounts.sql > /dev/null
printf 'SET HEADING OFF FEEDBACK OFF\nSELECT COUNT(*) FROM acct_mst;\nSELECT COUNT(*) FROM tx_hst;\n' | $SQL | xargs echo "계좌 수, 거래 내역 수:"
