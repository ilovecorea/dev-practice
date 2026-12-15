#!/bin/bash
# Maven 빌드와 Gradle 빌드의 결과물(JAR, WAR)을 비교한다. 두 프로젝트를 먼저 빌드해 둔 뒤 실행한다.
#   bash compare.sh shop shop-gradle
# 비교하는 것: 파일 목록, 클래스 파일 버전, 매니페스트, app.properties 내용, 파일 시각, 테스트 결과 수
# 파일 목록에서 Maven 만 넣는 META-INF/maven 아래 항목을 뺀 나머지가 다르면 0이 아닌 값으로 끝난다.
set -euo pipefail

MVN_DIR=${1:?Maven 프로젝트 폴더}
GRADLE_DIR=${2:?Gradle 프로젝트 폴더}
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
status=0

# 압축 파일 안의 파일 이름을 정렬해 출력한다. unzip -l 의 머리글 3줄과 빈 줄을 뺀다.
list() { unzip -l "$1" | awk 'NR>3{print $4}' | grep -v '^$' | LC_ALL=C sort; }

# 비교할 결과물 쌍: 이름, Maven 결과물, Gradle 결과물, 클래스 파일 하나
pairs=(
  "shop-core.jar|$MVN_DIR/shop-core/target/shop-core-1.0.0.jar|$GRADLE_DIR/shop-core/build/libs/shop-core-1.0.0.jar|com/example/shop/core/PriceFormatter.class"
  "shop-web.war|$MVN_DIR/shop-web/target/shop-web-1.0.0.war|$GRADLE_DIR/shop-web/build/libs/shop-web-1.0.0.war|WEB-INF/classes/com/example/shop/web/PriceServlet.class"
)

for p in "${pairs[@]}"; do
  IFS='|' read -r name m g cls <<< "$p"
  echo "=== $name"
  list "$m" > "$TMP/maven.txt"
  list "$g" > "$TMP/gradle.txt"
  echo "--- 파일 목록 차이(diff maven gradle)"
  diff "$TMP/maven.txt" "$TMP/gradle.txt" || true
  # META-INF/maven 아래 항목을 빼고 다시 비교한다. 이 차이는 Maven 의 JAR, WAR 플러그인만 넣는 파일이다.
  if ! diff <(grep -v '^META-INF/maven' "$TMP/maven.txt") "$TMP/gradle.txt" > /dev/null; then
    echo "META-INF/maven 밖의 파일 목록이 다르다"
    status=1
  fi
  echo "--- 클래스 파일 머리(매직 넘버와 주 버전, 00000041 은 65 = Java 21)"
  echo "maven : $(unzip -p "$m" "$cls" | head -c 8 | od -An -tx1 | tr -d " \n")"
  echo "gradle: $(unzip -p "$g" "$cls" | head -c 8 | od -An -tx1 | tr -d " \n")"
  echo "--- 매니페스트(maven)"
  unzip -p "$m" META-INF/MANIFEST.MF | tr -d '\r'
  echo "--- 매니페스트(gradle)"
  unzip -p "$g" META-INF/MANIFEST.MF | tr -d '\r'
  echo "--- 파일 시각(첫 항목)"
  echo "maven : $(unzip -l "$m" | awk 'NR==4{print $2, $3}')"
  echo "gradle: $(unzip -l "$g" | awk 'NR==4{print $2, $3}')"
done

echo "=== app.properties(shop-core.jar)"
echo "--- maven"
unzip -p "$MVN_DIR/shop-core/target/shop-core-1.0.0.jar" app.properties
echo "--- gradle"
unzip -p "$GRADLE_DIR/shop-core/build/libs/shop-core-1.0.0.jar" app.properties
if ! diff <(unzip -p "$MVN_DIR/shop-core/target/shop-core-1.0.0.jar" app.properties) \
          <(unzip -p "$GRADLE_DIR/shop-core/build/libs/shop-core-1.0.0.jar" app.properties) > /dev/null; then
  echo "app.properties 내용이 다르다"
  status=1
fi

echo "=== 실행한 테스트 수(shop-core)"
# JUnit 결과 파일(XML)의 testcase 수를 센다. 테스트를 건너뛴 빌드면 0이다.
count_tests() { cat "$1"/*.xml 2>/dev/null | grep -o '<testcase ' | wc -l | tr -d ' '; }
mt=$(count_tests "$MVN_DIR/shop-core/target/surefire-reports")
gt=$(count_tests "$GRADLE_DIR/shop-core/build/test-results/test")
echo "maven : $mt"
echo "gradle: $gt"
[ "$mt" = "$gt" ] || { echo "테스트 수가 다르다"; status=1; }

exit $status
