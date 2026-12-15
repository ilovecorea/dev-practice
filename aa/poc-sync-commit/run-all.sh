#!/bin/bash
# 회선 지연과 연결 수를 바꿔 가며 PocLoad를 세 번씩 실행하고, 결과를 results.txt에 남긴다.
# 사용: ./run-all.sh  (compose로 주 DB와 대기 DB를 띄우고 동기 복제를 켠 뒤 실행)
cd "$(dirname "$0")" || exit 2
C="docker compose -p aa-poc"
delay() {
  if [ "$1" -eq 0 ]; then
    $C exec -T -u root standby tc qdisc del dev eth0 root 2>/dev/null || true
  else
    $C exec -T -u root standby tc qdisc replace dev eth0 root netem delay "${1}ms"
  fi
  echo "# 지연 ${1}ms, 주 DB에서 대기 DB로 ping: $($C exec -T primary ping -c 5 -q standby | tail -1)"
}
run() {  # 연결 수, synchronous_commit 값
  for n in 1 2 3; do
    java -cp lib/postgresql-42.7.15.jar PocLoad.java "$1" 200 30 "$2"
  done
}
{
  delay 0;  run 10 local; run 10 on
  delay 10; run 10 on
  delay 30; run 10 on
  delay 50; run 10 on; run 20 on
  delay 0
} 2>&1 | tee results.txt
