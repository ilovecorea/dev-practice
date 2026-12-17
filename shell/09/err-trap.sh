#!/bin/bash
# ERR trap 으로 실패한 위치를 기록한다
set -Eeuo pipefail

on_err() {
  local rc=$?
  echo "[ERROR] 종료 코드=$rc 줄=$1 함수=${FUNCNAME[1]} 명령=[$BASH_COMMAND]" >&2
}
trap 'on_err $LINENO' ERR

load_branch() {
  local f=$1
  echo "읽는 파일: $f"
  wc -l < "$f"
}

echo "시작"
load_branch /data/in/branch.csv
echo "끝"
