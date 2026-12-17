#!/bin/bash
# setenv.sh: 배치 디렉터리를 변수에 넣고 그 디렉터리로 이동한다
BATCH_HOME=/home/ops/work/01/batch
mkdir -p "$BATCH_HOME"
cd "$BATCH_HOME"
echo "스크립트 안: PID=$$, PWD=$PWD"
