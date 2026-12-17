#!/bin/bash
# 파이프로 읽은 줄 수와 합계를 변수에 모으기
cnt=0; sum=0
grep '^B00' trx.csv | while IFS=, read -r br amt; do
  cnt=$((cnt + 1)); sum=$((sum + amt))
  echo "루프 안: ${cnt}건 ${sum}원"
done
echo "1) 파이프: ${cnt}건 ${sum}원"

cnt=0; sum=0
while IFS=, read -r br amt; do
  cnt=$((cnt + 1)); sum=$((sum + amt))
done < <(grep '^B00' trx.csv)
echo "2) 프로세스 치환: ${cnt}건 ${sum}원"

shopt -s lastpipe
cnt=0; sum=0
grep '^B00' trx.csv | while IFS=, read -r br amt; do
  cnt=$((cnt + 1)); sum=$((sum + amt))
done
echo "3) lastpipe: ${cnt}건 ${sum}원"
