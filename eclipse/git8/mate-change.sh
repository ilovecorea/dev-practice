#!/bin/bash
# 동료가 할인율을 바꿔 먼저 push 한다. 충돌 실습 직전에 실행한다.
# 사용: bash mate-change.sh [작업 폴더]   (기본값: ~/work)
set -euo pipefail

MATE="${1:-$HOME/work}/git8-mate"
cd "$MATE"
git pull -q
sed -i.bak 's/return 10;/return 15;/' src/com/example/price/Price.java
rm -f src/com/example/price/Price.java.bak
git commit -q -am "할인율을 15%로 변경"
git push -q origin main
git log --oneline -1
