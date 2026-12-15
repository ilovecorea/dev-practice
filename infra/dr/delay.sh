#!/bin/bash
# 재해복구센터 DB의 네트워크에 지연을 준다(주 센터와 떨어진 거리를 흉내 낸다). 사용법: ./delay.sh <밀리초>  (0이면 지연 제거)
docker run --rm --net container:dr-dr --cap-add NET_ADMIN nicolaka/netshoot:v0.15 sh -c \
  "tc qdisc del dev eth0 root 2>/dev/null; [ \"$1\" = 0 ] || tc qdisc add dev eth0 root netem delay ${1}ms; tc qdisc show dev eth0"
