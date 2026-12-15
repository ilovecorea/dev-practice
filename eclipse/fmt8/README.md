# fmt8

이클립스 실습 6편(팀 공통 설정)의 프로젝트입니다. `.settings/` 의 설정 파일을 Git으로 공유해 팀이 같은 포매터와 저장 동작을 쓰게 합니다.

| 파일 | 내용 |
| --- | --- |
| `.settings/org.eclipse.jdt.core.prefs` | 준수 수준 1.8과 포매터 설정(공백 4칸 들여쓰기, 한 줄 120자) |
| `.settings/org.eclipse.jdt.ui.prefs` | 저장 동작(저장할 때 포맷과 import 정리)과 import 순서 |
| `.settings/org.eclipse.core.resources.prefs` | 프로젝트 인코딩 UTF-8 |
| `.settings/org.eclipse.core.runtime.prefs` | 새 파일의 줄바꿈 문자 LF |
| `plugin_customization.ini` | 새 워크스페이스의 기본값(`eclipse.ini` 의 `-pluginCustomization` 으로 읽음) |
| `check-format.sh` | 명령줄 포매터로 `src` 의 포맷을 검사 |

`src/com/example/fmt/Order.java` 는 일부러 포맷을 어긴 파일입니다. 이클립스에서 열어 저장하면 포맷과 import 정리가 적용됩니다.

## 포맷 검사

```bash
bash check-format.sh
```

이클립스가 `/Applications/Eclipse.app` 이 아니면 실행 파일 경로를 넘깁니다(`bash check-format.sh /경로/eclipse`). 포맷이 다른 파일이 있으면 차이를 출력하고 종료 코드 1로 끝납니다.
