#!/bin/bash
# 이클립스 실습 5편(EGit)용 저장소를 만든다.
# 사용: bash make-repos.sh [작업 폴더]   (기본값: ~/work)
#
# 만드는 것
#   git8-remote.git : 팀이 함께 쓰는 원격 저장소 역할을 하는 bare 저장소
#   git8-mate       : 팀 동료의 로컬 저장소. 충돌 실습에서 먼저 push 한다.
# 이클립스에서는 git8-remote.git 을 복제해 실습한다.
set -euo pipefail

BASE="${1:-$HOME/work}"
HERE="$(cd "$(dirname "$0")" && pwd)"
REMOTE="$BASE/git8-remote.git"
MATE="$BASE/git8-mate"

if [ -e "$REMOTE" ] || [ -e "$MATE" ]; then
  echo "이미 있습니다: $REMOTE 또는 $MATE. 지운 뒤 다시 실행하세요." >&2
  exit 1
fi
mkdir -p "$BASE"

# 1. 원격 저장소와 첫 커밋
git init -q --bare -b main "$REMOTE"
git clone -q "$REMOTE" "$MATE" 2>/dev/null
cp -R "$HERE/project/." "$MATE/"
cd "$MATE"
git config user.name "Mate"
git config user.email "mate@example.com"
git add .
git commit -q -m "가격 계산 프로젝트 추가"
git push -q origin main
echo "원격 저장소: $REMOTE"
echo "동료 로컬 저장소: $MATE"
