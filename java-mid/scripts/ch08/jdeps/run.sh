#!/bin/bash
# 중급 8편 "jdeps로 필요한 모듈 찾기", "jlink로 런타임 이미지 만들기" 절.
# 1) 코드를 app.jar 로 묶고, jdeps 로 이 JAR가 쓰는 JDK 모듈을 출력한다(java.base,java.logging).
# 2) 그 모듈만 넣은 런타임 이미지를 jlink 로 만들고, 그 런타임으로 app.jar 를 실행한다.
# 3) java.base 만 넣은 런타임으로 실행하면 Logger 클래스를 찾지 못한다.
# --compress=zip-6 은 Java 21 이상의 jlink 에서 쓸 수 있다.
set -e
cd "$(dirname "$0")"
rm -rf out app.jar runtime runtime-base
javac --release 11 -d out src/com/example/app/Main.java
jar --create --file app.jar --main-class com.example.app.Main -C out .
MODULES="$(jdeps --print-module-deps app.jar)"
echo "$MODULES"

jlink --add-modules "$MODULES" \
      --strip-debug --no-header-files --no-man-pages --compress=zip-6 \
      --output runtime
runtime/bin/java -jar app.jar
runtime/bin/java --list-modules

jlink --add-modules java.base --output runtime-base
runtime-base/bin/java -jar app.jar || true
