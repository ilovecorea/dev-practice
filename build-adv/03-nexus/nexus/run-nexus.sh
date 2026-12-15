#!/usr/bin/env bash
# Nexus Repository Community Edition 컨테이너를 실행한다(글의 "컨테이너 실행" 절).
#   -p 8081:8081               웹 화면과 저장소 주소를 8081번 포트로 연다.
#   -v nexus-data:/nexus-data  저장소 파일과 설정을 nexus-data 볼륨에 저장한다.
#                              컨테이너를 지워도 볼륨의 데이터는 남는다.
# 글은 2026년 12월 12일에 받은 이미지(3.99.2-01)로 실습했다.
set -euo pipefail

docker run -d --name nexus -p 8081:8081 \
  -v nexus-data:/nexus-data \
  sonatype/nexus3:latest

# 시작 로그에 "Started Sonatype Nexus COMMUNITY" 가 나오고
# 상태 API가 200을 돌려주면 요청을 받을 수 있다. 처음 시작에는 몇 분 걸린다.
echo "Nexus 시작을 기다린다..."
until [ "$(curl -s -o /dev/null -w '%{http_code}' http://localhost:8081/service/rest/v1/status)" = "200" ]; do
  sleep 5
done
docker logs nexus 2>&1 | grep 'Started Sonatype'
