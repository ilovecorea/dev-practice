#!/bin/bash
# <초> 뒤에 <컨테이너>를 다시 시작하고 시각을 출력한다. 사용법: ./start-at.sh <초> <컨테이너>
sleep "$1"; docker start "$2" >/dev/null; echo "$(date +%T) $2 다시 시작"
