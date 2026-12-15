#!/bin/bash
# 세션을 만든 뒤, 그 사용자의 요청을 처리하던 WAS의 프로세스를 종료하고 다시 요청한다
docker exec cli bash -c 'rm -f /tmp/jar; for i in 1 2 3; do curl -s -b /tmp/jar -c /tmp/jar http://10.60.0.10/ | cut -d" " -f1-3; done'
S=$(docker exec cli sh -c 'grep SERVERID /tmp/jar | cut -f7')
W=was${S#w}; docker exec $W pkill -f app.py; echo "== $W 프로세스 종료"
docker exec cli bash -c 'for i in 1 2 3; do curl -s -b /tmp/jar -c /tmp/jar -o /tmp/b -w "%{http_code} %{time_total}s " http://10.60.0.10/; cut -d" " -f1-3 /tmp/b; done; grep -v "^#" /tmp/jar | grep . | cut -f6,7'
