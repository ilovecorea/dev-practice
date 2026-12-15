#!/bin/bash
# 쿠키를 저장하며 같은 사용자로 요청을 6번 보낸다
docker exec cli bash -c 'rm -f /tmp/jar; for i in 1 2 3 4 5 6; do curl -s -b /tmp/jar -c /tmp/jar http://10.60.0.10/ | cut -d" " -f1-3; done; echo "--- 쿠키"; grep -v "^#" /tmp/jar | grep . | cut -f6,7'
