#!/bin/bash
# Lima 가상 머신 안에서 sudo로 실행한다. 512MB짜리 파일로 만든 디스크 6개를 루프 장치로 만든다.
set -e
mkdir -p /disks
for i in 0 1 2 3 4 5; do
  truncate -s 512M /disks/d$i.img
  losetup /dev/loop1$i /disks/d$i.img
done
losetup -a | sort
