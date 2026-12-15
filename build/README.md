# 빌드 도구 실습

같은 주제를 Maven과 Gradle로 나란히 실습하는 예제다. 편마다 폴더 하나(`NN-주제/`)가 있고, 폴더 안의 `README.md` 에 그 편의 준비물과 실행 명령이 적혀 있다.

## 준비물

- JDK 25
- 빌드 도구는 설치하지 않아도 된다. 프로젝트마다 들어 있는 Wrapper(`./mvnw` 는 Maven 3.10.2, `./gradlew` 는 Gradle 9.9.3)가 내려받는다. 1편과 2편은 도구 버전을 바꿔 가며 확인하므로 다른 버전의 Wrapper도 쓴다.
- 6~8편의 표준프레임워크 예제는 표준프레임워크 Maven 저장소(`maven.egovframe.go.kr`)에 접속할 수 있어야 한다.

## 실행

편 폴더에서 `README.md` 의 명령을 차례로 실행한다. 일부러 실패시키는 명령은 README에 기대 결과가 적혀 있다.

편마다 `ci.sh` 가 있고, 그 편의 Maven 빌드와 Gradle 빌드를 실행한 뒤 출력이 글과 같은지 확인한다. 이 폴더에서 실행하면 모든 편을 차례로 확인한다.

```bash
bash ci.sh          # 모든 편
bash ci.sh 03 05    # 3편과 5편만
```

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `01-install` | 설치와 도구·JDK 조합, Maven 3.10의 중복 의존성 오류 |
| 2 | `02-wrapper` | Maven Wrapper와 Gradle Wrapper, 배포 파일 체크섬, 데몬 JVM 지정 |
| 3 | `03-lifecycle` | Maven 생명주기와 Gradle 태스크, 플러그인 버전 고정, 증분 빌드 |
| 4 | `04-dependency-scope` | 의존성 범위와 구성, 전이 의존성, 어노테이션 프로세서 |
| 5 | `05-dependency-conflict` | 의존성 충돌과 버전 선택 규칙, enforcer, strictly |
| 6 | `06-bom` | BOM의 import, platform, enforcedPlatform, 표준프레임워크 BOM 순서 |
| 7 | `07-test-package` | 테스트 실행, 메인 클래스, 의존성 포함 JAR, Spring Boot 실행 JAR |
| 8 | `08-multi-module` | 멀티 모듈 빌드, 리액터 순서, convention plugin |
