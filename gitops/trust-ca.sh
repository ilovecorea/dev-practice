#!/bin/sh
# 두 클러스터의 모든 노드에 실습 CA를 넣어, containerd가 Harbor의 인증서를 믿게 한다.
# 사용: ./trust-ca.sh   (gitops-practice 폴더에서 실행)
set -eu
REG=harbor.gitops.test:8443
for node in $(kind get nodes --name mgmt) $(kind get nodes --name work); do
  docker exec "$node" mkdir -p "/etc/containerd/certs.d/$REG"
  docker cp certs/ca.crt "$node:/etc/containerd/certs.d/$REG/ca.crt"
  docker exec -i "$node" sh -c "cat > /etc/containerd/certs.d/$REG/hosts.toml" <<TOML
server = "https://$REG"

[host."https://$REG"]
  ca = "/etc/containerd/certs.d/$REG/ca.crt"
TOML
  echo "$node: 완료"
done
