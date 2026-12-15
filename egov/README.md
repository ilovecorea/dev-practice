# 전자정부 표준프레임워크 실습

전자정부 표준프레임워크 실행환경 5.1.0(Spring Boot 3.5.16 기반)으로 만든 실습 프로젝트다. VS Code 확장 eGovFrame Initializr 5.1.1의 템플릿으로 만든 뒤, 실습에서 바꾼 코드와 확인용 테스트를 더했다.

## 준비물

- JDK 17 이상. 실습은 Temurin 25로 했다. 빌드 도구는 포함된 Wrapper(`./mvnw`)가 내려받는다.
- 인터넷 연결. 표준프레임워크 라이브러리는 Maven Central과 표준프레임워크 Maven 저장소(`https://maven.egovframe.go.kr/maven/`)에서 받는다.

## 실행

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | 두 프로젝트를 빌드하고 테스트 | `./mvnw verify` |
| 2 | 샘플 게시판 실행(`http://localhost:8080/`) | `java -jar egov-sample/target/egov-sample-1.0.0.jar` |
| 3 | 배치 작업 실행(기준값 1000) | `cd egov-batch && java -jar target/egov-batch-1.0.0.jar /egovframework/batch/context-commandline.xml creditReportJob minCredit=1000` |
| 4 | 예제 배치 작업 실행 | `cd egov-batch && java -jar target/egov-batch-1.0.0.jar /egovframework/batch/context-commandline.xml mybatisToDelimitedJob` |

배치 작업의 출력 파일은 실행한 폴더 기준 `target/test-outputs/` 에 생긴다. 그래서 3번과 4번은 `egov-batch` 폴더에서 실행한다.

## 폴더

| 순번 | 폴더 | 내용 |
| --- | --- | --- |
| 1 | `egov-sample` | Boot > Web Project 템플릿의 샘플 게시판. 내장 HSQLDB로 실행한다 |
| 2 | `egov-batch` | Batch > CommandLine (DB) 템플릿에 `creditReportJob` 을 더한 배치 프로젝트 |
| 3 | `common-components` | 공통컴포넌트에 실행한 롤 추가 SQL과 로그인 확인 스크립트 |

`egov-sample` 에서 템플릿과 달라진 곳은 아래와 같다. 템플릿에 없던 테스트는 `src/test` 에 있다.

| 순번 | 파일 | 바꾼 내용 |
| --- | --- | --- |
| 1 | `EgovSample_Sample_SQL.xml` | 조건을 `<where>` 로 바꾸고 사용 여부 조건과 `selectUseYnStats` 를 추가 |
| 2 | `SampleMapper.java` | `selectUseYnStats` 메서드 추가 |
| 3 | `SampleVO.java` | `name` 필드의 `@EgovNullCheck` 를 `@NotBlank` 로 변경 |
| 4 | `EgovSampleServiceImpl.java` | `selectSample` 의 예외를 `newBizRuntimeException` 으로 생성 |
| 5 | `EgovSampleExcepHndlr.java` | 업무 예외를 WARN 로그로 기록 |
| 6 | `EgovConfigProperties.java`, `egovframework/props/sample.properties` | 프로퍼티 파일 분리 |
| 7 | `SampleStatController.java`, `SampleStatService.java`, `SampleStatServiceImpl.java` | 게시물 건수 API 추가 |
| 8 | `src/test/.../SampleDAO.java` | DAO 클래스 방식 예제. 앱 코드는 Mapper 인터페이스 방식을 그대로 쓴다 |

`egov-batch` 의 HSQLDB 예제 데이터에는 고객 세 명(`customer5` ~ `customer7`)을 추가했다. 그래서 `mybatisToDelimitedJob` 은 고객 일곱 명을 기록한다.

`common-components` 의 파일은 [egovframe-common-components](https://github.com/eGovFramework/egovframe-common-components) 저장소의 `5.1.x` 브랜치를 받아 MySQL과 Tomcat으로 실행한 환경에 쓴다. 이 폴더는 빌드에 포함되지 않는다. 로그인 스크립트는 비밀번호를 환경 변수 `PW` 로 받는다.

```bash
PW=<초기 비밀번호> ./common-components/login.sh TEST1 http://localhost:18088
```
