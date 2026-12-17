#!/bin/bash
# 정산 배치 스크립트를 같은 순서로 실행해 출력과 종료 코드를 남긴다
# 사용법: check.sh 스크립트폴더(bin.orig 또는 bin)
BATCH=$HOME/work/10/batch
B=$BATCH/${1:?사용법: check.sh bin.orig 또는 bin}

run() {
  echo "\$ $(basename "$1")${2:+ ${*:2}}"
  "$@" 2>&1 | sed -E 's/PID [0-9]+/PID N/; s/\([0-9]+\) - No such/(N) - No such/'
  echo "rc=${PIPESTATUS[0]}"
}

"$BATCH/reset.sh"
echo "## 스크립트 폴더에서 실행"
cd "$B" || exit
run ./start_batch.sh
run ./stop_batch.sh
run ./start_batch.sh
kill -9 "$(cat "$BATCH/run/settle.pid")"
sleep 1
run ./start_batch.sh
run ./stop_batch.sh
echo "## 홈 폴더에서 실행"
cd "$HOME" || exit
run "$B/start_batch.sh"
run "$B/stop_batch.sh"
run "$B/clean_log.sh" 20270105
run "$B/clean_log.sh" 20261217
run "$B/send_file.sh" 20261216
echo "## 보관 폴더와 전송 폴더"
cd "$BATCH" && find archive send -type f | sort
