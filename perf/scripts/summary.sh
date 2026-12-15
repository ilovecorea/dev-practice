#!/bin/zsh
# 6편: run-test.sh 결과를 한 줄씩 요약한다.
#   TPS, 평균, p95, p99(ms)   ngrinder/Timeline.java 로 FROM~TO초 구간만 센다
#   GC 횟수, 합계, 최대(ms)   scripts/GcSummary.java 로 같은 구간의 GC 로그를 센다(macOS date 기준)
#   CPU(%)와 앱 지표 평균      watch.txt 에서 부하가 걸린 줄(앱 CPU 30% 이상)만 평균한다
# 사용법: scripts/summary.sh <이름...>     예) FROM=15 TO=70 scripts/summary.sh pool5 pool10 pool20
FROM=${FROM:-15}; TO=${TO:-70}
printf "%-10s %7s %5s %5s %6s | %5s %7s %6s | %5s %4s %4s %5s %5s\n" \
  이름 TPS 평균 p95 p99 GC 합계 최대 app db busy act pend
for n in "$@"; do
  d=out/$n
  tl=$(java ngrinder/Timeline.java $d/rt 60 all $FROM $TO | tail -1)
  # Timeline.java 와 같은 기준(첫 응답 기록의 시각)으로 GC 로그 구간을 정한다.
  first=$(( $(cat $d/rt/*.csv | cut -d, -f1 | sort -n | head -1) / 1000 ))
  st=$(date -r $((first + FROM)) +%T); en=$(date -r $((first + TO)) +%T)
  gc=$(java scripts/GcSummary.java $d/app.log $st $en |
       awk 'NR > 1 { c += $3; s += $5; if ($11 + 0 > m) m = $11 + 0 } END { printf "%5d %7.0f %6.1f", c, s, m }')
  w=$(awk '{ for (i = 2; i <= NF; i++) { split($i, kv, "="); v[kv[1]] = kv[2] + 0 } }
           v["app"] >= 30 { n++; a += v["app"]; b += v["db"]; c += v["busy"]; d += v["active"]; e += v["pending"] }
           END { if (n) printf "%5.0f %4.0f %4.1f %5.1f %5.1f", a/n, b/n, c/n, d/n, e/n }' $d/watch.txt)
  echo "$tl" | awk -v n=$n -v gc="$gc" -v w="$w" '{ printf "%-10s %7s %5s %5s %6s | %s | %s\n", n, $3, $4, $5, $6, gc, w }'
done
