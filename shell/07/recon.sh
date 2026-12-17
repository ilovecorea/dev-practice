#!/bin/bash
# 거래 파일 대사: 원장과 기관 파일의 건수, 금액, 거래별 차이를 확인한다.
# 사용: ./recon.sh 기준일(YYYYMMDD)
# 종료 코드: 0 일치, 1 불일치, 2 파일 없음이나 빈 파일
set -euo pipefail
cd "$(dirname "$0")"

d=${1:?기준일(YYYYMMDD)을 넣으세요}
led=ledger_$d.csv
par=partner_$d.dat
for f in "$led" "$par"; do
    # 빈 원장 파일을 넘기면 awk가 기관 파일을 원장으로 읽으므로 크기도 확인한다.
    [ -s "$f" ] || { echo "파일이 없거나 비어 있음: $f" >&2; exit 2; }
done

echo "기준일 $d"
awk -v bizdate="$d" -f recon.awk "$led" "$par"
