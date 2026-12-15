#!/bin/bash
# infra 폴더: Compose 파일 문법, 셸 스크립트 문법, Java 코드 컴파일을 확인한다.
# 실습은 장애를 일부러 내는 구성이라 CI에서 띄우지 않는다.
set -euo pipefail

cp -n oracle_pwd.txt.example oracle_pwd.txt

for f in $(find . -name compose.yaml | sort); do
  echo "compose: $f"
  (cd "$(dirname "$f")" && docker compose config --quiet)
done

for f in $(find . -name '*.sh' | sort); do
  bash -n "$f"
done

out="$(mktemp -d)"
for f in $(find . -name '*.java' -not -path '*/src/*' | sort); do
  echo "javac: $f"
  javac -d "$out" "$f"
done
rm -rf "$out"

# 11편의 예제 앱은 Maven 프로젝트다. 인터넷망에서처럼 Maven Central에서 받아 테스트한다.
for d in $(find . -name pom.xml -exec dirname {} \; | sort); do
  echo "mvn: $d"
  (cd "$d" && mvn -B -q verify)
done
