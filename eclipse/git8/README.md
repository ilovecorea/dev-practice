# git8

이클립스 실습 5편(EGit)에서 쓰는 Git 저장소를 만드는 스크립트입니다. 저장소 자체는 넣지 않고, 실행할 때 만듭니다.

## 준비물

- Git(명령줄)
- bash

## 실행

| 순서 | 명령 | 하는 일 |
| --- | --- | --- |
| 1 | `bash make-repos.sh` | `~/work/git8-remote.git`(원격 저장소 역할)과 `~/work/git8-mate`(동료의 로컬 저장소)를 만들고 첫 커밋을 push합니다. |
| 2 | 이클립스에서 `file:///Users/<사용자>/work/git8-remote.git` 을 `~/work/git8` 으로 복제 | 실습할 로컬 저장소를 만듭니다. |
| 3 | `bash mate-change.sh` | 동료가 할인율을 15%로 바꿔 먼저 push합니다. 충돌 실습 직전에 실행합니다. |

작업 폴더를 바꾸려면 두 스크립트에 같은 경로를 넘깁니다(`bash make-repos.sh ~/tmp`, `bash mate-change.sh ~/tmp`). 다시 실습하려면 `~/work/git8-remote.git`, `~/work/git8-mate`, `~/work/git8` 을 지운 뒤 1번부터 실행합니다.

`project/` 폴더가 첫 커밋에 들어가는 이클립스 프로젝트입니다.
