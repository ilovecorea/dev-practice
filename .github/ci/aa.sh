#!/bin/bash
# aa 폴더: deposit-app 을 Gradle 과 Maven 으로 한 번씩 빌드해 두 설정이 모두 동작하는지 확인한다.
# 빌드는 테스트, PMD 검사, 산출물 검사 스크립트(aa/scripts)를 차례로 실행한다.
set -euo pipefail
cd deposit-app
./gradlew --no-daemon build
./mvnw -B verify
