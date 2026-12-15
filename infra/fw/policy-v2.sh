#!/bin/bash
# 방화벽 정책 2차: 맺어진 연결의 응답을 허용하고, 차단한 패킷은 기록한다
docker exec -i fw sh <<'FW'
iptables -F FORWARD
iptables -Z FORWARD
iptables -P FORWARD DROP
iptables -A FORWARD -m conntrack --ctstate ESTABLISHED,RELATED -j ACCEPT
iptables -A FORWARD -s 10.51.0.0/24 -d 10.52.0.10 -p tcp --dport 80   -j ACCEPT
iptables -A FORWARD -s 10.52.0.10   -d 10.53.0.20 -p tcp --dport 8080 -j ACCEPT
iptables -A FORWARD -s 10.53.0.20   -d 10.54.0.30 -p tcp --dport 1521 -j ACCEPT
iptables -A FORWARD -j NFLOG --nflog-group 1 --nflog-prefix FW-DROP
FW
