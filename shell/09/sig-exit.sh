#!/bin/sh
# 신호를 받았을 때 EXIT trap 이 실행되는지 셸마다 확인한다
trap 'echo "EXIT trap 실행"' EXIT
sleep 3 &
wait $!
echo "정상 종료"
