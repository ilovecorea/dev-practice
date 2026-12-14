#!/bin/sh
# 11편: 7편의 장애(대외 기관 지연으로 커넥션 풀 고갈)를 다시 일으키고, 시각이 남는 자료를 모은다.
# trouble-practice 폴더에서 실행한다. 사용법: evidence/11-report/incident.sh <폴더 이름> [이체 API 경로]
# 앱은 미리 띄워 둔다(10편의 Oracle과 Pinpoint 구성).
E=$PWD/evidence/11-report/$1; API=${2:-/api/interbank-transfers}
rm -rf $E; mkdir -p $E
now() { date '+%H:%M:%S'; }
ev() { echo "$(now) $*" >> $E/events.txt; }     # 운영자가 한 일과 장애 주입 시각
curl -s 'localhost:9090/delay?ms=50' >/dev/null
python3 -c 'import time;print(int(time.time()*1000))' > $E/from.txt

# 감시용 요청: 2초마다 잔액 조회를 보낸다. 5초 안에 응답이 없으면 실패로 본다.
( i=0; while [ ! -f $E/stop ]; do
    i=$((i+1)); t=$(now)
    ( r=$(curl -s -m 5 -o /dev/null -w '%{http_code} %{time_total}' localhost:8090/api/accounts/110-99)
      echo "$t probe $r" >> $E/probe.txt ) &
    sleep 2
  done ) &

# 지표: 2초마다 커넥션 풀과 작업 스레드 지표를 받는다. 2초 안에 응답이 없으면 비워 둔다.
( while [ ! -f $E/stop ]; do
    t=$(now); line="$t"
    for m in hikaricp.connections.active hikaricp.connections.pending tomcat.threads.busy; do
      v=$(curl -s -m 2 localhost:8090/actuator/metrics/$m | python3 -c 'import sys,json
try: print(int(json.load(sys.stdin)["measurements"][0]["value"]))
except Exception: print("-")')
      line="$line $v"
    done
    echo "$line" >> $E/metrics.txt
    sleep 2
  done ) &

sleep 10
curl -s 'localhost:9090/delay?ms=10000' >/dev/null; ev "대외 기관 응답 지연 시작(10초)"
# 이체 요청: 1초에 2건씩 40초 동안 보낸다.
( for s in $(seq 1 40); do
    for k in 1 2; do
      n=$(( (s-1)*2 + k )); t=$(now)
      ( r=$(curl -s -m 120 -o /dev/null -w '%{http_code} %{time_total}' -X POST "localhost:8090$API?from=110-$((n % 90 + 1))&amount=1")
        echo "$t transfer $n $r" >> $E/transfer.txt ) &
    done
    sleep 1
  done; wait ) &
sleep 25
ev "자료 수집 시작"; ./collect.sh > $E/collect.txt 2>&1; ev "자료 수집 끝 $(tail -n +1 $E/collect.txt | head -1)"
sleep 5
curl -s 'localhost:9090/delay?ms=50' >/dev/null; ev "임시 조치: 대외 기관 응답 지연 해제"
sleep 90
touch $E/stop; sleep 6; wait
python3 -c 'import time;print(int(time.time()*1000))' > $E/to.txt
sort -o $E/probe.txt $E/probe.txt; sort -o $E/transfer.txt $E/transfer.txt
grep -a -E "ERROR|WARN" logs/app.log | grep -a -v "^\s*at " > $E/app-errors.txt
echo done
