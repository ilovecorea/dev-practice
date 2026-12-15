#!/bin/bash
# 사용: tools/trace-tx.sh [소스 폴더]
# 거래 코드 매핑 파일에서 출발해 거래 코드, 빈 이름, 클래스, SQL ID, 테이블을 한 줄씩 출력한다.
SRC="${1:-src/main}"
MAP="$SRC/resources/config/tx-mapping.properties"

printf '%s\t%s\t%s\t%s\t%s\n' TX_CODE BEAN CLASS SQL_ID TABLES
grep -v '^#' "$MAP" | grep '=' | while IFS='=' read -r code bean; do
  # 1. 빈 이름이 적힌 클래스 파일을 찾는다
  file=$(grep -rlE "@(Service|Component|Repository)\(\"$bean\"\)" "$SRC/java")
  cls=$(basename "$file" .java)
  # 2. 그 클래스가 부르는 SQL ID를 찾는다
  ids=$(grep -oE 'commonDao\.(select|update|insert|delete)\("[A-Za-z0-9_.]+"' "$file" | grep -oE '"[^"]+"' | tr -d '"')
  for id in $ids; do
    ns=${id%%.*}; stmt=${id#*.}
    # 3. 네임스페이스가 같은 SQL 맵에서 SQL ID의 본문을 꺼내 테이블 이름을 찾는다
    xml=$(grep -rl "namespace=\"$ns\"" "$SRC/resources/sqlmap")
    tables=$(awk -v id="$stmt" '$0 ~ "id=\""id"\"" {on=1} on {print} on && /<\/(select|update|insert|delete)>/ {exit}' "$xml" \
      | grep -oiE '(from|join|update|into)[[:space:]]+[a-z_][a-z0-9_]*([[:space:]]+[a-z][a-z0-9_]*)?(,[[:space:]]*[a-z_][a-z0-9_]*)*' \
      | grep -oiE '[a-z_]+_[a-z0-9_]+' | sort -u | tr '\n' ' ')
    printf '%s\t%s\t%s\t%s\t%s\n' "$code" "$bean" "$cls" "$id" "${tables% }"
  done
done
