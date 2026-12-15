#!/bin/bash
# 코드 리뷰 결과(AA-BU-01)의 지적 목록을 검사한다.
# 점검표에 없는 점검 ID, 정해진 값이 아닌 상태, 필수 지적의 보류, 필수 지적의 미조치가 있으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
doc=docs/03-build/code-review.md
ids=$(awk '/^## 1\./ { f = 1; next } /^## / { f = 0 } f && /^\| CR-[0-9]+ / { print $2 }' "$doc")
rows=$(awk '/^## 3\./ { f = 1; next } /^## / { f = 0 } f && /^\| R-[0-9]+ /' "$doc")
total=0; done_n=0; open_n=0; open_must=0; bad=0
while IFS='|' read -r _ rid _ _ cr _ grade state _; do
  [ -n "$rid" ] || continue
  rid=$(echo $rid); cr=$(echo $cr); grade=$(echo $grade); state=$(echo $state)
  total=$((total + 1))
  echo "$ids" | grep -qx "$cr" || { echo "$rid  실패: 점검표에 없는 점검 ID $cr"; bad=$((bad + 1)); }
  case "$state" in
    완료) done_n=$((done_n + 1)) ;;
    미조치) open_n=$((open_n + 1)); [ "$grade" = 필수 ] && open_must=$((open_must + 1)) ;;
    보류) [ "$grade" = 필수 ] && { echo "$rid  실패: 필수 지적은 보류할 수 없음"; bad=$((bad + 1)); } ;;
    *) echo "$rid  실패: 상태 값 \"$state\""; bad=$((bad + 1)) ;;
  esac
done <<< "$rows"
echo "점검 항목별 지적"
echo "$rows" | awk -F'|' 'NF > 1 { gsub(/ /, "", $5); n[$5]++ } END { for (k in n) printf "  %s  %d건\n", k, n[k] }' | sort
echo "지적 ${total}건, 완료 ${done_n}건, 미조치 ${open_n}건(필수 ${open_must}건)"
[ "$bad" -eq 0 ] && [ "$open_must" -eq 0 ]
