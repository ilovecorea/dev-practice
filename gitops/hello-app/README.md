# hello-app

GitOps 실습용 Spring Boot 앱입니다. main에 push하면 Tekton Pipeline `hello-build` 가 실행됩니다.

로컬 빌드: `mvn -B package`
- SonarQube 품질 게이트를 PR 빌드에서 확인
- trivy와 polaris로 이미지와 매니페스트 검사
- 개발 환경 배포 뒤 ZAP 기본 검사

## 이미지가 배포용 프로젝트에 올라가는 조건

`main` 빌드는 이미지를 먼저 Harbor 프로젝트 `apps-staging` 에 올립니다.
trivy, polaris, SonarQube 검사를 모두 통과한 이미지만 같은 digest로 `apps` 에 복사하고, 배포 저장소에는 `apps` 의 이미지만 적습니다.
`main` 빌드가 끝나면 커밋에 `tekton/hello-build` 상태가 표시됩니다. 운영 환경에는 이 상태가 `success` 인 커밋의 이미지만 배포합니다.

개발 환경 주소: http://hello-dev.gitops.test/

## 알림

빌드 결과는 메일(dev@gitops.test)로 받습니다.

## 권한

승격 PipelineRun은 운영 담당만 만들 수 있습니다.

## 서명

빌드한 이미지는 Tekton Chains가 서명합니다.

출처 증명에는 소스 저장소와 커밋이 함께 기록됩니다.
