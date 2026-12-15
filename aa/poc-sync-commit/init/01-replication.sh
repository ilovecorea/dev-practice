#!/bin/sh
# 대기 DB가 복제 연결을 할 수 있게 허용하고, 측정용 테이블을 만든다.
set -e
echo "host replication all all trust" >> "$PGDATA/pg_hba.conf"
psql -v ON_ERROR_STOP=1 -U postgres <<'SQL'
CREATE TABLE account (id int PRIMARY KEY, balance bigint NOT NULL);
INSERT INTO account SELECT g, 1000000 FROM generate_series(1, 1000) g;
CREATE TABLE txn_log (id bigserial PRIMARY KEY, account_id int NOT NULL, amount bigint NOT NULL,
                      created_at timestamptz NOT NULL DEFAULT now());
SQL
