#!/bin/bash
# 산출물 목록(docs/deliverables.csv)과 실제 파일을 대조한다.
# 파일이 없거나 비어 있는 산출물이 하나라도 있으면 종료 코드 1을 돌려준다.
# 폴더로 적은 산출물은 .gitkeep 말고 파일이 하나 이상 있어야 있음으로 본다.
# 인자로 단계 이름(분석, 설계 등)을 주면 그 단계의 산출물만 검사한다.
cd "$(dirname "$0")/.." || exit 2
list=docs/deliverables.csv
total=0; missing=0
while IFS=, read -r id stage name writer reviewer path; do
  [ "$id" = "산출물ID" ] && continue
  if [ $# -gt 0 ] && ! echo " $* " | grep -q " $stage "; then continue; fi
  total=$((total + 1))
  if [ -d "$path" ] && [ -n "$(find "$path" -type f ! -name .gitkeep)" ]; then
    state="있음"
  elif [ -f "$path" ] && [ -s "$path" ]; then
    state="있음"
  else
    state="없음"; missing=$((missing + 1))
  fi
  printf '%-9s %-4s %-6s %s (%s)\n' "$id" "$stage" "$state" "$name" "$path"
done < "$list"
echo "전체 ${total}건, 없음 ${missing}건"
[ "$missing" -eq 0 ]
