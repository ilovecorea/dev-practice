#!/bin/bash
# 14편 JDBC 예제를 JDK 8로 컴파일하고 실행한다.
# 준비: lib/ojdbc8-23.26.4.0.0.jar, 1581 포트의 Oracle Database 19c와 사용자 bank(README 참고)
set -e
cd "$(dirname "$0")"
J8=${J8:-$(/usr/libexec/java_home -v 1.8 --failfast)}
JAR=${OJDBC:-lib/ojdbc8-23.26.4.0.0.jar}
mkdir -p out
"$J8/bin/javac" -encoding UTF-8 -d out *.java
for c in SetupDemo QueryDemo TransferDemo BatchDemo; do
  echo "== $c"
  "$J8/bin/java" -cp "out:$JAR" "$c"
done
