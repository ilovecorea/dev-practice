#!/bin/bash
# 비기능 요구사항 정의서의 요구사항ID가 아키텍처 정의서 4절(요구사항별 구현방안)에 모두 있는지 대조한다.
# 구현방안이 없는 요구사항이나, 정의서에 없는 ID가 있으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
nfr=docs/01-analysis/nfr.md
arch=docs/02-design/architecture.md
ids() { awk -F'|' "$1"' $2 ~ /^ *[A-Z]+-[0-9]+ *$/ { gsub(/ /, "", $2); print $2 }' "$2" | sort -u; }
t=$(mktemp -d)
ids '' "$nfr" > "$t/nfr"
ids '/^## 4\./ { f = 1; next } /^## / { f = 0 } f &&' "$arch" > "$t/arch"
missing=$(comm -23 "$t/nfr" "$t/arch")
unknown=$(comm -13 "$t/nfr" "$t/arch")
echo "정의서 $(wc -l < "$t/nfr" | tr -d ' ')건, 구현방안 $(wc -l < "$t/arch" | tr -d ' ')건"
for id in $missing; do echo "구현방안 없음: $id"; done
for id in $unknown; do echo "정의서에 없는 ID: $id"; done
rm -r "$t"
[ -z "$missing" ] && [ -z "$unknown" ]
