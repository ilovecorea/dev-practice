#!/bin/bash
# 사용: tools/extract-rules.sh [Java 소스 폴더]
# 업무 규칙 후보(오류 코드, 코드값 비교, 숫자)를 종류, 값, 위치, 코드 줄로 출력한다.
SRC="${1:-src/main/java}"

printf '%s\t%s\t%s\t%s\n' KIND VALUE LOCATION LINE
# 주석 줄을 뺀 소스 줄을 "파일:줄번호:내용" 꼴로 모은다
grep -rnE '.' "$SRC" --include='*.java' | grep -vE '^[^:]+:[0-9]+:[[:space:]]*(//|/?\*|import |package )' |
while IFS= read -r row; do
  loc=$(echo "$row" | cut -d: -f1,2 | sed 's#.*/##')
  code=$(echo "$row" | cut -d: -f3- | sed -E 's/^[[:space:]]+//; s/[[:space:]]+/ /g')
  # 1. 오류 코드: 영문 한 글자와 숫자 네 자리를 따옴표로 감싼 값
  for v in $(echo "$code" | grep -oE '"[A-Z][0-9]{4}"'); do
    printf 'ERROR\t%s\t%s\t%s\n' "$v" "$loc" "$code"; done
  # 2. 코드값 비교: 짧은 문자열 상수와 equals 비교
  for v in $(echo "$code" | grep -oE '"[0-9A-Z]{1,3}"\.equals'); do
    printf 'CODE\t%s\t%s\t%s\n' "${v%.equals}" "$loc" "$code"; done
  # 3. 숫자: 소수, 세 자리 이상 정수, 비교 연산자 뒤의 숫자
  for v in $(echo "$code" | grep -oE '(^|[^A-Za-z_0-9."])([0-9]+\.[0-9]+|[0-9]{3,})|[<>]=? ?[0-9]+' | grep -oE '[0-9]+(\.[0-9]+)?'); do
    printf 'NUMBER\t%s\t%s\t%s\n' "$v" "$loc" "$code"; done
done
