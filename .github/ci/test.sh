#!/bin/bash
# test 폴더: 단위, 통합, 업무 시나리오 테스트를 실행하고 커버리지 기준을 확인한다.
# 통합 테스트와 업무 시나리오 테스트는 Testcontainers 로 Oracle Database Free 를 띄운다.
# Gradle 과 Maven 으로 한 번씩 실행해 두 설정이 모두 동작하는지 확인한다.
set -euo pipefail
./gradlew --no-daemon test integrationTest scenarioTest coverageReport coverageCheck
./mvnw -B verify
