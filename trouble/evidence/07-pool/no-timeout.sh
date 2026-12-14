#!/bin/sh
# 7편 실측: 타임아웃을 설정하지 않은 RestClient가 대외 기관 응답을 얼마나 기다리는지 확인한다.
docker compose up -d --force-recreate app >/dev/null 2>&1
until curl -sf localhost:8090/actuator/health >/dev/null; do sleep 1; done
curl -s 'localhost:9090/delay?ms=70000' >/dev/null
curl -s -m 100 -o /dev/null -w "quote %{http_code} %{time_total}\n" localhost:8090/api/quotes/1
curl -s 'localhost:9090/delay?ms=50' >/dev/null
