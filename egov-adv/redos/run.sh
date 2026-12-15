#!/bin/bash
# 3편: 같은 코드를 원본 spring-core 5.3.39 와 표준프레임워크센터가 보안 수정을 백포팅한 5.3.39-egov.2 로 한 번씩 실행한다.
# JDK 11 이상이 필요하다(소스 파일 하나를 컴파일 없이 실행). 실습은 JDK 17로 했다.
# JAR 는 이 폴더의 lib/ 에 내려받는다.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p lib
CENTRAL=https://repo1.maven.org/maven2/org/springframework
EGOV=https://maven.egovframe.go.kr/maven/org/springframework
# 표준프레임워크 저장소는 curl 의 기본 User-Agent 요청을 거부하므로 Maven 과 같은 값을 보낸다
UA="Apache-Maven/3.10.2"
get() { [ -s "lib/$2" ] || curl -sfL -A "$UA" -o "lib/$2" "$1/$2"; }
get $CENTRAL/spring-core/5.3.39 spring-core-5.3.39.jar
get $EGOV/spring-core/5.3.39-egov.2 spring-core-5.3.39-egov.2.jar
get $EGOV/spring-jcl/5.3.39-egov.2 spring-jcl-5.3.39-egov.2.jar
JCL=lib/spring-jcl-5.3.39-egov.2.jar
java -cp lib/spring-core-5.3.39.jar:$JCL Redos.java
java -cp lib/spring-core-5.3.39-egov.2.jar:$JCL Redos.java
