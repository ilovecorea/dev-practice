#!/usr/bin/env bash
# ch09-fill 토픽에 10KB 메시지를 보낸다. 인자: 건수, 초당 건수(-1 은 제한 없음)
docker exec kafka9-1 /opt/kafka/bin/kafka-producer-perf-test.sh --topic ch09-fill \
  --num-records "$1" --throughput "$2" --record-size 10240 \
  --producer-props bootstrap.servers=localhost:19092 acks=all | tail -1
