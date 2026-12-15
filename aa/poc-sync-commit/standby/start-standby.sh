#!/bin/sh
# 주 DB를 통째로 복사(pg_basebackup)한 뒤, 이름 standby1로 동기 복제에 참여한다.
set -e
export PGDATA=/var/lib/postgresql/data
until pg_isready -h primary -U postgres -q; do sleep 1; done
if [ ! -s "$PGDATA/PG_VERSION" ]; then
  pg_basebackup -h primary -U postgres -D "$PGDATA" -R -X stream \
    -d "host=primary user=postgres application_name=standby1"
  chmod 700 "$PGDATA"
fi
exec postgres -D "$PGDATA"
