#!/bin/sh
# 9편 실측: 앱을 새로 띄운 뒤 tcpdump를 켜고, 지정한 장애를 넣은 상태에서 시세 조회를 부른다.
# 사용법: run.sh <폴더 이름> <장애 넣는 명령> [compose 덮어쓰기 파일]
# 환경 변수 Q로 쿼리 문자열을 넘긴다. 예: Q="?client=simple"
E=$PWD/evidence/09-network/$1; FAULT=$2; OV=${3:+-f $3}; rm -rf $E; mkdir -p $E
./evidence/09-network/net.sh -F INPUT
docker compose -f compose.yaml $OV up -d --force-recreate app >/dev/null 2>&1
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
: > logs/app.log
docker rm -f trouble-tcpdump >/dev/null 2>&1
docker run -d --rm --name trouble-tcpdump --net container:trouble-app nicolaka/netshoot:v0.15 \
  tcpdump -i eth0 -nn -U -w /tmp/c.pcap port 9090 >/dev/null
sleep 2
sh -c "$FAULT"
curl -s -m 200 -o $E/body.txt -w "quote %{http_code} %{time_total}\n" "localhost:8090/api/quotes/1${Q}" > $E/result.txt
sleep 1
docker exec trouble-tcpdump tcpdump -nn -tttt -r /tmp/c.pcap > $E/tcpdump.txt 2>/dev/null
docker cp trouble-tcpdump:/tmp/c.pcap $E/capture.pcap >/dev/null
docker rm -f trouble-tcpdump >/dev/null
./evidence/09-network/net.sh -F INPUT
cp logs/app.log $E/app.log
cat $E/result.txt
