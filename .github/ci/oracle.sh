#!/bin/bash
# oracle 폴더: 실습 파일이 빠짐없이 있는지 확인한다.
# 출력을 글과 비교하는 일은 Oracle 데이터베이스와 SQLcl이 필요하므로 verify.sh 로 로컬에서 한다.
set -euo pipefail
cp oracle_pwd.example oracle_pwd
docker compose config --quiet
rm -f oracle_pwd

missing=0
for dir in ch*/; do
  dir="${dir%/}"
  made=()
  while IFS= read -r line; do
    case "$line" in
      step*)
        set -- $line
        file="$3"; expected="$4"
        if [ ! -f "$dir/$file" ] && [ ! -f ch05/"$file" ] && [ ! -f ch06/"$file" ] \
           && ! printf '%s\n' "${made[@]:-}" | grep -qx "$file"; then
          echo "$dir: SQL 파일 없음 $file"; missing=1
        fi
        if [ "$expected" != "-" ] && [ ! -f "$dir/expected/$expected.txt" ]; then
          echo "$dir: 기대 출력 없음 $expected"; missing=1
        fi
        ;;
      *) made+=("$(printf '%s\n' "$line" | sed -E 's/.*> *([^ ]+\.sql) *$/\1/')") ;;
    esac
  done < "$dir/steps.txt"
done
[ "$missing" = 0 ] && echo "실습 파일 확인 완료"
exit "$missing"
