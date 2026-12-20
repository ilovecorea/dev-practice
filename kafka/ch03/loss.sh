#!/bin/bash
# 복제가 멈춘 사이에 리더가 장애로 종료되는 상황을 만든다.
# 사용법: ch03/loss.sh <acks 값>   (프로젝트 폴더에서 실행)
ACKS=$1
TOPIC=ch03-loss-$ACKS
KT="docker exec kafka-ch03-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka1:9092"
# 연결 재시도 경고(WARN)는 화면에서 뺀다.
java() {
  "$JAVA_HOME/bin/java" -cp "build/install/kafka-practice/lib/*" "com.example.kafka.ch03.$@" \
    | grep --line-buffered -v WARN
}

$KT --delete --if-exists --topic "$TOPIC"; sleep 1
# 리더가 1번 브로커가 되도록 복제본의 순서를 정해 토픽을 만든다.
$KT --create --topic "$TOPIC" --replica-assignment 1:2:3
sleep 2

java LossProducer "$TOPIC" 200 "acks=$ACKS" &      # 4초 동안 200건을 보낸다
PRODUCER=$!
sleep 2
docker pause kafka-ch03-2 kafka-ch03-3 > /dev/null  # 복제본을 가진 두 브로커가 멈춘다
sleep 1
docker kill kafka-ch03-1 > /dev/null                # 리더가 종료된다
docker unpause kafka-ch03-2 kafka-ch03-3 > /dev/null
wait $PRODUCER

java TopicCheck "$TOPIC" 200
docker start kafka-ch03-1 > /dev/null               # 다음 실습을 위해 되돌린다
sleep 10
