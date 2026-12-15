#!/bin/bash
# docker-adv 폴더: 편별 Dockerfile 을 모두 빌드하고, 짧게 실행해 결과를 확인한다.
# 1편과 4편은 파일이 없고, --privileged 컨테이너 안의 실습과 레지스트리·cosign 실습은 넣지 않는다.
set -euo pipefail

cleanup() { docker rm -f ci-adv-05-web ci-adv-08-health >/dev/null 2>&1 || true; }
trap cleanup EXIT

fail() { echo "$1" >&2; exit 1; }

# 2편: cgroup 실습 이미지
docker build -q -t ci-adv-02-stress:1 ch02/adv02-cgroup
docker run --rm ci-adv-02-stress:1 stress-ng --version
docker run --rm ci-adv-02-stress:1 test -x /usr/local/bin/cpu-use

# 3편: 레이어 확인용 이미지 두 개
docker build -q -t ci-adv-03-app:1 ch03/adv03-app
docker build -q -f ch03/adv03-app/Dockerfile.other -t ci-adv-03-other:1 ch03/adv03-app
[ "$(docker run --rm ci-adv-03-app:1 cat /app/version.txt)" = "version 1" ] || fail "3편 version.txt 가 다릅니다."

# 5편: 명령 순서와 캐시 마운트가 다른 Dockerfile 세 개, 앱 응답
docker build -q -f ch05/buildkit/Dockerfile.slow -t ci-adv-05-slow ch05/buildkit
docker build -q -t ci-adv-05-app ch05/buildkit
docker build -q -f ch05/buildkit/Dockerfile.cache -t ci-adv-05-cache ch05/buildkit
docker run -d --name ci-adv-05-web -p 18005:8000 ci-adv-05-app >/dev/null
ok=0
for i in $(seq 1 20); do
  if curl -fs -m 2 localhost:18005/ | grep -Eq '^hello from (x86_64|aarch64)$'; then ok=1; break; fi
  sleep 1
done
[ "$ok" = 1 ] || fail "5편 앱의 응답을 받지 못했습니다."

# 6편: USER, setuid, no-new-privileges, seccomp 프로필
docker build -q -t ci-adv-06-app:1 ch06/app
docker build -q -t ci-adv-06-tools:1 ch06/tools
docker run --rm ci-adv-06-app:1 id | grep -q '^uid=10001(app)' || fail "6편 USER 가 다릅니다."
docker run --rm --user 1000:1000 ci-adv-06-tools:1 suid-id | grep -q 'euid=0(root)' || fail "6편 setuid 가 동작하지 않습니다."
if docker run --rm --user 1000:1000 --security-opt no-new-privileges ci-adv-06-tools:1 suid-id | grep -q 'euid=0'; then
  fail "6편 no-new-privileges 가 동작하지 않습니다."
fi
docker run --rm --security-opt seccomp=ch06/tools/no-chmod.json ubuntu:24.04 \
  sh -c 'touch /tmp/a; if chmod 600 /tmp/a; then exit 1; fi' || fail "6편 seccomp 프로필이 chmod 를 막지 않았습니다."

# 7편: 패키지 업데이트 이미지, 서명 실습용 이미지 두 개
docker build -q -t ci-adv-07-py:upgraded ch07/adv07/upgrade
docker build -q -t ci-adv-07-app:v1 ch07/adv07/app
docker build -q -t ci-adv-07-app:v2 ch07/adv07/app2
[ "$(docker run --rm ci-adv-07-app:v1)" = "hello v1" ] || fail "7편 app 출력이 다릅니다."
[ "$(docker run --rm ci-adv-07-app:v2)" = "hello v2" ] || fail "7편 app2 출력이 다릅니다."

# 8편: HEALTHCHECK 가 healthy 가 되는지
docker build -q -t ci-adv-08-health:1 ch08/adv08-health
docker run -d --name ci-adv-08-health ci-adv-08-health:1 >/dev/null
s=starting
for i in $(seq 1 30); do
  s=$(docker inspect -f '{{.State.Health.Status}}' ci-adv-08-health)
  [ "$s" = healthy ] && break
  sleep 1
done
[ "$s" = healthy ] || fail "8편 HEALTHCHECK 상태가 $s 입니다."
echo "모든 확인을 통과했습니다."
