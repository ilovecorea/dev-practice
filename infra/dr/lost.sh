#!/bin/bash
# 커밋 응답을 받은 거래 가운데 재해복구센터 DB에 없는 거래를 센다.
# writer.py 가 남긴 /tmp/committed.txt 의 거래 번호를 재해복구센터 DB의 tx 테이블과 비교한다.
# 대기(standby) 상태의 DB에는 임시 테이블을 만들 수 없으므로, 번호 목록을 배열로 넘긴다.
docker exec dr-cli sh -c 'psql -h 10.100.0.42 -U postgres -Atq -v ids="$(tr "\n" , < /tmp/committed.txt)" <<"SQL"
SELECT format($$커밋 응답 %s건, 재해복구센터에 없는 거래 %s건$$, count(*), count(*) FILTER (WHERE tx.id IS NULL))
  FROM unnest(string_to_array(:'"'"'ids'"'"', $$,$$)::bigint[]) AS acked(id) LEFT JOIN tx USING (id);
SQL'
