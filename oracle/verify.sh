#!/usr/bin/env bash
# 편마다 steps.txt 순서대로 SQL을 실행하고, 출력이 글에 실린 출력(expected/)과 같은지 비교한다.
# 사용법: ./verify.sh            3편부터 11편까지 차례로 실행(새 데이터베이스에서 시작)
#         ./verify.sh 05 06      지정한 편만 실행
# 접속 포트는 ORACLE_PORT(기본 1522)로 바꾼다. 3편은 새 데이터베이스에서 시작해야 글과 같은 결과가 나온다.
set -u
HERE=$(cd "$(dirname "$0")" && pwd)
PORT=${ORACLE_PORT:-1522}
CHAPTERS=("$@")
[ ${#CHAPTERS[@]} -eq 0 ] && CHAPTERS=(03 04 05 06 07 08 09 10 11)

run() { echo exit | sqlcl -S "$1@//localhost:$PORT/ORCLPDB1" @"$2"; }

# 글에 실을 때와 같은 규칙으로 출력을 정리한다.
# 글자 색 코드와 줄 끝 공백을 지우고, 실행 위치가 들어간 줄(파일 @ …)과 오류 도움말 링크 줄을 빼고,
# 접속 포트를 1522로 맞춘 뒤 빈 줄을 하나로 줄인다.
normalize() {
  sed -e $'s/\x1b\[[0-9;]*m//g' -e 's/[[:space:]]*$//' -e "s#localhost:$PORT/#localhost:1522/#" \
    | grep -v '파일 @' | grep -v '^Help: https://docs.oracle.com/error-help' | grep -v '^https://docs.oracle.com/error-help' | awk '
    NF==0 { blank=1; next }
    { if (started && blank) print ""; print; started=1; blank=0 }'
}

# 글에 실린 출력은 일부만 옮긴 곳이 있다(같은 결과 생략, ... 표시).
# 그래서 글에 실린 줄이 실제 출력에 같은 순서로 모두 나오는지 확인한다.
contains_in_order() {
  awk 'NR==FNR { if (NF && $0 != "..." && $0 != "…") want[++n]=$0; next }
       NF { if (i < n && $0 == want[i+1]) i++ }
       END { if (i < n) { print "  글에는 있지만 실행 결과에 없는 줄: " want[i+1]; exit 1 } }' "$1" "$2"
}

same=0; diffcnt=0; varies=0; only26=0
for ch in "${CHAPTERS[@]}"; do
  dir="$HERE/ch$ch"
  [ -f "$dir/steps.txt" ] || { echo "ch$ch: steps.txt 없음"; continue; }
  work=$(mktemp -d)
  cp "$dir"/*.sql "$work"/
  # 앞 편에서 만든 파일(5편 seed.sql, 6편 newcust.sql)을 함께 쓴다.
  for f in "$HERE"/ch05/seed.sql "$HERE"/ch06/newcust.sql; do
    [ -f "$work/$(basename "$f")" ] || cp "$f" "$work"/
  done
  pushd "$work" > /dev/null || exit 1
  : > acc.txt
  while IFS= read -r line; do
    case "$line" in
      step*)
        set -- $line
        if grep -q "^ch$ch $4 " "$HERE/only26ai.txt"; then
          echo "ch$ch $4 26ai 전용(실행 안 함)"; only26=$((only26+1)); continue
        fi
        run "$2" "$3" 2>&1 | normalize >> acc.txt
        [ "$1" = "step+" ] && continue
        if grep -q "^ch$ch $4 " "$HERE/varies.txt"; then
          echo "ch$ch $4 실행마다 바뀜(비교 생략)"; varies=$((varies+1))
        elif [ "$4" != "-" ]; then
          normalize < "$dir/expected/$4.txt" > want.txt
          if msg=$(contains_in_order want.txt acc.txt); then
            echo "ch$ch $4 같음"; same=$((same+1))
          else
            echo "ch$ch $4 다름"; echo "$msg"; diffcnt=$((diffcnt+1))
          fi
        fi
        : > acc.txt
        ;;
      *) eval "$line" ;;
    esac
  done < "$dir/steps.txt"
  popd > /dev/null
  rm -rf "$work"
done
echo "같음 $same건, 다름 $diffcnt건, 비교 생략 $varies건, 26ai 전용 $only26건"
