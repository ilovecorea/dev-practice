#!/bin/bash
# 실습 라이브러리 5개와 BOM 2개를 빌드해 이 폴더의 실습용 로컬 저장소(repo/)에 설치한다.
# .mvn/maven.config 에 -Dmaven.repo.local=${session.rootDirectory}/repo 를 적어 두었으므로
# ~/.m2/repository 가 아니라 repo/ 에 설치되고, 다른 실습의 demo 라이브러리와 섞이지 않는다.
# 라이브러리는 5편과 같은 내용이다. Gradle 프로젝트도 같은 repo/ 를 Maven 저장소로 읽는다.
set -euo pipefail
cd "$(dirname "$0")"
for lib in util-1.0 util-2.0 lib-near lib-deep lib-mid demo-bom old-bom; do
  ./mvnw -B -q -f "libs/$lib/pom.xml" install
  echo "설치: libs/$lib"
done
