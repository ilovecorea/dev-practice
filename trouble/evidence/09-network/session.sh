#!/bin/sh
# 9편 실측: 시세 조회를 한 번 성공시켜 연결을 맺어 둔 뒤, 장애를 넣고 같은 조회를 다시 부른다.
# 사용법: session.sh <폴더 이름> <장애 넣는 명령> [compose 덮어쓰기 파일] [두 번째 요청 최대 초]
# 환경 변수 Q로 쿼리 문자열을 넘긴다. 예: Q="?client=simple"
E=$PWD/evidence/09-network/$1; FAULT=$2; OV=${3:+-f $3}; MAX=${4:-60}; rm -rf $E; mkdir -p $E
./evidence/09-network/net.sh -F INPUT
docker compose -f compose.yaml $OV up -d --force-recreate price-server app >/dev/null 2>&1
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
: > logs/app.log
docker rm -f trouble-tcpdump >/dev/null 2>&1
docker run -d --rm --name trouble-tcpdump --net container:trouble-app nicolaka/netshoot:v0.15 \
  tcpdump -i eth0 -nn -U -w /tmp/c.pcap port 9090 >/dev/null
sleep 2
curl -s -o /dev/null -w "first %{http_code} %{time_total}\n" "localhost:8090/api/quotes/1${Q}" > $E/result.txt
sleep 2
# 첫 요청이 맺은 연결의 앱 쪽 포트. 장애 명령에서 $CPORT로 쓴다.
CPORT=$(docker run --rm --net container:trouble-app nicolaka/netshoot:v0.15 ss -tnH dport = :9090 | awk '{n=split($4,a,":"); print a[n]; exit}')
echo "client port $CPORT" > $E/cport.txt
CPORT=$CPORT sh -c "$FAULT"
curl -s -m $MAX -o $E/body.txt -w "second %{http_code} %{time_total}\n" "localhost:8090/api/quotes/2${Q}" >> $E/result.txt &
sleep 8
docker run --rm --net container:trouble-app nicolaka/netshoot:v0.15 ss -tnio dport = :9090 > $E/ss.txt
wait
docker exec trouble-app jcmd 1 Thread.print > $E/dump.txt
sleep 1
docker exec trouble-tcpdump tcpdump -nn -tttt -r /tmp/c.pcap > $E/tcpdump.txt 2>/dev/null
docker cp trouble-tcpdump:/tmp/c.pcap $E/capture.pcap >/dev/null
docker rm -f trouble-tcpdump >/dev/null
./evidence/09-network/net.sh -F INPUT
cp logs/app.log $E/app.log
cat $E/result.txt
