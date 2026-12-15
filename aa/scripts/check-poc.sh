#!/bin/bash
# 아키텍처 검증 결과 보고서(AA-DE-03)를 검사한다.
# 필수 절이 없거나, 관련 요구사항이 비기능 요구사항 정의서에 없거나, 판정이 비었거나,
# 후속 조치에 담당과 기한이 없으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
doc=docs/02-design/poc-report.md
nfr=docs/01-analysis/nfr.md
bad=0
for sec in "1. 검증 대상" "2. 검증 질문과 성공 기준" "3. 검증 환경" "4. 검증 방법" "5. 검증 결과" "6. 결론과 후속 조치" "7. 프로토타입 처리"; do
  grep -q "^## $sec\$" "$doc" || { echo "실패: $sec 절 없음"; bad=$((bad + 1)); }
done
while IFS='|' read -r _ id _ _ reqs _; do
  for r in $(echo "$reqs" | tr ',' ' '); do
    grep -q "^| $r |" "$nfr" || { echo "$(echo $id)  실패: 요구사항 $r 없음"; bad=$((bad + 1)); }
  done
done < <(grep -E '^\| POC-[0-9]+ ' "$doc")
results=$(awk '/^## 5\./ { f = 1; n = 0; next } /^## / { f = 0 } f && /^\| / && ++n > 2' "$doc")  # 머리글과 구분선 행은 뺀다.
empty=$(echo "$results" | awk -F'|' '{ gsub(/ /, "", $8) } $8 == "" { n++ } END { print n + 0 }')
[ "$empty" -eq 0 ] || { echo "실패: 판정이 빈 결과 ${empty}건"; bad=$((bad + 1)); }
while IFS='|' read -r _ id _ owner due _; do
  [ -n "$(echo $owner)" ] && [ -n "$(echo $due)" ] || { echo "$(echo $id)  실패: 담당 또는 기한 없음"; bad=$((bad + 1)); }
done < <(grep -E '^\| A-[0-9]+ ' "$doc")
echo "검증 $(grep -cE '^\| POC-[0-9]+ ' "$doc")건, 결과 $(echo "$results" | grep -c .)건, 후속 조치 $(grep -cE '^\| A-[0-9]+ ' "$doc")건, 실패 ${bad}건"
[ "$bad" -eq 0 ]
