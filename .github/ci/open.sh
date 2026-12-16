#!/bin/bash
# open 폴더: Compose 파일 문법, 셸 스크립트 문법, Java 이행 프로그램 컴파일을 확인한다.
# SQL 실행 결과는 Oracle 데이터베이스가 필요하므로 글의 명령 요약 표대로 로컬에서 확인한다.
set -euo pipefail

cp -n oracle_pwd.txt.example oracle_pwd.txt
docker compose config --quiet
rm -f oracle_pwd.txt

for f in $(find . -name '*.sh' | sort); do
  bash -n "$f"
done

out="$(mktemp -d)"
javac -d "$out" java/TrxMigrate.java
rm -rf "$out"

ls db/*.sql > /dev/null
echo "open 확인 완료"
