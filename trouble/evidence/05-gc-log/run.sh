#!/bin/sh
# 사용법: ./run.sh <이름> "<JAVA_OPTS>"  (trouble-practice 폴더에서 실행)
NAME=$1; OPTS=$2; D=$PWD/evidence/05-gc-log/$NAME
rm -rf "$D"; mkdir -p "$D"
docker rm -f trouble-gc >/dev/null 2>&1
docker run -d --name trouble-gc -p 8091:8080 -m 1g --cpus 2 -e TZ=Asia/Seoul \
  -e JAVA_OPTS="$OPTS -Xlog:gc*:file=/app/logs/gc.log:time,uptime,level,tags" \
  -v "$D":/app/logs trouble-practice-app >/dev/null
for i in $(seq 1 60); do curl -sf localhost:8091/actuator/health >/dev/null && break; sleep 1; done
ab -q -n 400 -c 10 http://localhost:8091/api/daily-reports/1 > "$D/warmup.txt" 2>&1
date +%Y-%m-%dT%H:%M:%S > "$D/start.txt"
ab -n 20000 -c 10 http://localhost:8091/api/daily-reports/1 > "$D/ab.txt" 2>&1
docker exec trouble-gc jcmd 1 VM.flags > "$D/flags.txt" 2>&1
docker exec trouble-gc jcmd 1 GC.class_histogram > /dev/null 2>&1
sleep 1
docker exec trouble-gc jcmd 1 GC.heap_info > "$D/heap-info.txt" 2>&1
docker rm -f trouble-gc >/dev/null
grep "Heap Inspection" "$D/gc.log" | grep "gc  *\]" | sed "s/.*GC(/GC(/"
grep -E "Requests per second|Time taken|Failed requests" "$D/ab.txt"
sed -n '/Percentage/,$p' "$D/ab.txt" | grep -E " 50%| 99%|100%"
