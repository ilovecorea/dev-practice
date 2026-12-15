#!/bin/bash
# 복제 계정과 접속 허용, 실습용 거래 테이블을 만든다
set -e
psql -v ON_ERROR_STOP=1 -U postgres <<'SQL'
CREATE ROLE repl WITH REPLICATION LOGIN PASSWORD 'lab-only';
CREATE TABLE tx (id bigserial PRIMARY KEY, amount int NOT NULL, created_at timestamptz NOT NULL DEFAULT now());
SQL
echo "host replication repl 10.100.0.0/24 scram-sha-256" >> "$PGDATA/pg_hba.conf"
