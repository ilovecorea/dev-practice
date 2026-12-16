#!/bin/bash
# 모든 예제를 JDK 8로 컴파일하고, 스스로 끝나는 예제(ch01~ch08)를 실행해 종료 코드와 출력을 확인한다.
# 출력은 expected/<폴더>/<클래스>.txt 와 비교한다. 기대 출력은 글에 실린 출력과 같다.
#
#   ./check.sh
#
# JDK 8의 위치는 아래 순서로 찾는다.
#   1. 환경 변수 J8            예) J8=/usr/lib/jvm/temurin-8-jdk ./check.sh
#   2. 환경 변수 JAVA_HOME_8_X64 (GitHub Actions 러너가 지정해 둔 값)
#   3. macOS 의 /usr/libexec/java_home -v 1.8
# JDK 25(J25, JAVA_HOME_25_X64, java_home -v 25)가 있으면 ch02/java25 도 컴파일하고 실행한다.
# ch09 는 메모리 부족을 일부러 일으키고 ch10 은 끝나지 않으므로 컴파일만 한다.
# ch11~ch13 은 결과가 일정한 예제만 실행하고, ch14 는 DB가 필요해 드라이버가 있을 때 컴파일만 한다.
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
JDK8_VERSION="$("$J8/bin/java" -version 2>&1 | head -1 | sed -E 's/.*"([^"]+)".*/\1/')"

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
fail=0

# compile <JDK> <소스 폴더> <클래스 폴더>: 폴더의 모든 .java 를 한 번에 컴파일한다.
compile() {
  mkdir -p "$3"
  "$1/bin/javac" -encoding UTF-8 -nowarn -d "$3" "$2"/*.java 2> "$work/javac.err" || {
    cat "$work/javac.err"; echo "[실패] 컴파일: $2"; fail=1; return 1; }
}

# 글을 쓸 때 사용한 JDK 8의 판. ch01 의 예제는 JDK 판과 보안 설정을 출력하므로 이 판일 때만 출력을 비교한다.
POST_JDK8="1.8.0_514"

# run_all <JDK> <클래스 폴더> <기대 출력 폴더>: main 메서드가 있는 클래스를 모두 실행한다.
# 종료 코드를 확인하고, 기대 출력 파일이 있으면 출력을 비교한다.
run_all() {
  local c
  for c in $(cd "$2" && ls *.class | grep -v '\$' | sed 's/\.class$//'); do
    "$1/bin/javap" -cp "$2" "$c" | grep -q 'public static void main' || continue
    run_one "$1" "$2" "$3" "$c"
  done
}

# run_one <JDK> <클래스 폴더> <기대 출력 폴더> <클래스>: 클래스 하나를 실행하고 출력을 비교한다.
run_one() {
  local c="$4" exp
  if [ -n "${SKIP_RUN:-}" ] && printf ' %s ' "$SKIP_RUN" | grep -qF " $c "; then
    echo "   실행 건너뜀 $c (예외로 끝나는 예제)"; return
  fi
  for _ in 1; do
    if ! (cd "$work" && "$1/bin/java" -cp "$2" "$c" > "$work/run.out" 2>&1); then
      tail -5 "$work/run.out"; echo "[실패] 실행: $c"; fail=1; continue
    fi
    exp="expected/$3/$c.txt"
    if [ ! -f "$exp" ]; then
      echo "   실행 $c (출력 비교 없음)"; continue
    fi
    if [ "$3" = ch01 ] && [ "$JDK8_VERSION" != "$POST_JDK8" ]; then
      echo "   실행 $c (JDK $JDK8_VERSION 은 글의 $POST_JDK8 과 달라 출력 비교를 건너뜀)"; continue
    fi
    if [ "$c" = CharsetDemo ] && ! head -1 "$work/run.out" | grep -q 'UTF-8$'; then
      echo "   실행 $c (기본 문자 집합이 UTF-8이 아니라 출력 비교를 건너뜀)"; continue
    fi
    # ExecutorDemo, LazyInitDemo 는 작업을 맡은 스레드의 번호가 실행할 때마다 바뀐다.
    if diff <(sed -E 's/pool-N-thread-[0-9]+/pool-N-thread-?/; s/worker-[0-9]+/worker-?/' "$exp") \
            <(sed -E 's/pool-N-thread-[0-9]+/pool-N-thread-?/; s/worker-[0-9]+/worker-?/' "$work/run.out") > "$work/diff.out"; then
      echo "   실행 $c (출력 같음)"
    else
      cat "$work/diff.out"; echo "[실패] 출력이 다름: $c"; fail=1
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
run_all "$J8" "$work/ch01" ch01
must_fail "$J8" ch01/Blank.java

echo "== ch02/java8"
compile "$J8" ch02/java8 "$work/ch02-8" && run_all "$J8" "$work/ch02-8" ch02-java8
if [ -n "$J25" ] && [ -x "$J25/bin/javac" ]; then
  echo "== ch02/java25 ($("$J25/bin/java" -version 2>&1 | head -1))"
  compile "$J25" ch02/java25 "$work/ch02-25" && run_all "$J25" "$work/ch02-25" ch02-java25
  echo "== ch02/java25 는 JDK 8로 컴파일되지 않는다"
  for f in ch02/java25/*.java; do must_fail "$J8" "$f"; done
else
  echo "== ch02/java25 는 JDK 25가 없어 건너뜁니다."
fi

for ch in ch03 ch04 ch05 ch06 ch07 ch08; do
  echo "== $ch"
  compile "$J8" "$ch" "$work/$ch" && run_all "$J8" "$work/$ch" "$ch"
done

echo "== ch04/errors (일부러 컴파일 오류를 내는 예제)"
for f in ch04/errors/*.java; do must_fail "$J8" "$f"; done

for ch in ch09 ch10; do
  echo "== $ch (컴파일만)"
  compile "$J8" "$ch" "$work/$ch" || true
done

echo "== ch10/loader (클래스 로더 예제)"
loader_out=$( (cd ch10/loader && J8="$J8" ./run.sh) 2>&1 )
for want in "같은 클래스인가: false" "B의 count: 1" "Counter cannot be cast to Counter" \
            "NoSuchMethodError: com.example.lib.Fee.calc(JI)J" "Loaded com.example.lib.Fee from" "fee-1.0.jar]"; do
  printf '%s\n' "$loader_out" | grep -qF "$want" || { echo "[실패] ch10/loader: $want"; fail=1; }
done

echo "== ch11 (RawTypeDemo 는 ClassCastException 으로 끝나는 예제라 실행하지 않는다)"
compile "$J8" ch11 "$work/ch11" && SKIP_RUN="RawTypeDemo" run_all "$J8" "$work/ch11" ch11
for f in ch11/errors/InvariantError.java ch11/errors/ExtendsAddError.java ch11/errors/ErasureError.java; do must_fail "$J8" "$f"; done

echo "== ch12"
compile "$J8" ch12 "$work/ch12" && run_all "$J8" "$work/ch12" ch12

# ch12/tools 는 Lombok, Commons Lang jar 가 필요하다. jar 가 있으면 컴파일만 한다(실행 시간이 매번 달라 출력은 비교하지 않는다).
if ls ch12/tools/lib/lombok-*.jar ch12/tools/lib/commons-lang3-*.jar > /dev/null 2>&1; then
  echo "== ch12/tools (컴파일만, 실행은 ch12/tools/run.sh)"
  mkdir -p "$work/ch12-tools"
  "$J8/bin/javac" -encoding UTF-8 -nowarn -cp "$(ls ch12/tools/lib/*.jar | tr '\n' ':')" -d "$work/ch12-tools" ch12/tools/*.java \
    || { echo "[실패] 컴파일: ch12/tools"; fail=1; }
else
  echo "== ch12/tools 는 Lombok, Commons Lang jar(ch12/tools/lib)가 없어 건너뜁니다."
fi

# ch13 의 VisibilityDemo, SingletonFieldDemo, SharedMapDemo, PerfDemo, LeakDemo 는
# 결과가 실행할 때마다 달라지거나(스레드, 시간) 운영체제 설정이 필요하므로 컴파일만 한다.
echo "== ch13 (결과가 일정한 예제만 실행)"
if compile "$J8" ch13 "$work/ch13"; then
  for c in LazyInitDemo ThreadLocalDemo SuppressedDemo; do run_one "$J8" "$work/ch13" ch13 "$c"; done
fi

# ch14 는 Oracle Database 와 JDBC 드라이버가 필요하다. 드라이버 jar 가 있으면 컴파일만 한다.
if ls ch14/lib/ojdbc8-*.jar > /dev/null 2>&1; then
  echo "== ch14 (컴파일만, 실행은 ch14/run.sh)"
  mkdir -p "$work/ch14"
  "$J8/bin/javac" -encoding UTF-8 -nowarn -cp "$(ls ch14/lib/ojdbc8-*.jar | head -1)" -d "$work/ch14" ch14/*.java \
    || { echo "[실패] 컴파일: ch14"; fail=1; }
else
  echo "== ch14 는 JDBC 드라이버(ch14/lib/ojdbc8-*.jar)가 없어 건너뜁니다."
fi

if [ "$fail" = 1 ]; then echo "실패한 항목이 있습니다."; exit 1; fi
echo "모두 통과했습니다."
