#!/usr/bin/env bash
# 로그 디렉터리를 처음 포맷할 때 admin 사용자의 SCRAM 정보를 함께 넣는다.
set -e
BIN=/opt/kafka/bin
CONF=/practice/server.properties
if [ ! -f /var/lib/kafka/data/meta.properties ]; then
  $BIN/kafka-storage.sh format --cluster-id 4L6g3nShT-eMCtK--X86sw --config $CONF \
    --add-scram "SCRAM-SHA-256=[name=admin,password=$ADMIN_PASSWORD]"
fi
exec $BIN/kafka-server-start.sh $CONF
