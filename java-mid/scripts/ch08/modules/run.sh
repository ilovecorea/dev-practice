#!/bin/bash
# 중급 8편 "module-info.java 작성" 절: 두 모듈을 한 번에 컴파일하고 shop.app 의 Main 을 실행한다.
#   --module-source-path  모듈별 소스 폴더가 있는 위치
#   -p (--module-path)    컴파일된 모듈이 있는 위치
#   -m 모듈/클래스         실행할 모듈과 메인 클래스
# ./run.sh jlink 로 실행하면 "jlink로 런타임 이미지 만들기" 절처럼 shop.app 을 넣은 런타임 이미지도 만든다.
set -e
cd "$(dirname "$0")"
rm -rf out shop-runtime
javac -d out --module-source-path src -m shop.app,shop.discount
java -p out -m shop.app/com.example.app.Main

if [ "${1:-}" = jlink ]; then
  # shop.app 이 requires 로 선언한 shop.discount 와 java.base 는 jlink 가 함께 넣는다.
  jlink --module-path out --add-modules shop.app \
        --launcher shop=shop.app/com.example.app.Main --output shop-runtime
  shop-runtime/bin/shop
fi
