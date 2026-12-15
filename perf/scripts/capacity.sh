#!/bin/zsh
# 9편: 가상 사용자 수를 늘려 가며 테스트하고, 부하 단계마다 TPS와 응답 시간, CPU 사용률을 한 줄로 출력한다.
# 앱의 CPU 수는 APP_CPUS(기본 2)로 정한다. 테스트마다 60초 실행하고, 앞 15초와 끝 5초는 빼고 센다.
# 사용법: APP_CPUS=2 scripts/capacity.sh <이름 앞부분> <가상 사용자 수...> [생각 시간은 THINK 변수, 기본 0]
# 예)     APP_CPUS=1 scripts/capacity.sh c1 1 2 4 8 16 32
# 출력 열: 이름, 가상 사용자, TPS, 평균·p95·p99(ms), 앱·DB·부하 발생기 CPU(%, 코어 하나가 100%), 거래당 앱 CPU(ms)
set -e
pre=$1; shift
export APP_CPUS=${APP_CPUS:-2}
printf "%-12s %4s %8s %6s %6s %6s | %5s %5s %6s | %8s\n" 이름 사용자 TPS 평균 p95 p99 app db agent 앱ms/거래
for vu in "$@"; do
  name=$pre-vu$vu
  scripts/run-test.sh $name $vu 60 ${THINK:-0} > /dev/null
  d=out/$name
  tl=$(java ngrinder/Timeline.java $d/rt 60 all 15 55 | tail -1)
  # watch.txt는 4초마다 한 줄이다. 테스트 시작과 끝이 섞인 앞 5줄과 뒤 3줄을 빼고 평균한다.
  n=$(wc -l < $d/watch.txt)
  cpu=$(awk -v n=$n 'NR > 5 && NR <= n - 3 { for (i = 2; i <= 4; i++) { split($i, kv, "="); v[kv[1]] += kv[2] + 0 } c++ }
                     END { printf "%5.0f %5.0f %6.0f", v["app"]/c, v["db"]/c, v["agent"]/c }' $d/watch.txt)
  tps=$(echo $tl | awk '{ print $3 }')
  app=$(echo $cpu | awk '{ print $1 }')
  # 거래당 앱 CPU(ms) = 앱 CPU 사용률(%) × 10 ÷ TPS. 코어 하나를 1초 쓰면 100%이고 1,000ms다.
  per=$(awk -v a=$app -v t=$tps 'BEGIN { printf "%.3f", a * 10 / t }')
  printf "%-12s %4s %8s %6s %6s %6s | %s | %8s\n" $name $vu $tps $(echo $tl | awk '{ print $4, $5, $6 }') "$cpu" $per
done
