#!/bin/bash
# <초> 뒤에 <컨테이너>를 강제로 종료하고 시각을 출력한다. 사용법: ./kill-at.sh <초> <컨테이너>
sleep "$1"; docker kill "$2" >/dev/null; echo "$(date +%T) $2 강제 종료"
