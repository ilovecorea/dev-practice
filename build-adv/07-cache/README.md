# 빌드 도구 실습 심화 7편: 빌드 시간 단축

모듈 10개, 업무 규칙 클래스 600개, 테스트 1,080건인 프로젝트(`bank/`)로 데몬, 병렬 빌드, 빌드 캐시의 효과를 확인하는 예제다. Maven 빌드 캐시 확장과 Gradle 빌드 캐시를 함께 설정해 두었다.

## 준비물

- JDK 25. 빌드 도구는 `bank/` 에 포함된 Wrapper(`./mvnw`, `./gradlew`)가 내려받는다(Maven 3.10.2, Gradle 9.9.3).
- Python 3. 프로젝트 생성 스크립트와 실습용 원격 캐시 서버를 실행한다.
- 인터넷 연결. Maven Central에서 의존성과 빌드 캐시 확장(`maven-build-cache-extension` 1.3.0)을 받는다.
- (선택) Maven 데몬. `mise use mvnd@1.0.6` 으로 설치한다. mvnd 1.0.6에는 Maven 3.9.16이 들어 있다.

## 폴더

| 순번 | 파일 | 내용 |
| --- | --- | --- |
| 1 | `gen.py` | 실습 프로젝트를 만드는 스크립트. `bank/` 는 `python3 gen.py bank` 로 만든 결과물에 Wrapper와 `.mvn/` 설정을 더한 것이다 |
| 2 | `bank/.mvn/extensions.xml` | Maven 빌드 캐시 확장 선언 |
| 3 | `bank/.mvn/maven-build-cache-config.xml` | 빌드 캐시 확장 설정. 테스트를 건너뛴 결과물의 재사용을 막는 `reconcile` 설정이 들어 있다 |
| 4 | `cache_server.py` | GET, PUT, HEAD 만 처리하는 실습용 원격 캐시 서버. 인증과 HTTPS가 없다 |
| 5 | `remote/` | 원격 캐시를 쓰는 Maven 설정 파일과 Gradle init 스크립트 |
| 6 | `ci.sh` | 캐시 동작을 확인하는 검사 스크립트 |

프로젝트를 처음부터 다시 만들려면 아래처럼 실행한다. 만든 폴더에는 Wrapper와 `.mvn/` 설정이 없으므로, 설치한 `mvn`, `gradle` 로 실행하거나 `bank/` 의 파일을 복사한다.

```bash
python3 gen.py bank2
```

기대 결과는 `ok 600 classes 120 test classes` 다.

## 기준 빌드와 데몬

아래 명령은 `bank/` 에서 실행한다. 빌드 시간은 PC마다 다르다.

| 순번 | 하는 일 | 명령 |
| --- | --- | --- |
| 1 | Maven 기준 빌드(빌드 캐시 끔) | `./mvnw -B -q clean install -Dmaven.build.cache.enabled=false` |
| 2 | Maven 모듈 병렬 빌드 | `./mvnw -B -q -T 1C clean install -Dmaven.build.cache.enabled=false` |
| 3 | Gradle 기준 빌드(데몬 사용) | `./gradlew -q clean build` |
| 4 | Gradle 데몬 없이 빌드 | `./gradlew -q --no-daemon clean build` |
| 5 | Gradle 프로젝트 병렬 실행 | `./gradlew -q --parallel clean build` |
| 6 | Gradle 데몬 상태 확인과 종료 | `./gradlew --status`, `./gradlew --stop` |
| 7 | mvnd 빌드(병렬), 병렬 끄기 | `mvnd -B -q clean install`, `mvnd -B -q -T1 clean install` |
| 8 | mvnd 데몬 상태 확인과 종료 | `mvnd --status`, `mvnd --stop` |

`bank/` 에는 빌드 캐시 확장이 들어 있으므로, 캐시 없이 시간을 비교하려면 1, 2번처럼 `-Dmaven.build.cache.enabled=false` 를 붙인다. mvnd는 Wrapper가 없으므로 따로 설치한 `mvnd` 로 실행한다.

## 빌드 캐시

Maven은 처음 빌드할 때 결과물을 로컬 저장소 옆의 `build-cache` 폴더(`~/.m2/build-cache`)에 저장하고, 두 번째 빌드부터 `Found cached build, restoring …` 을 출력하며 모듈을 복원한다. Gradle은 `--build-cache` 를 붙이면 Gradle 사용자 홈의 `caches/build-cache-1` 에 저장하고, 두 번째 `clean build` 에서 `57 actionable tasks: 20 executed, 30 from cache, 7 up-to-date` 를 출력한다.

```bash
./mvnw -B clean install
./mvnw -B clean install
./gradlew --console=plain --build-cache clean build
./gradlew --console=plain --build-cache clean build
./gradlew --build-cache --configuration-cache clean build
```

아래 명령은 캐시에서 복원할 때 건너뛰는 단계를 확인한다.

| 순번 | 하는 일 | 명령 | 기대 결과 |
| --- | --- | --- | --- |
| 1 | 테스트를 건너뛴 뒤 테스트하는 빌드 | `./mvnw -B clean install -DskipTests` 다음 `./mvnw -B clean install` | `Plugin parameter mismatch found. Parameter: skipTests` 가 나오고 테스트를 모두 실행한다 |
| 2 | 1번을 `reconcile` 설정 없이 실행 | `.mvn/maven-build-cache-config.xml` 을 다른 이름으로 바꾸고 1번을 다시 실행 | `Skipping plugin execution (cached): surefire:test` 가 나오고 테스트를 하나도 실행하지 않은 채 `BUILD SUCCESS` 로 끝난다. 글에서 재현한 문제이므로 이렇게 되는 것이 정상이다 |
| 3 | 캐시에서 복원한 모듈의 설치 | `~/.m2/repository/com/example/bank/common` 을 지우고 `./mvnw -B clean install` | 빌드는 성공하지만 `common` 폴더가 다시 생기지 않는다 |
| 4 | 캐시와 상관없이 설치 | `./mvnw -B clean install -Dmaven.build.cache.alwaysRunPlugins=maven-install-plugin:install` | 모든 모듈이 로컬 저장소에 다시 설치된다 |
| 5 | 캐시를 쓰지 않는 빌드 | Maven `-Dmaven.build.cache.enabled=false`, Gradle `--no-build-cache` | 모든 모듈을 다시 빌드한다 |

2번을 실행하기 전에는 캐시 폴더(`~/.m2/build-cache`)를 지운다. 확인한 뒤에는 설정 파일의 이름을 되돌린다.

## 원격 빌드 캐시

원격 캐시는 실습용 서버(`cache_server.py`)를 띄워 확인한다. 기본 빌드가 서버 없이도 동작하도록, 원격 캐시 설정은 `bank/` 밖의 `remote/` 에 따로 두었다. 글처럼 `settings.gradle` 과 `.mvn/maven-build-cache-config.xml` 에 직접 적어도 된다.

이 폴더에서 서버를 띄운다. 서버는 다른 터미널에서 실행해 두고, 확인이 끝나면 Ctrl+C로 종료한다.

```bash
mkdir -p cache-data
python3 cache_server.py 18765 "$PWD/cache-data"
```

`bank/` 에서 CI 서버 역할의 빌드로 결과물을 올린다. Maven은 로컬 캐시에 결과물이 있으면 원격 캐시에 올리지 않으므로, 빈 로컬 캐시 위치를 지정한다.

```bash
CI=true ./gradlew -I ../remote/remote-cache.init.gradle --build-cache --rerun-tasks build
./mvnw -B -Dmaven.build.cache.configPath=../remote/maven-build-cache-config.xml \
  -Dmaven.build.cache.location=/tmp/ci-build-cache \
  -Dmaven.build.cache.remote.save.enabled=true clean install
```

다른 PC 역할로, 프로젝트를 다른 폴더에 복사하고 로컬 캐시를 비운 상태로 빌드한다. 복사한 폴더에서 실행하므로 경로에 주의한다.

```bash
rsync -a --exclude build --exclude target --exclude .gradle bank/ /tmp/bank-other/
cp -R remote /tmp/remote
cd /tmp/bank-other
GRADLE_USER_HOME=/tmp/other-gradle-home ./gradlew --console=plain -I ../remote/remote-cache.init.gradle --build-cache build
./mvnw -B -Dmaven.build.cache.configPath=../remote/maven-build-cache-config.xml \
  -Dmaven.build.cache.location=/tmp/other-build-cache clean install
```

Gradle은 컴파일과 테스트 태스크 30개를 `FROM-CACHE` 로 복원하고, Maven은 11개 모듈(부모 POM 포함)을 모두 원격 캐시에서 복원해 테스트를 실행하지 않는다. `GRADLE_USER_HOME` 을 새로 지정하면 Wrapper가 Gradle 배포판을 그 폴더에 다시 내려받는다.

## 검사

`ci.sh` 는 `gen.py` 결과와 `bank/` 가 같은지, Maven과 Gradle의 두 번째 빌드가 캐시에서 복원하는지, `reconcile` 설정이 `-DskipTests` 결과물의 재사용을 막는지 확인한다. 빌드 시간은 재지 않고, mvnd와 원격 캐시는 검사하지 않는다. Maven 로컬 저장소와 두 도구의 빌드 캐시는 임시 폴더에 두고 끝나면 지운다.

```bash
bash ci.sh
```
