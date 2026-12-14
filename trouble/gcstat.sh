#!/bin/sh
# 사용법: ./gcstat.sh <gc.log> [시작 시각, 예: 2026-12-09T18:00:00]
# 앱을 멈춘 GC(Pause)를 종류별로 세고, 멈춘 시간의 합계와 최댓값을 출력한다. jcmd가 실행한 GC(Initiated GC)는 뺀다.
awk -v from="${2:-0}" '
/\]\[gc +\] GC\([0-9]+\) Pause / {
  t = substr($1, 2, 19); if (t < from || /Initiated GC/) next
  kind = ($0 ~ /Pause Full/) ? "Full" : ($0 ~ /Pause Young/) ? "Young" : ($0 ~ /Pause Remark/) ? "Remark" : "Cleanup"
  ms = $NF; sub(/ms$/, "", ms); ms += 0
  n[kind]++; sum[kind] += ms; if (ms > max[kind]) max[kind] = ms
  cnt++; total += ms; if (ms > tmax) tmax = ms
}
END {
  for (k in n) printf "%-8s count=%5d  sum=%9.1fms  max=%7.1fms\n", k, n[k], sum[k], max[k]
  printf "total    count=%5d  sum=%9.1fms  max=%7.1fms\n", cnt, total, tmax
}' "$1"
