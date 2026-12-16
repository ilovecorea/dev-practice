#!/bin/bash
# gitops 폴더: YAML 문법, kustomize 결과, 셸 스크립트 문법, 예제 앱 hello-app의 빌드와 테스트를 확인한다.
# 실습은 kind 클러스터 두 개와 Harbor, Gitea, ArgoCD를 띄워야 하므로 CI에서 띄우지 않는다.
set -euo pipefail

n=0
for f in $(find . -name '*.yaml' | sort); do
  ruby -ryaml -e 'YAML.load_stream(File.read(ARGV[0]))' "$f" || { echo "yaml 오류: $f" >&2; exit 1; }
  n=$((n + 1))
done
echo "yaml 파일 ${n}개 확인"

# 개발 환경 overlay는 실습 CA 인증서를 읽는다. 인증서는 내보내지 않으므로 검사용 인증서를 임시로 만든다(10편).
ca=deploy/apps/hello/overlays/dev/gitops-ca.crt
if [ ! -f "$ca" ]; then
  openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=ci -keyout /dev/null -out "$ca" 2>/dev/null
fi

for d in deploy/apps/hello/overlays/dev deploy/apps/hello/overlays/prod; do
  echo "kustomize: $d"
  kubectl kustomize "$d" > /dev/null
done

for f in $(find . -name '*.sh' | sort); do
  bash -n "$f"
done

echo "mvn: hello-app"
(cd hello-app && mvn -B -q verify)
