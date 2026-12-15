#!/bin/bash
# 재해복구센터 DB: 데이터 폴더가 비어 있으면 주 센터 DB를 복사해 대기 모드로 시작한다
set -e
export PGDATA=/var/lib/postgresql/18/docker
if [ ! -s "$PGDATA/PG_VERSION" ]; then
  until pg_isready -h 10.100.0.41 -q; do sleep 1; done
  sleep 2
  mkdir -p "$PGDATA" && chown postgres "$PGDATA" && chmod 700 "$PGDATA"
  gosu postgres env PGPASSWORD=lab-only pg_basebackup -d "host=10.100.0.41 user=repl application_name=dr" -D "$PGDATA" \
      -R -X stream -C -S dr_slot
fi
exec gosu postgres postgres -D "$PGDATA" -c cluster_name=dr
