#!/bin/bash
# oracle-adv 폴더: Compose 설정을 확인하고, 12편 JDBC 예제를 Gradle과 Maven으로 빌드한다.
# SQL 실습은 Oracle 데이터베이스가 필요하므로 글의 명령으로 로컬에서 실행한다.
set -euo pipefail
cp oracle_pwd.example oracle_pwd
docker compose config --quiet
rm -f oracle_pwd
cd jdbc
./gradlew --no-daemon build
./mvnw -B verify
