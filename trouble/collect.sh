#!/bin/sh
# 장애 시점의 자료를 evidence/<시각>/ 에 모은다. 사용: ./collect.sh [컨테이너 이름]
C=${1:-trouble-app}
D=evidence/$(date +%Y%m%d-%H%M%S)
mkdir -p "$D"

date '+%Y-%m-%d %H:%M:%S %z' > "$D/time.txt"
docker stats --no-stream "$C" > "$D/docker-stats.txt"
docker exec "$C" top -b -H -n 1 -p 1 > "$D/top-threads.txt"

# 스레드 덤프는 5초 간격으로 세 번 받는다. 같은 스레드가 계속 같은 곳에 있는지 비교하려면 여러 장이 필요하다.
for i in 1 2 3; do
  docker exec "$C" jcmd 1 Thread.print -l > "$D/thread-$i.txt"
  [ "$i" -lt 3 ] && sleep 5
done

docker exec "$C" jcmd 1 GC.heap_info > "$D/heap-info.txt"
docker exec "$C" jcmd 1 VM.flags > "$D/vm-flags.txt"
cp logs/app.log logs/gc.log "$D/"
echo "saved: $D"
ls "$D"
