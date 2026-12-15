# 거래를 넣는 클라이언트: Python + psycopg, 확인용 psql
FROM python:3.13-slim
RUN pip install --no-cache-dir "psycopg[binary]==3.2.*" && apt-get update && apt-get install -y --no-install-recommends postgresql-client iproute2 && rm -rf /var/lib/apt/lists/*
COPY writer.py /writer.py
