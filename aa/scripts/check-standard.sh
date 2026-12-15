#!/bin/bash
# 개발 표준 가이드(docs/02-design/dev-standard.md)의 금지 규칙을 소스에서 찾는다.
# 하나라도 찾으면 종료 코드 1을 돌려준다.
cd "$(dirname "$0")/.." || exit 2
src=deposit-app/src/main/java
bad=0
check() {  # check <규칙 번호> <설명> <정규식>
  found=$(grep -rnE "$3" "$src" | grep -v "Masking\.")
  if [ -n "$found" ]; then
    echo "$1 $2"; echo "$found" | sed "s#^$src/#  #"; bad=$((bad + 1))
  fi
}
check LOG-01 "표준 출력 사용" 'System\.(out|err)\.'
check LOG-02 "스택 트레이스 직접 출력" 'printStackTrace\('
check EXC-02 "광범위한 예외 잡기" 'catch \((Exception|Throwable|RuntimeException) '
check LOG-04 "계좌번호를 가리지 않고 로그에 남김" 'log\.(trace|debug|info|warn|error)\(.*accountNo'
echo "위반 규칙 ${bad}개"
[ "$bad" -eq 0 ]
