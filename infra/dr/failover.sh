#!/bin/bash
# 재해복구센터 DB를 주 DB로 전환(promote)하고, 시작과 완료 시각을 출력한다
now(){ docker exec dr-cli date +%T.%3N; }
echo "$(now) 전환 시작"
docker exec dr-dr psql -U postgres -Atc "select pg_promote(wait => true, wait_seconds => 60)"
echo "$(now) 전환 완료"
