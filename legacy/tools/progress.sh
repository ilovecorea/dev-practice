#!/bin/bash
# 사용: tools/progress.sh <대상 폴더> [<기준값 접두어> <비교 접두어>]   (실습 폴더에서 실행)
# 예:   tools/progress.sh mybatis result/base result/mybatis
# 전환 작업 목록(tools/progress-items.tsv)의 작업마다 대상 폴더에 남은 레거시 코드를 세고,
# 접두어를 주면 회귀 검증 결과(<접두어>-rules.tsv, <접두어>-bulk.tsv)를 업무 규칙 그룹별로 모은다.
set -e
cd "$(dirname "$0")/.."
DIR=$1
[ -d "$DIR/src" ] && [ -f "$DIR/pom.xml" ] || { echo "대상 폴더에 src 와 pom.xml 이 없습니다: $DIR"; exit 1; }

echo "== 전환 작업 ($DIR)"
total=0; done_cnt=0; left_sum=0
while IFS=$'\t' read -r id work post glob regex; do
  case "$id" in ''|\#*) continue ;; esac
  # pom.xml 은 폴더 맨 위에, 나머지는 src 아래에서 찾는다
  if [ "$glob" = pom.xml ]; then where="$DIR/pom.xml"; else where="$DIR/src"; fi
  left=$(grep -rEc --include="$glob" -- "$regex" $where 2>/dev/null | awk -F: '{s += $NF} END {print s + 0}')
  total=$((total + 1)); left_sum=$((left_sum + left))
  if [ "$left" -eq 0 ]; then st=완료; done_cnt=$((done_cnt + 1)); else st=남음; fi
  printf '%s\t%s\t%s\t남은 건수 %d\n' "$id" "$st" "$work" "$left"
done < tools/progress-items.tsv
echo "작업 ${total}개 중 완료 ${done_cnt}개 ($((done_cnt * 100 / total))%), 남은 건수 합계 ${left_sum}"

[ -n "$3" ] || exit 0
J=$(/usr/libexec/java_home -v 25)/bin/java
echo "== 회귀 검증 ($3)"
# 규칙별 입력의 ID 앞부분(BR01, RC, IN)이 같은 입력끼리 그룹으로 묶어, 그룹의 모든 입력 결과가 기준값과 같아야 검증 완료로 센다
bad=$($J tools/Regression.java compare "$2-rules.tsv" "$3-rules.tsv" tools/regression-ignore.txt \
  | awk -F'\t' '$1 == "DIFF" || $1 == "MISSING" {print $2}' | sort -u | tr '\n' ' ')
awk -F'\t' -v bad="$bad" 'BEGIN {split(bad, b, " "); for (i in b) isbad[b[i]] = 1}
  /^#/ || NF == 0 {next}
  {g = $1; sub(/-.*/, "", g); n[g]++; if ($1 in isbad) d[g]++; if (!(g in seen)) {seen[g] = 1; order[++k] = g}}
  END {ok = 0; for (i = 1; i <= k; i++) {g = order[i]; s = n[g] - d[g];
         printf "%s\t%s\t입력 %d건 중 같음 %d건\n", g, (s == n[g] ? "완료" : "차이"), n[g], s; if (s == n[g]) ok++}
       printf "그룹 %d개 중 검증 완료 %d개\n", k, ok}' tools/regression-rules.tsv
$J tools/Regression.java compare "$2-bulk.tsv" "$3-bulk.tsv" tools/regression-ignore.txt \
  | awk -F'\t' '$1 == "거래" {print "대량 입력\t" $2 " 중 " $3 ", " $4}'
