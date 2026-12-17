#!/bin/bash
# 클래스 로더 예제를 JDK 8로 컴파일하고 실행한다. ch10/loader 폴더에서 실행한다.
J8=${J8:-$(/usr/libexec/java_home -v 1.8 --failfast)}
set -e
rm -rf out && mkdir -p out/main out/counter out/lib-v1 out/lib-v2 out/app

echo "== 1. 클래스 로더 계층"
"$J8/bin/javac" -encoding UTF-8 -d out/main LoaderChain.java
"$J8/bin/java" -cp out/main LoaderChain

echo "== 2. 같은 클래스를 두 로더로 읽기"
"$J8/bin/javac" -encoding UTF-8 -d out/counter counter/Counter.java
"$J8/bin/javac" -encoding UTF-8 -cp out/counter -d out/main TwoLoaders.java
"$J8/bin/java" -cp out/main:out/counter TwoLoaders out/counter || true

echo "== 3. 버전이 다른 라이브러리 두 개"
"$J8/bin/javac" -encoding UTF-8 -d out/lib-v1 lib-v1/com/example/lib/Fee.java
"$J8/bin/javac" -encoding UTF-8 -d out/lib-v2 lib-v2/com/example/lib/Fee.java
"$J8/bin/jar" cf out/fee-1.0.jar -C out/lib-v1 .
"$J8/bin/jar" cf out/fee-2.0.jar -C out/lib-v2 .
"$J8/bin/javac" -encoding UTF-8 -cp out/fee-2.0.jar -d out/app app/FeeApp.java
"$J8/bin/java" -cp out/app:out/fee-2.0.jar:out/fee-1.0.jar FeeApp
"$J8/bin/java" -cp out/app:out/fee-1.0.jar:out/fee-2.0.jar FeeApp || true
"$J8/bin/java" -verbose:class \
    -cp out/app:out/fee-1.0.jar:out/fee-2.0.jar FeeApp 2>&1 \
    | grep -E "Loaded (FeeApp|com\.example)" || true
