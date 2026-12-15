#!/bin/bash
# www.lab.internal 의 IP를 바꾼다. 사용법: ./switch-www.sh <IP>
# serial 은 지금 시각(초)으로 올리고, 파일을 제자리에서 고쳐야 컨테이너가 바뀐 내용을 본다
sed -e "s/2026121301/$(date +%s)/" -e "s/^www  IN A   10.70.0.11/www  IN A   $1/" db.lab.internal.v1 > db.new
cat db.new > db.lab.internal; rm db.new
echo "$(date +%T) www.lab.internal 을 $1 로 변경"
