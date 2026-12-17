#!/bin/bash
# trap 을 확인하고, 잠시 무시했다가 되돌린다
trap 'echo "정리"' EXIT
trap 'echo "TERM 받음"; exit 143' TERM
echo "== 설정한 trap"
trap -p EXIT TERM
trap '' TERM
echo "== 파일 옮기는 동안 TERM 무시"
trap -p TERM
kill -TERM $$
echo "TERM 을 무시하고 계속 실행"
trap - TERM
echo "== TERM 기본 동작으로 되돌림"
trap -p TERM
kill -TERM $$
echo "이 줄은 실행되지 않는다"
