#!/bin/sh
# 6편 실측: 힙 128MB에 부하를 걸어 GC 스레드가 CPU를 쓰는 모습을 기록한다. trouble-practice 폴더에서 실행.
E=$PWD/evidence/06-cpu/gc; rm -rf $E; mkdir -p $E
docker rm -f trouble-gc >/dev/null 2>&1
docker run -d --name trouble-gc -p 8091:8080 -m 1g --cpus 2 -e TZ=Asia/Seoul \
  -e JAVA_OPTS="-Xms128m -Xmx128m -XX:+UseG1GC -Xlog:gc:file=/app/logs/gc.log:time" \
  -v $E:/app/logs trouble-practice-app >/dev/null
until curl -sf localhost:8091/actuator/health >/dev/null; do sleep 1; done
ab -q -n 400 -c 10 http://localhost:8091/api/daily-reports/1 >/dev/null 2>&1
ab -n 40000 -c 10 http://localhost:8091/api/daily-reports/1 > $E/ab.txt 2>&1 &
sleep 25
docker stats --no-stream trouble-gc > $E/docker-stats.txt
docker exec trouble-gc top -b -H -n 1 -w 512 -p 1 > $E/top.txt
docker exec -i trouble-gc sh -s 1 6 < cpu-threads.sh > $E/cpu-threads.txt
wait
docker rm -f trouble-gc >/dev/null
echo done
