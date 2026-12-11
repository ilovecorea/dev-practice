#!/bin/bash
# 버전 비교 예제를 JDK 8, 11, 17, 21, 25로 실행해, 블로그 글에 실린 버전별 결과와 같은지 확인한다.
#
#   versions/run.sh            모든 예제
#   versions/run.sh ch03       3편 예제만
#
# 예제 하나는 versions/chNN/<이름>/ 폴더다.
#   cmd            실행할 셸 명령. $JAVA, $JAVAC 는 그 버전의 실행 파일이고 $ROOT 는 프로젝트 폴더다.
#   expected.<버전> 그 버전의 출력에 들어 있어야 하는 줄(한 줄에 하나). 이 파일이 없는 버전은 실행하지 않는다.
#   그 밖의 파일   임시 폴더로 복사된다. 명령은 임시 폴더에서 실행된다. 임시 폴더에는 빈 out 폴더가 있다.
#
# JDK 위치는 JAVA_HOME_8, JAVA_HOME_11 … 환경 변수로 알려 준다.
# 변수가 없으면 macOS 의 /usr/libexec/java_home 으로 찾는다. 설치되지 않은 버전은 건너뛴다.
set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
export ROOT
filter="${1:-}"
pass=0; fail=0; skip=0

home_of() { # home_of <버전>
  local var="JAVA_HOME_$1"
  if [ -n "${!var:-}" ]; then echo "${!var}"; return; fi
  local v="$1"; [ "$v" = 8 ] && v=1.8
  # java_home 은 요청한 버전이 없으면 더 높은 버전을 돌려주므로, 돌려준 JDK의 버전을 다시 확인한다.
  local h; h="$(/usr/libexec/java_home -v "$v" 2>/dev/null)" || return 1
  "$h/bin/java" -version 2>&1 | head -1 | grep -qE "\"(1\.)?$1[._\"]" && echo "$h"
}

for dir in "$ROOT"/versions/ch*/*/; do
  case="${dir#"$ROOT"/versions/}"; case="${case%/}"
  [ -z "$filter" ] || [[ "$case" == "$filter"* ]] || continue
  for ver in 8 11 17 21 25; do
    [ -f "$dir/expected.$ver" ] || continue
    home="$(home_of "$ver")" || { echo "건너뜀 $case (Java $ver 없음)"; skip=$((skip+1)); continue; }
    work="$(mktemp -d)"
    mkdir "$work/out"   # Java 8의 javac 는 -d 로 지정한 폴더가 없으면 오류를 낸다. 그래서 미리 만들어 둔다.
    find "$dir" -maxdepth 1 -type f ! -name cmd ! -name 'expected.*' -exec cp {} "$work/" \;
    out="$(cd "$work" && JAVA_HOME="$home" JAVA="$home/bin/java" JAVAC="$home/bin/javac" \
            LC_ALL=en_US.UTF-8 JAVA_TOOL_OPTIONS="-Duser.language=en -Duser.country=US" bash "$dir/cmd" 2>&1)"
    rm -rf "$work"
    ok=1
    while IFS= read -r line; do
      line="$(echo "$line" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')"
      [ -z "$line" ] && continue
      if ! grep -qF -- "$line" <<<"$out"; then
        ok=0
        echo "다름   $case (Java $ver): 출력에 없는 줄: $line"
      fi
    done < "$dir/expected.$ver"
    if [ "$ok" = 1 ]; then
      echo "같음   $case (Java $ver)"; pass=$((pass+1))
    else
      echo "--- 실제 출력"; echo "$out" | grep -v '^Picked up JAVA_TOOL_OPTIONS' | sed 's/^/    /'; fail=$((fail+1))
    fi
  done
done
echo "같음 $pass, 다름 $fail, 건너뜀 $skip"
[ "$fail" = 0 ]
