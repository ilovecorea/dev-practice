#!/bin/bash
# 중급 6편: 빌드 도구 없이 JUnit Console Launcher 로 테스트를 실행한다.
#
#   ./run.sh                    다섯 테스트 클래스를 차례로 실행
#   ./run.sh MemberNestedTest   클래스 하나만 실행
#   ./run.sh MemberNestedTest --exclude-tag slow   뒤의 인자는 Console Launcher 에 그대로 넘긴다
#
# JUnit 실행 파일(junit-platform-console-standalone)이 없으면 Maven Central 에서 받는다.
# FailDemoTest 와 MemberNestedTest 의 largePrice 는 실패하는 것이 정상이다(글의 출력과 같다).
# 그래서 이 스크립트의 종료 코드는 1이다.
set -u
cd "$(dirname "$0")"
VERSION=6.1.3
JAR=junit-platform-console-standalone-$VERSION.jar
[ -f "$JAR" ] || curl -fsSLO "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$VERSION/$JAR" || exit 2

rm -rf out
javac -d out/main src/main/Discount.java || exit 2
javac -d out/test -cp "out/main:$JAR" src/test/*.java || exit 2

status=0
if [ $# -gt 0 ]; then
  class="$1"; shift
  java -jar "$JAR" execute --class-path out/main:out/test --select-class "$class" "$@" || status=1
else
  for class in DiscountTest FailDemoTest GradeParamTest GradeCaseTest MemberNestedTest; do
    java -jar "$JAR" execute --class-path out/main:out/test --select-class "$class" || status=1
  done
fi
exit $status
