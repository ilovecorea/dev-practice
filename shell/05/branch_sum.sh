#!/bin/bash
# 고정 길이 거래 파일을 읽어 지점별 입금과 출금 합계 내기
# 레코드(30바이트): 거래일자 8, 지점 4, 거래번호 6, 구분 1(D 입금, W 출금), 금액 11
declare -A dep wdr
cnt=0
while IFS= read -r line; do
  br=${line:8:4}
  type=${line:18:1}
  amt=$((10#${line:19:11}))
  case $type in
    D) (( dep[$br] += amt )) ;;
    W) (( wdr[$br] += amt )) ;;
    *) echo "알 수 없는 구분: $line" >&2 ;;
  esac
  cnt=$((cnt + 1))
done < "${1:?사용법: $0 거래파일}"

printf '%-6s %12s %12s\n' BRANCH DEPOSIT WITHDRAW
for br in $(printf '%s\n' "${!dep[@]}" "${!wdr[@]}" | sort -u); do
  printf '%-6s %12d %12d\n' "$br" "${dep[$br]:-0}" "${wdr[$br]:-0}"
done
printf 'TOTAL %d records\n' "$cnt"
