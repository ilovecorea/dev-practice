#!/bin/sh
# 사용: ./summarize.sh <스레드 덤프 파일>
# 작업 스레드마다 이름, 상태, 맨 위의 com.example 코드 줄을 한 줄로 출력한다.
awk '
/^Found one Java-level deadlock/ { exit }
/^"http-nio-8080-exec-/ { name=$1; gsub(/"/, "", name); state=""; app=""; next }
name && /java.lang.Thread.State:/ { sub(/.*State: /, ""); state=$0; next }
name && app=="" && /at com\.example\./ { app=$2; next }
name && /^$/ { printf "%-22s %-36s %s\n", name, state, app; name="" }
' "$1"
