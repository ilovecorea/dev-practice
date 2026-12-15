#!/bin/bash
# 비기능 요구사항 정의서(docs/01-analysis/nfr.md)의 표를 검사한다.
# 목표값에 숫자가 없거나, 측정 조건이나 검수 방법이 비어 있거나,
# 측정할 수 없는 말(적절, 신속, 충분, 원활, 최대한)이 있으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
doc=docs/01-analysis/nfr.md
vague='적절|신속|충분|원활|최대한'
awk -F'|' -v vague="$vague" '
  function trim(s) { gsub(/^[ \t]+|[ \t]+$/, "", s); return s }
  $2 ~ /^ *[A-Z]+-[0-9]+ *$/ {
    total++
    id = trim($2); target = trim($6); cond = trim($7); check = trim($8)
    msg = ""
    if (target !~ /[0-9]/) msg = msg " 목표값에 숫자 없음;"
    if (cond == "") msg = msg " 측정 조건 없음;"
    if (check == "") msg = msg " 검수 방법 없음;"
    if ((target " " cond) ~ vague) msg = msg " 측정할 수 없는 말;"
    if (msg == "") print id "  통과"
    else { print id "  실패:" msg; bad++ }
  }
  END {
    printf "전체 %d건, 실패 %d건\n", total, bad
    exit (total == 0 || bad > 0)
  }' "$doc"
