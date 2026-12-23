#!/bin/sh
# 10편 실측: 2~9편의 장애를 다시 일으키고, 그 시간 범위의 거래 목록을 Pinpoint에서 받아 둔다.
# trouble-practice 폴더에서 실행한다. 사용법: evidence/10-apm/run.sh <pool|slowsql|lock|refused|cpu>
D=$PWD/evidence/10-apm; E=$D/$1; rm -rf $E; mkdir -p $E
ms() { python3 -c 'import time;print(int(time.time()*1000))'; }
ms > $E/from.txt
case $1 in
pool)  # 7편: 대외 기관 응답을 10초로 늦추고 타행 이체 30건, 잔액 조회 1건을 보낸다
  curl -s 'localhost:9090/delay?ms=10000' >/dev/null
  for i in $(seq 1 30); do
    curl -s -m 90 -o /dev/null -w "transfer $i %{http_code} %{time_total}\n" -X POST \
      "localhost:8090/api/interbank-transfers?from=110-$i&amount=1" > $E/t-$i.code &
  done
  sleep 3
  curl -s -m 90 -o /dev/null -w "balance %{http_code} %{time_total}\n" localhost:8090/api/accounts/110-99 > $E/b.code &
  wait
  curl -s 'localhost:9090/delay?ms=50' >/dev/null ;;
slowsql)  # 8편: 일자별 거래 합계 20건을 동시에 보낸 뒤, 고친 SQL로 한 번 더 보낸다
  for api in daily-total daily-total-fixed; do
    for i in $(seq 1 20); do
      d=$(printf "202603%02d" $i)
      curl -s -m 90 -o /dev/null -w "$api $i %{http_code} %{time_total}\n" "localhost:8090/api/db/$api?date=$d" > $E/$api-$i.code &
    done
    wait
  done ;;
lock)  # 8편: SQL*Plus 세션이 110-1 행을 20초 동안 잠근 사이 출금 3건을 보낸다
  (printf "UPDATE account SET balance = balance - 1000 WHERE account_no = '110-1';\n"; sleep 20; printf "ROLLBACK;\nEXIT\n") \
    | docker exec -i trouble-oracle sqlplus -s bank/bank@ORCLPDB1 > /dev/null 2>&1 &
  sleep 2
  for i in 1 2 3; do
    curl -s -m 90 -o /dev/null -w "withdraw $i %{http_code} %{time_total}\n" -X POST \
      "localhost:8090/api/db/withdraw?from=110-1&amount=1" > $E/w-$i.code &
  done
  wait ;;
refused)  # 9편: 대외 기관 포트를 REJECT로 막고 시세 조회 5건을 보낸다
  sh $D/../09-network/net.sh -A INPUT -p tcp --dport 9090 --syn -j REJECT --reject-with tcp-reset
  for i in 1 2 3 4 5; do curl -s -o /dev/null -w "quote $i %{http_code} %{time_total}\n" localhost:8090/api/quotes/$i; done > $E/q.code
  sh $D/../09-network/net.sh -F INPUT ;;
cpu)  # 6편: 백트래킹이 많은 정규식 검증 요청 2건을 보낸다
  for i in 1 2; do
    curl -s -m 60 -o /dev/null -w "validate $i %{http_code} %{time_total}\n" --data-binary @bulk/broken.csv \
      -H 'Content-Type: text/plain' localhost:8090/api/bulk-transfers/validate > $E/v-$i.code &
  done
  wait ;;
esac
sleep 5   # 에이전트가 거래 기록을 수집 서버로 보낼 때까지 기다린다
ms > $E/to.txt
cat $E/*.code | sort > $E/results.txt
python3 $D/pp.py list $(cat $E/from.txt) $(cat $E/to.txt) > $E/tx.txt
echo "$1 done: $(wc -l < $E/tx.txt) tx"
