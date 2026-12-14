#!/bin/sh
# 사용법: ./cpu-threads.sh <PID> [개수]
# CPU를 많이 쓰는 스레드를 top -H로 고르고, 같은 순간의 스레드 덤프에서 그 스레드를 찾는다.
# Java 17 이하의 덤프처럼 nid가 16진수여도 찾는다.
# 스레드마다 덤프의 첫 줄, 상태, 맨 위 프레임 3개, JDK 밖의 첫 프레임(앱 코드)을 출력한다.
# 컨테이너에서는: docker exec -i <컨테이너> sh -s <PID> [개수] < cpu-threads.sh
P=$1; N=${2:-3}
T=$(mktemp); D=$(mktemp)
top -b -H -n 1 -w 512 -p "$P" | awk 'NR > 7 && $9 > 0 { print $1, $9 }' | head -n "$N" > "$T"
jcmd "$P" Thread.print > "$D"
while read -r tid cpu; do
  echo "== TID $tid  %CPU $cpu"
  awk -v tid="$tid" '
    BEGIN { dec = "nid=" tid " "; hex = sprintf("nid=0x%x ", tid) }
    index($0, dec) || index($0, hex) { p = 1; print; next }
    p && /^$/ { exit }
    p && /Thread.State/ { print; next }
    p && /^\tat / { n++; if (n <= 3) print
                     else if (!app && $2 !~ /^(java|javax|jdk|sun)\./) { print "\t..."; print; app = 1 } }
  ' "$D"
done < "$T"
rm -f "$T" "$D"
