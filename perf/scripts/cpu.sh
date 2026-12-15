#!/bin/bash
# 3편: 부하 발생기, 앱, DB 컨테이너의 CPU 사용률을 4초마다 한 줄로 기록한다.
# CPU 사용률은 cgroup의 cpu.stat(usage_usec)이 4초 동안 늘어난 양으로 계산한다. 코어 하나가 100%다.
# 사용법: scripts/cpu.sh > cpu.txt  (멈출 때는 Ctrl+C)
cpu() {
  docker exec "$1" sh -c 'a=$(grep usage_usec /sys/fs/cgroup/cpu.stat | cut -d" " -f2); sleep 4;
    b=$(grep usage_usec /sys/fs/cgroup/cpu.stat | cut -d" " -f2); echo $(( (b - a) / 40000 ))'
}
while true; do
  cpu perf-agent > /tmp/cpu-agent.$$ & cpu perf-app > /tmp/cpu-app.$$ & cpu perf-oracle > /tmp/cpu-db.$$ &
  wait
  echo "$(date +%T) agent=$(cat /tmp/cpu-agent.$$)% app=$(cat /tmp/cpu-app.$$)% db=$(cat /tmp/cpu-db.$$)%"
done
