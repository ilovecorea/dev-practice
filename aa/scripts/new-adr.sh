#!/bin/bash
# 양식(docs/02-design/adr/template.md)을 복사해 다음 번호의 ADR 파일을 만든다.
# 사용: ./scripts/new-adr.sh <영문-파일-이름> <제목>
cd "$(dirname "$0")/.." || exit 2
[ $# -eq 2 ] || { echo "사용: $0 <영문-파일-이름> <제목>"; exit 2; }
dir=docs/02-design/adr
last=$(ls "$dir" | grep -E '^[0-9]{4}-' | sort | tail -1 | cut -c1-4)
next=$(printf '%04d' $((10#${last:-0} + 1)))
file="$dir/$next-$1.md"
sed -e "s/ADR-NNNN 제목/ADR-$next $2/" -e "s/YYYY-MM-DD/$(date +%F)/" "$dir/template.md" > "$file"
echo "$file"
