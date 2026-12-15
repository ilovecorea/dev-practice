#!/bin/bash
# 백업 방식별 크기와 복구 시간 비교. 컨테이너 안에서 실행한다.
set -e
D=/data; B=/backup; rm -rf $D $B/* /restore-*; mkdir -p $D $B/full $B/inc $B/diff
# 0일차: 1MB 파일 1000개(1GB)
for i in $(seq -w 1 1000); do head -c 1M /dev/urandom > $D/f$i.dat; done
day0() {
  tar --listed-incremental=$B/inc/snar -cf $B/inc/day0.tar -C $D .   # 증분의 기준 전체 백업
  cp $B/inc/snar $B/diff/snar0
  cp $B/inc/day0.tar $B/full/day0.tar
}
change() {  # 하루 변경: 기존 파일 100개 수정, 새 파일 20개 추가
  local d=$1
  for i in $(shuf -i 1-1000 -n 100); do f=$(printf "%s/f%04d.dat" $D $i); head -c 1M /dev/urandom > $f; done
  for i in $(seq 1 20); do head -c 1M /dev/urandom > $D/n${d}_$i.dat; done
}
day0
for d in 1 2 3 4 5; do
  change $d
  tar --listed-incremental=$B/inc/snar -cf $B/inc/day$d.tar -C $D .          # 증분: 전날 이후 변경분
  cp $B/diff/snar0 $B/diff/snar.tmp
  tar --listed-incremental=$B/diff/snar.tmp -cf $B/diff/day$d.tar -C $D .    # 차등: 0일차 이후 변경분
  tar -cf $B/full/day$d.tar -C $D .                                          # 전체
done
(cd $D && find . -type f -exec md5sum {} + | sort -k2) > /tmp/orig.md5
du -m $B/full/*.tar $B/inc/*.tar $B/diff/*.tar | awk '{printf "%s %sMB\n",$2,$1}'
