#!/bin/bash
# 사용: ./trace.sh <요청 ID>
# 요청 ID 하나를 L4(lb), 웹 서버(web), WAS(was1, was2), DB(db)의 기록에서 찾아 보여 준다.
rid="$1"
echo "[lb]";   docker compose logs --no-log-prefix lb  | grep "$rid"
echo "[web]";  docker compose logs --no-log-prefix web | grep "$rid"
for w in was1 was2; do
  echo "[$w]"; docker compose exec "$w" grep "$rid" logs/access.log
done
echo "[db]"
docker compose exec -T db sqlplus -s infra/infra123@//localhost:1521/FREEPDB1 <<SQL
set heading off feedback off
select was || ' ' || to_char(req_at, 'HH24:MI:SS.FF3') from req_log where rid = '$rid';
SQL
