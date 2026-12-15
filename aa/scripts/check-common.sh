#!/bin/bash
# 공통 모듈 설계서 2절(인터페이스 명세)의 메서드가 컴파일한 클래스에 모두 있는지 대조한다.
# 클래스나 메서드가 없으면 종료 코드 1을 돌려준다. 먼저 deposit-app 을 컴파일해야 한다.
cd "$(dirname "$0")/.." || exit 2
doc=docs/02-design/common-module.md
classes=${CLASSES:-deposit-app/build/classes/java/main}  # Maven 으로 빌드했으면 CLASSES=deposit-app/target/classes
pkg=com.example.deposit.common
[ -d "$classes" ] || { echo "컴파일한 클래스가 없음: $classes"; exit 2; }

# javap 출력에서 제어자(public, abstract 등)와 패키지 이름을 지워 "String next()" 꼴로 바꾼다.
normalize() {
  sed -E 's/^ +//; s/;$//; s/(public|protected|abstract|static|final|synchronized|default|native) //g; s/([a-z][a-z0-9_]*\.)+([A-Z])/\2/g'
}

total=0; fail=0
while IFS='|' read -r _ id cls method _; do
  id=$(echo "$id" | tr -d ' ')
  cls=$(echo "$cls" | tr -d ' `')
  method=$(echo "$method" | sed -E 's/^ *`//; s/` *$//')
  total=$((total + 1))
  if ! sig=$(javap -public -cp "$classes" "$pkg.$cls" 2>/dev/null); then
    echo "$id  $cls  $method  실패: 클래스 없음"; fail=$((fail + 1)); continue
  fi
  if echo "$sig" | grep '(' | normalize | grep -qxF "$method"; then
    echo "$id  $cls  $method  통과"
  else
    echo "$id  $cls  $method  실패: 메서드 없음"; fail=$((fail + 1))
  fi
done < <(awk '/^## 2\./ { f = 1; next } /^## / { f = 0 } f && /^\| CM-[0-9]+ /' "$doc")

echo "인터페이스 ${total}건, 실패 ${fail}건"
[ "$fail" -eq 0 ]
