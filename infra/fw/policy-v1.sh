#!/bin/bash
# 방화벽 정책 1차: 기본 차단, 필요한 통신만 허용(응답 허용 규칙 없음)
docker exec -i fw sh <<'FW'
iptables -F FORWARD
iptables -P FORWARD DROP
iptables -A FORWARD -s 10.51.0.0/24 -d 10.52.0.10 -p tcp --dport 80   -j ACCEPT
iptables -A FORWARD -s 10.52.0.10   -d 10.53.0.20 -p tcp --dport 8080 -j ACCEPT
iptables -A FORWARD -s 10.53.0.20   -d 10.54.0.30 -p tcp --dport 1521 -j ACCEPT
FW
