#!/bin/sh
# 상품 조회 요청을 동시에 보내고 응답 코드별 건수와 응답 시간을 요약한다.
# 사용: ./load.sh [요청 수] [동시 요청 수]
N=${1:-60}; P=${2:-30}
seq 1 "$N" | xargs -P "$P" -I{} \
  curl -s -o /dev/null -m 30 -w '%{http_code} %{time_total}\n' localhost:8090/api/products/{} |
  awk '{n[$1]++; s+=$2; if ($2 > m) m = $2}
       END {for (c in n) printf "status %s: %d\n", c, n[c]; printf "avg %.2fs, max %.2fs\n", s / NR, m}'
