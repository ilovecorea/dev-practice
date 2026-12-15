#!/bin/bash
# eclipse.ini 의 메모리 설정이 실제 이클립스 JVM에 적용되는지 확인한다(Mac).
# 사용법: ./heap-check.sh [확인할 eclipse.ini 경로]
#   경로를 주지 않으면 설치된 이클립스의 eclipse.ini 를 쓴다.
# 이클립스를 화면 없이 30초 동안 실행하고, 내장 JRE의 jcmd 로 힙 크기를 읽는다.
set -eu
APP=${ECLIPSE_APP:-/Applications/Eclipse.app}
E=$APP/Contents/MacOS/eclipse
INI=${1:-$APP/Contents/Eclipse/eclipse.ini}
JBIN=$(ls -d "$APP"/Contents/Eclipse/plugins/org.eclipse.justj.openjdk.hotspot.jre.full.*/jre/bin | head -1)
HERE=$(cd "$(dirname "$0")" && pwd)
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

"$E" --launcher.ini "$INI" -nosplash -data "$TMP/ws" -configuration "$TMP/cfg" \
  -application org.eclipse.ant.core.antRunner -buildfile "$HERE/sleep.xml" > "$TMP/eclipse.log" 2>&1 &

# 이클립스 JVM이 뜰 때까지 기다린 뒤 프로세스 ID를 찾는다.
PID=""
for i in $(seq 1 20); do
  sleep 1
  PID=$(pgrep -f -- "-data $TMP/ws " | head -1 || true)
  [ -n "$PID" ] && break
done
if [ -z "$PID" ]; then
  echo "이클립스 JVM을 찾지 못했습니다. 출력:"; grep -v DEBUG "$TMP/eclipse.log" | head -20; exit 1
fi

echo "eclipse.ini: $INI"
"$JBIN/jcmd" "$PID" VM.flags | tr ' ' '\n' | grep -E '^-XX:(InitialHeapSize|MaxHeapSize)='
"$JBIN/jcmd" "$PID" GC.heap_info | sed -n 2p
kill "$PID" 2>/dev/null || true
wait 2>/dev/null || true
