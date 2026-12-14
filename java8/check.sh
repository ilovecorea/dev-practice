#!/bin/bash
# 모든 예제를 JDK 8로 컴파일하고, 스스로 끝나는 예제(ch01~ch08)를 실행해 종료 코드를 확인한다.
#
#   ./check.sh
#
# JDK 8의 위치는 아래 순서로 찾는다.
#   1. 환경 변수 J8            예) J8=/usr/lib/jvm/temurin-8-jdk ./check.sh
#   2. 환경 변수 JAVA_HOME_8_X64 (GitHub Actions 러너가 지정해 둔 값)
#   3. macOS 의 /usr/libexec/java_home -v 1.8
# JDK 25(J25, JAVA_HOME_25_X64, java_home -v 25)가 있으면 ch02/java25 도 컴파일하고 실행한다.
# ch09 는 메모리 부족을 일부러 일으키고 ch10 은 끝나지 않으므로 컴파일만 한다.
set -euo pipefail
cd "$(dirname "$0")"

find_jdk() { # find_jdk <직접 지정한 값> <러너 변수 값> <java_home 버전>
  if [ -n "$1" ]; then echo "$1"; return; fi
  if [ -n "$2" ]; then echo "$2"; return; fi
  if [ -x /usr/libexec/java_home ]; then /usr/libexec/java_home -v "$3" --failfast 2>/dev/null || true; fi
}
J8="$(find_jdk "${J8:-}" "${JAVA_HOME_8_X64:-}" 1.8)"
J25="$(find_jdk "${J25:-}" "${JAVA_HOME_25_X64:-}" 25)"
[ -n "$J8" ] && [ -x "$J8/bin/javac" ] || { echo "JDK 8을 찾지 못했습니다. J8 에 JDK 8의 경로를 지정합니다." >&2; exit 1; }
"$J8/bin/java" -version 2>&1 | head -1
"$J8/bin/java" -version 2>&1 | grep -q '"1\.8\.' || { echo "J8 이 JDK 8이 아닙니다: $J8" >&2; exit 1; }

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
fail=0

# compile <JDK> <소스 폴더> <클래스 폴더>: 폴더의 모든 .java 를 한 번에 컴파일한다.
compile() {
  mkdir -p "$3"
  "$1/bin/javac" -encoding UTF-8 -nowarn -d "$3" "$2"/*.java 2> "$work/javac.err" || {
    cat "$work/javac.err"; echo "[실패] 컴파일: $2"; fail=1; return 1; }
}

# run_all <JDK> <클래스 폴더>: main 메서드가 있는 클래스를 모두 실행한다. 출력은 버리고 종료 코드만 본다.
run_all() {
  local c
  for c in $(cd "$2" && ls *.class | grep -v '\$' | sed 's/\.class$//'); do
    "$1/bin/javap" -cp "$2" "$c" | grep -q 'public static void main' || continue
    if (cd "$work" && "$1/bin/java" -cp "$2" "$c" > "$work/run.out" 2>&1); then
      echo "   실행 $c"
    else
      tail -5 "$work/run.out"; echo "[실패] 실행: $c"; fail=1
    fi
  done
}

# must_fail <JDK> <파일>: 일부러 컴파일 오류를 내는 예제가 실제로 오류를 내는지 본다.
must_fail() {
  if "$1/bin/javac" -encoding UTF-8 -d "$work/err" "$2" > /dev/null 2>&1; then
    echo "[실패] 컴파일 오류가 나야 하는데 컴파일되었습니다: $2"; fail=1
  else
    echo "   컴파일 오류 확인 $2"
  fi
}
mkdir -p "$work/err"

echo "== ch01 (Blank.java 는 Java 8에 없는 메서드를 써서 컴파일 오류가 난다)"
mkdir -p "$work/ch01"
for f in ch01/*.java; do
  [ "$f" = ch01/Blank.java ] && continue
  "$J8/bin/javac" -encoding UTF-8 -d "$work/ch01" "$f" || { echo "[실패] 컴파일: $f"; fail=1; }
done
run_all "$J8" "$work/ch01"
must_fail "$J8" ch01/Blank.java

echo "== ch02/java8"
compile "$J8" ch02/java8 "$work/ch02-8" && run_all "$J8" "$work/ch02-8"
if [ -n "$J25" ] && [ -x "$J25/bin/javac" ]; then
  echo "== ch02/java25 ($("$J25/bin/java" -version 2>&1 | head -1))"
  compile "$J25" ch02/java25 "$work/ch02-25" && run_all "$J25" "$work/ch02-25"
  echo "== ch02/java25 는 JDK 8로 컴파일되지 않는다"
  for f in ch02/java25/*.java; do must_fail "$J8" "$f"; done
else
  echo "== ch02/java25 는 JDK 25가 없어 건너뜁니다."
fi

for ch in ch03 ch04 ch05 ch06 ch07 ch08; do
  echo "== $ch"
  compile "$J8" "$ch" "$work/$ch" && run_all "$J8" "$work/$ch"
done

echo "== ch04/errors (일부러 컴파일 오류를 내는 예제)"
for f in ch04/errors/*.java; do must_fail "$J8" "$f"; done

for ch in ch09 ch10; do
  echo "== $ch (컴파일만)"
  compile "$J8" "$ch" "$work/$ch" || true
done

if [ "$fail" = 1 ]; then echo "실패한 항목이 있습니다."; exit 1; fi
echo "모두 통과했습니다."
