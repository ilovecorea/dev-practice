#!/bin/sh
# 9편: price-server 컨테이너의 네트워크에서 iptables를 실행한다. 예: ./evidence/09-network/net.sh -L -n
exec docker run --rm --net container:trouble-price --cap-add NET_ADMIN nicolaka/netshoot:v0.15 iptables "$@"
