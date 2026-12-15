#!/bin/bash
# 환경 변수로 넘긴 값으로 WAS를 다시 만들고, Tomcat 기동이 끝날 때까지 기다린다
docker compose up -d --build --force-recreate was >/dev/null 2>&1
until docker logs pool-was 2>&1 | grep -q "Server startup in"; do sleep 1; done
docker logs pool-was 2>&1 | grep -oE "Dhttp\.[a-zA-Z]+=[0-9]+|Ddb\.[a-zA-Z]+=[0-9]+" | tr '\n' ' '; echo
