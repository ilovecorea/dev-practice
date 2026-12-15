#!/bin/bash
# ADR(docs/02-design/adr/NNNN-*.md)을 검사한다.
# 필수 절이 없거나, 상태 값이 정해진 값이 아니거나, 검토한 대안이 2개 미만이거나,
# 관련 요구사항ID가 비어 있거나 비기능 요구사항 정의서에 없거나, 대체한 ADR이 없으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
dir=docs/02-design/adr
nfr=docs/01-analysis/nfr.md
total=0; bad=0
for f in "$dir"/[0-9][0-9][0-9][0-9]-*.md; do
  [ -e "$f" ] || continue
  total=$((total + 1)); msg=""
  for sec in 배경 "검토한 대안" 결정 결과; do
    grep -q "^## $sec\$" "$f" || msg="$msg $sec 절 없음;"
  done
  status=$(sed -n 's/^- 상태: *//p' "$f")
  case "$status" in
    제안|승인|기각|폐기) ;;
    "대체됨(ADR-"[0-9][0-9][0-9][0-9]")")
      n=$(echo "$status" | grep -oE '[0-9]{4}')
      ls "$dir/$n-"*.md >/dev/null 2>&1 || msg="$msg 대체한 ADR-$n 없음;" ;;
    *) msg="$msg 상태 값 \"$status\";" ;;
  esac
  opts=$(awk '/^## 검토한 대안$/ { f = 1; next } /^## / { f = 0 } f && /^- / { n++ } END { print n + 0 }' "$f")
  [ "$opts" -ge 2 ] || msg="$msg 검토한 대안 ${opts}개;"
  ids=$(sed -n 's/^- 관련 요구사항: *//p' "$f" | tr ',' ' ')
  [ -n "$(echo $ids)" ] || msg="$msg 관련 요구사항 없음;"
  for id in $ids; do
    grep -q "^| $id |" "$nfr" || msg="$msg 요구사항 $id 없음;"
  done
  name=$(basename "$f")
  if [ -z "$msg" ]; then echo "$name  통과 ($status)"; else echo "$name  실패:$msg"; bad=$((bad + 1)); fi
done
echo "ADR ${total}건, 실패 ${bad}건"
[ "$total" -gt 0 ] && [ "$bad" -eq 0 ]
