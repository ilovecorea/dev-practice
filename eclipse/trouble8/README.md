# trouble8

이클립스 실습 8편(문제 해결)에서 쓰는 확인 도구입니다.

## 준비물

- Eclipse IDE 2026-12(Java Developers 패키지). 내장 JRE의 `java` 와 `jcmd` 를 씁니다.

## 파일

| 파일 | 내용 |
| --- | --- |
| `heap-check.sh` | `eclipse.ini` 의 메모리 설정이 실제 이클립스 JVM에 적용되는지 확인합니다(Mac). 이클립스를 화면 없이 30초 동안 실행하고 `jcmd` 로 힙 크기를 읽습니다 |
| `sleep.xml` | `heap-check.sh` 가 이클립스를 띄워 두는 데 쓰는 Ant 빌드 파일입니다 |
| `LockCheck.java` | 워크스페이스의 `.metadata/.lock` 에 다른 프로세스가 잠금을 걸고 있는지 확인합니다 |

## 실행

```bash
./heap-check.sh                       # 설치된 이클립스의 eclipse.ini
./heap-check.sh /경로/eclipse.ini     # 고친 eclipse.ini 사본을 미리 확인
```

```bash
J=$(ls -d /Applications/Eclipse.app/Contents/Eclipse/plugins/org.eclipse.justj.openjdk.hotspot.jre.full.*/jre/bin | head -1)
$J/java LockCheck.java ~/eclipse-workspace
```

`LockCheck.java` 는 Java 11 이상의 `java` 로 소스 파일을 바로 실행합니다. Windows에서는 이클립스 설치 폴더의 `plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_*\jre\bin\java.exe` 로 실행합니다.
