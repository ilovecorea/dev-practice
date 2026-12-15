#!/bin/zsh
# 10편: 1편의 목표 부하(200 TPS, 조회 70%, 이체 30%)를 30분 동안 유지하는 최종 테스트를 실행하고 결과를 out/<이름>/ 에 남긴다.
# 가상 사용자 210명이 거래마다 생각 시간 0.995초를 쉬므로, TPS 상한은 210 ÷ (0.995초 + 응답 시간)이다.
# 4편에서 다룬 대로 상한을 목표 200 TPS보다 5% 높게 잡아, 응답 시간이 늘어도 200 이상을 확인할 수 있게 한다.
# 가상 사용자는 1초에 21명씩 늘리고(Ramp-Up), 첫 거래 기록부터 2분은 안정화 구간으로 보고 판정에서 뺀다.
# 에이전트가 준비되는 시간이 있어 첫 기록은 테스트 시작보다 늦으므로, 실행 시간은 측정 분에 3분을 더한다.
# 사용법: scripts/final-test.sh <이름> [측정 분(기본 30)]
# 전제: 1편 compose.yaml 과 ngrinder/compose.yaml 이 떠 있고, nGrinder에 hist.groovy 를 올려 두었다(5편).
set -e
name=$1; minutes=${2:-30}
NG=http://localhost:18086
out=out/$name
rm -rf $out; mkdir -p $out

# 1) 6편에서 정한 설정으로 앱을 다시 띄운다. 커넥션 풀은 목표 부하에 충분한 10개다.
export JAVA_OPTS="-Xms512m -Xmx512m -XX:+UseG1GC" POOL_SIZE=10 APP_CPUS=2
docker compose up -d --force-recreate app > /dev/null 2>&1
until curl -s -m 2 localhost:8085/actuator/health | grep -q UP; do sleep 2; done
docker exec perf-agent rm -rf /tmp/rt

# 2) 테스트를 만든다. param은 hist.groovy의 "계좌 수,잔액 조회 %,거래 내역 조회 %,생각 시간 ms"이고 나머지 30%가 이체다.
body=$(python3 -I -c '
import json, sys
name, sec = sys.argv[1], int(sys.argv[2])
print(json.dumps({"testName": name, "agentCount": 1, "vuserPerAgent": 210, "processes": 1, "threads": 210,
  "scriptName": "hist.groovy", "threshold": "D", "duration": sec * 1000, "runCount": 0,
  "samplingInterval": 2, "ignoreSampleCount": 0, "param": "100000,50,20,995",
  "useRampUp": True, "rampUpType": "THREAD", "rampUpInitCount": 0, "rampUpInitSleepTime": 0,
  "rampUpStep": 21, "rampUpIncrementInterval": 1000,
  "region": "NONE", "status": "READY", "safeDistribution": False}))' $name $(( (minutes + 3) * 60 )))

scripts/watch.sh > $out/watch.txt &
W=$!
id=$(curl -s -u admin:admin -H 'Content-Type: application/json' -X POST $NG/perftest/api -d "$body" \
     | python3 -I -c 'import json, sys; print(json.load(sys.stdin)["id"])')
echo "$name 테스트 번호 $id, 시작 $(date +%T)"

# 3) 끝날 때까지 기다린 뒤 결과를 모은다.
until curl -s -u admin:admin $NG/perftest/api/$id | grep -qE '"(FINISHED|STOP_BY_ERROR|CANCELED)"'; do sleep 10; done
sleep 4; kill $W
docker logs perf-app > $out/app.log 2>&1
docker cp perf-agent:/tmp/rt $out/rt > /dev/null
curl -s -u admin:admin $NG/perftest/api/$id > $out/perftest.json
python3 -I -c '
import json, sys
d = json.load(open(sys.argv[1]))
print("nGrinder 상태", d["status"]["name"], "TPS", d.get("tps"), "평균 ms", d.get("meanTestTime"),
      "성공", d.get("tests"), "오류", d.get("errors"))' $out/perftest.json

# 4) 판정 구간(첫 거래 기록에서 2분 뒤부터 측정 분만큼)의 거래별 TPS와 응답 시간, CPU 사용률 평균을 출력한다.
from=120; to=$(( 120 + minutes * 60 ))
echo "== 판정 구간: 첫 기록부터 ${from}~${to}초, 거래별"
for t in all balance history transfer; do
  printf "%-9s " $t; java ngrinder/Timeline.java $out/rt 60 $t $from $to | tail -1
done
echo "== 판정 구간 CPU 사용률 평균과 최대(%, 코어 하나가 100%, 앱과 DB는 CPU 2개)"
python3 -I -c '
import glob, sys, datetime as dt
out, frm, to = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
first = min(int(open(f).readline().split(",")[0]) for f in glob.glob(out + "/rt/*.csv"))
day = dt.datetime.fromtimestamp(first / 1000).date()
s, mx, n = {}, {}, 0
for line in open(out + "/watch.txt"):
    f = line.split()
    t = dt.datetime.combine(day, dt.time.fromisoformat(f[0])).timestamp() * 1000 - first
    if not (frm * 1000 <= t < to * 1000): continue
    n += 1
    for kv in f[1:4]:
        k, v = kv.rstrip("%").split("=")
        s[k] = s.get(k, 0) + int(v); mx[k] = max(mx.get(k, 0), int(v))
for k in ("app", "db", "agent"):
    print(f"{k:6} 평균 {s[k] / n:.0f}  최대 {mx[k]}  ({n}개 기록)")' $out $from $to
