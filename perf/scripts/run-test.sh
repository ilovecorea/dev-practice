#!/bin/zsh
# 6편: 앱을 지금 셸 변수(JAVA_OPTS, POOL_SIZE, TOMCAT_THREADS)로 다시 띄우고, nGrinder REST API로 테스트를 한 번 실행한다.
# 결과는 out/<이름>/ 에 남긴다.
#   app.log    앱 표준 출력(GC 로그 포함)
#   watch.txt  scripts/watch.sh 기록
#   rt/        hist.groovy가 남긴 요청별 응답 시간 파일(Timeline.java 입력)
# 사용법: scripts/run-test.sh <이름> <가상 사용자 수> <실행 초> [생각 시간 ms(기본 0)]
# 예)     POOL_SIZE=20 scripts/run-test.sh pool20 32 75
# 전제: 1편 compose.yaml 과 ngrinder/compose.yaml 이 떠 있고, nGrinder에 hist.groovy 를 올려 두었다(5편).
set -e
name=$1; vu=$2; dur=$3; think=${4:-0}
NG=http://localhost:18086
out=out/$name
rm -rf $out; mkdir -p $out

# 1) 설정값을 반영해 앱을 다시 띄우고, 상태가 UP이 될 때까지 기다린다.
docker compose up -d --force-recreate app > /dev/null 2>&1
until curl -s -m 2 localhost:8085/actuator/health | grep -q UP; do sleep 2; done

# 2) JIT 컴파일이 끝나도록 조회 두 가지를 400번씩 미리 호출한다.
for i in $(seq 1 400); do
  curl -s -o /dev/null localhost:8085/accounts/A000000$((i % 9 + 1))
  curl -s -o /dev/null localhost:8085/accounts/A000000$((i % 9 + 1))/transfers
done
docker exec perf-agent rm -rf /tmp/rt

# 3) 테스트를 만든다. param은 hist.groovy의 "계좌 수,잔액 조회 %,내역 조회 %,생각 시간 ms"이다.
body=$(python3 -I -c '
import json, sys
name, vu, dur, think = sys.argv[1:]
print(json.dumps({"testName": name, "agentCount": 1, "vuserPerAgent": int(vu), "processes": 1, "threads": int(vu),
  "scriptName": "hist.groovy", "threshold": "D", "duration": int(dur) * 1000, "runCount": 0,
  "samplingInterval": 2, "ignoreSampleCount": 0, "param": "100000,55,30," + think,
  "useRampUp": False, "region": "NONE", "status": "READY", "safeDistribution": False}))' $name $vu $dur $think)

scripts/watch.sh > $out/watch.txt &
W=$!
id=$(curl -s -u admin:admin -H 'Content-Type: application/json' -X POST $NG/perftest/api -d "$body" \
     | python3 -I -c 'import json, sys; print(json.load(sys.stdin)["id"])')
echo "$name 테스트 번호 $id, 시작 $(date +%T)"

# 4) 테스트가 끝날 때까지 기다린 뒤 결과를 모은다.
until curl -s -u admin:admin $NG/perftest/api/$id | grep -qE '"(FINISHED|STOP_BY_ERROR|CANCELED)"'; do sleep 5; done
sleep 4; kill $W
docker logs perf-app > $out/app.log 2>&1
docker cp perf-agent:/tmp/rt $out/rt > /dev/null
curl -s -u admin:admin $NG/perftest/api/$id | python3 -I -c '
import json, sys
d = json.load(sys.stdin)
print(sys.argv[1], d["status"]["name"], "TPS", d.get("tps"), "평균 ms", d.get("meanTestTime"), "오류", d.get("errors"))' $name
