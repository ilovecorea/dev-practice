# plugin8

이클립스 실습 7편(폐쇄망 플러그인 설치)에서 쓰는 p2 미러 설정입니다. 인터넷에 연결된 PC에서 플러그인 업데이트 사이트를 폴더로 내려받고, 그 폴더를 내부망으로 옮겨 설치합니다.

## 준비물

- 인터넷에 연결된 PC의 Eclipse IDE 2026-12(Java Developers 패키지). `org.eclipse.ant.core` 와 p2 Ant 작업이 들어 있습니다.

## 내려받기(인터넷에 연결된 PC)

`mirror.xml` 을 이클립스의 antRunner 애플리케이션으로 실행합니다. 경로는 모두 전체 경로로 적습니다.

| 운영체제 | 명령 |
| --- | --- |
| Mac | `/Applications/Eclipse.app/Contents/MacOS/eclipse -nosplash -data /tmp/p2ws -application org.eclipse.ant.core.antRunner -buildfile <전체 경로>/mirror.xml -Dsite=<업데이트 사이트> -Ddeps=<참조 저장소> -Diu=<기능 ID> -Ddest=<내려받을 폴더>` |
| Windows | `eclipsec.exe -nosplash -data C:\temp\p2ws -application org.eclipse.ant.core.antRunner -buildfile <전체 경로>\mirror.xml -Dsite=... -Ddeps=... -Diu=... -Ddest=...` |

7편 실습 값은 아래와 같습니다(Checkstyle 플러그인 14.2.0).

```text
-Dsite=https://checkstyle.org/eclipse-cs-update-site-from-13/releases/14.2.0.202612102255/
-Ddeps=https://download.eclipse.org/releases/2025-03/202503121000
-Diu=net.sf.eclipsecs.feature.group
```

## 설치(내부망 PC)

이클립스의 `Help > Install New Software...` 에서 `Add...` 를 누르고 `Local...` 로 내려받은 폴더를 고릅니다. 명령으로 설치하려면 p2 director를 씁니다.

```text
eclipse -nosplash -application org.eclipse.equinox.p2.director -repository file:<내려받은 폴더> -installIU <기능 ID>
```
