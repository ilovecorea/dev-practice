#!/bin/bash
# 리더의 응답이 늦어 생산자가 같은 메시지를 다시 보내는 상황을 만든다.
# 사용법: ch03/dup.sh <enable.idempotence 값>   (프로젝트 폴더에서 실행)
IDEM=$1
TOPIC=ch03-dup-$IDEM
KT="docker exec kafka-ch03-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka1:9092"
# 연결 재시도 경고(WARN)는 화면에서 뺀다.
java() {
  "$JAVA_HOME/bin/java" -cp "build/install/kafka-practice/lib/*" "com.example.kafka.ch03.$@" \
    | grep --line-buffered -v WARN
}

$KT --delete --if-exists --topic "$TOPIC"; sleep 1
$KT --create --topic "$TOPIC" --replica-assignment 1:2:3
sleep 2

# 응답을 1초만 기다리고 다시 보내게 한다(request.timeout.ms 의 기본값은 30초다).
java LossProducer "$TOPIC" 200 "enable.idempotence=$IDEM" acks=all request.timeout.ms=1000 &
PRODUCER=$!
sleep 2
docker pause kafka-ch03-1 > /dev/null               # 리더가 4초 동안 멈춘다
sleep 4
docker unpause kafka-ch03-1 > /dev/null
wait $PRODUCER

java TopicCheck "$TOPIC" 200
