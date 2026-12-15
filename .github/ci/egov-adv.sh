#!/bin/bash
# egov-adv 폴더: 업그레이드 예제 두 개와 board-app 을 따로 빌드한다.
# 업그레이드 예제 두 개는 WAR 이름이 같아 한 번에 묶어 빌드하지 않는다.
# kind 배포, Nexus, ReDoS 비교는 Docker 나 외부 저장소가 필요하므로 글의 명령으로 로컬에서 실행한다.
set -euo pipefail
./mvnw -B -f upgrade/board-4.3.2/pom.xml verify
./mvnw -B -f upgrade/board-5.1.0/pom.xml verify
./mvnw -B -f board-app/pom.xml verify
for f in nexus/*.sh redos/run.sh kind/post.sh; do bash -n "$f"; done
