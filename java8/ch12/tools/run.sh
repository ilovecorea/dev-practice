#!/bin/bash
# 12편 equals, hashCode 생성 도구 예제를 JDK 8로 컴파일하고 실행한다.
# 준비: lib/lombok-1.18.48.jar, lib/commons-lang3-3.22.0.jar (README 참고)
set -e
cd "$(dirname "$0")"
J8=${J8:-$(/usr/libexec/java_home -v 1.8 --failfast)}
CP=lib/lombok-1.18.48.jar:lib/commons-lang3-3.22.0.jar
mkdir -p out
"$J8/bin/javac" -encoding UTF-8 -cp "$CP" -d out *.java
"$J8/bin/java" -cp "out:$CP" ToolsDemo
