#!/bin/bash
# 5일차 상태로 복구하는 시간을 방식별로 잰다. 컨테이너 안에서 실행한다.
B=/backup
check() { (cd $1 && find . -type f -exec md5sum {} + | sort -k2) | diff -q - /backup/orig.md5 >/dev/null && echo "  검증: 원본과 같음" || echo "  검증: 원본과 다름"; }
run() {  # $1 이름, 나머지: 풀 tar 파일 순서
  local name=$1; shift; local R=/restore-$name; rm -rf $R; mkdir -p $R
  sync; echo 3 > /proc/sys/vm/drop_caches
  local s=$(date +%s.%N)
  for t in "$@"; do tar --listed-incremental=/dev/null -xf $t -C $R; done
  sync
  local e=$(date +%s.%N)
  printf "%-5s 파일 %d개, 읽은 양 %dMB, %.1f초\n" $name $# $(du -cm "$@" | tail -1 | cut -f1) $(echo "$e - $s" | bc)
  check $R
}
run full $B/full/day5.tar
run inc  $B/inc/day0.tar $B/inc/day1.tar $B/inc/day2.tar $B/inc/day3.tar $B/inc/day4.tar $B/inc/day5.tar
run diff $B/inc/day0.tar $B/diff/day5.tar
