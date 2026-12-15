#!/bin/bash
# <초> 뒤에 <컨테이너>를 강제로 종료한다. 종료 직전 시각을 출력한다. 사용법: ./kill-at.sh <초> <컨테이너>
sleep "$1"; echo "$(docker exec dr-cli date +%T.%3N) $2 강제 종료"; docker kill "$2" >/dev/null
