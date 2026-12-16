# gitops

GitOps로 쿠버네티스 운영 환경 만들기 실습 파일입니다. kind 클러스터 두 개(관리용 `mgmt`, 배포용 `work`)에
Gitea, Harbor, ArgoCD, Tekton을 설치하고, 앱 빌드부터 운영 환경 배포까지를 Git 저장소로 관리합니다.

## 준비물

| 순번 | 도구 | 실습에서 쓴 버전 |
| --- | --- | --- |
| 1 | Docker | 29.8.2 |
| 2 | kind | v0.33.0 |
| 3 | kubectl | v1.37.2 |
| 4 | Helm | v4.3.2 |
| 5 | openssl, curl, jq | macOS 기본 또는 Homebrew |
| 6 | cosign | v3.1.6 (31편) |
| 7 | JDK 25, Maven | `hello-app` 로컬 빌드 |

## 시작하기

클러스터 두 개를 만듭니다.

```bash
kind create cluster --config kind-mgmt.yaml
kind create cluster --config kind-work.yaml
```

실습용 인증서는 저장소에 넣지 않았습니다. 2편의 `openssl` 명령으로 `certs/` 에 CA와 `gitops.test` 인증서를 만든 뒤,
아래 명령으로 두 클러스터의 노드가 Harbor 인증서를 믿게 합니다.

```bash
./trust-ca.sh
```

비밀번호와 토큰은 `.secrets/` 폴더(저장소에 넣지 않음)에 만들어 쓰고, Secret은 각 편의 `kubectl create secret` 명령으로 만듭니다.
OAuth2 클라이언트 ID(`argocd-sso-values.yaml`, `tekton/dashboard/oauth2-proxy.yaml`)는 실습 환경에서 Gitea가 발급한 값이므로,
직접 등록한 값으로 바꿉니다.

## 폴더 구성

| 순번 | 위치 | 내용 |
| --- | --- | --- |
| 1 | `kind-*.yaml`, `calico.yaml` | kind 클러스터와 CNI |
| 2 | `*-values.yaml` | Gitea, Harbor, ArgoCD, SonarQube, OpenBao, Traefik Helm 값 |
| 3 | `deploy/` | 배포 저장소(Gitea `platform/deploy`)의 내용 |
| 4 | `hello-app/` | 앱 저장소(Gitea `platform/hello-app`)의 내용 |
| 5 | `tekton/` | Task, Pipeline, Trigger, pruner, Chains, Dashboard 설정 |
| 6 | `rbac/` | 파이프라인 권한과 승격 제한 정책 |
| 7 | `sso/` | Gitea 로그인 과정을 curl로 따라가는 스크립트 |

## 확인

CI는 YAML 문법, kustomize 결과, 셸 스크립트 문법, `hello-app` 의 빌드와 테스트만 확인합니다.

```bash
cd hello-app && mvn -B verify
kubectl kustomize deploy/apps/hello/overlays/prod
```
