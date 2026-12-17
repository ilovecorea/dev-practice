#!/bin/bash
# hello.sh: 인사말과 이 스크립트를 실행한 명령을 출력한다
echo "안녕하세요, $(whoami)님"
echo "실행한 명령: $(ps -o args= -p $$)"
