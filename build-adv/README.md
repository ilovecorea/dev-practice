# 빌드 도구 실습 심화

빌드 도구 실습의 심화편 예제다. 같은 주제를 Maven과 Gradle로 나란히 실습한다. 편마다 폴더 하나(`NN-주제/`)가 있고, 폴더 안의 `README.md` 에 그 편의 준비물과 실행 명령이 적혀 있다.

## 준비물

- JDK 25. 2편의 빌드 환경 강제 실습은 JDK 21도 쓴다.
- 빌드 도구는 설치하지 않아도 된다. 프로젝트마다 들어 있는 Wrapper(`./mvnw` 는 Maven 3.10.2, `./gradlew` 는 Gradle 9.9.3)가 내려받는다.
- 3편과 4편의 사내 저장소 실습은 Docker로 띄운 Nexus Repository Community Edition이 필요하다. 띄우는 방법은 각 편의 `README.md` 에 있다.
- 7편의 원격 캐시 서버와 8편 비교 스크립트는 Python 3를 쓴다.

## 실행

편 폴더에서 `README.md` 의 명령을 차례로 실행한다. 일부러 실패시키는 명령(충돌, 변조, 오류 재현)은 README에 기대 결과가 적혀 있다.

편마다 `ci.sh` 가 있고, Nexus 없이 확인할 수 있는 단계만 실행해 출력이 글과 같은지 확인한다. 이 폴더에서 실행하면 모든 편을 차례로 확인한다.

```bash
bash ci.sh          # 모든 편
bash ci.sh 05 06    # 5편과 6편만
```

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `01-plugin` | 플러그인 사용과 직접 만들기(Maven 플러그인, Gradle 플러그인) |
| 2 | `02-convention` | 기관 공통 부모 POM, convention plugin과 버전 카탈로그 배포 |
| 3 | `03-nexus` | Nexus 사내 저장소, Maven 미러와 배포, Gradle 저장소 지정 |
| 4 | `04-airgap` | 오프라인 빌드, 폐쇄망 저장소 반입 스크립트, 배포판 반입 |
| 5 | `05-reproducible` | 재현 가능한 빌드, 결과물 비교, 의존성 잠금 |
| 6 | `06-verification` | 체크섬 정책, 신뢰 체크섬, Gradle 의존성 검증, SBOM |
| 7 | `07-cache` | 빌드 캐시, Maven 빌드 캐시 확장, 원격 캐시 서버 |
| 8 | `08-choose-migrate` | `gradle init` 변환, 결과물 비교, 생성된 POM |
