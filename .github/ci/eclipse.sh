#!/bin/bash
# eclipse 폴더: 실습 프로젝트를 JDK 8로 빌드하고 실행한다. 이클립스 자체는 실행하지 않는다.
# build 워크플로가 이 폴더에 설치하는 JDK 8(JAVA_HOME_8_X64)을 쓴다.
set -euo pipefail
: "${JAVA_HOME_8_X64:?JDK 8이 설치되지 않았습니다}"
export JAVA_HOME="$JAVA_HOME_8_X64"
export PATH="$JAVA_HOME/bin:$PATH"
java -version

out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT

# 이클립스 프로젝트(src 폴더 하나)를 javac 로 컴파일한다.
for p in hello8 shop8 debug8 fmt8 git8/project; do
  echo "== $p"
  mkdir -p "$out/$p"
  javac -encoding UTF-8 -d "$out/$p" $(find "$p/src" -name '*.java')
done
java -cp "$out/hello8" com.example.hello.Hello
java -cp "$out/shop8" com.example.shop.ShopApp

echo "== trouble8"
mkdir -p "$out/trouble8" "$out/ws/.metadata"
touch "$out/ws/.metadata/.lock"
javac -encoding UTF-8 -d "$out/trouble8" trouble8/LockCheck.java
java -cp "$out/trouble8" LockCheck "$out/ws"

echo "== maven8"
(cd maven8 && mvn -B -q clean test)
echo "== gradle8"
(cd gradle8 && ./gradlew --no-daemon -q clean test)
