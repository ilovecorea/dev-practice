#!/bin/sh
# 사용법: sh post.sh <주소> <제목>
B=$1
curl -s -c /tmp/cj.txt -b /tmp/cj.txt $B/egovBoardList.do > /tmp/list.html
TOKEN=$(grep -oE 'name="_csrf" (content|value)="[^"]+"' /tmp/list.html | head -1 | sed 's/.*"\([^"]*\)"$/\1/')
curl -s -c /tmp/cj.txt -b /tmp/cj.txt -o /dev/null -w "%{http_code}\n" \
  -X POST $B/addBoard.do \
  --data-urlencode "_csrf=$TOKEN" --data-urlencode "title=$2" \
  --data-urlencode "content=쿠버네티스" --data-urlencode "writer=홍길동"
