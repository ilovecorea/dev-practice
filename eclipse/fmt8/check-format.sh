#!/usr/bin/env bash
# 프로젝트의 포매터 설정(.settings/org.eclipse.jdt.core.prefs)으로 src 를 포맷했을 때
# 바뀌는 파일이 있는지 검사한다. 원본은 고치지 않고 임시 폴더의 복사본을 포맷한다.
# 사용법: bash check-format.sh [이클립스 실행 파일]
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ECLIPSE="${1:-/Applications/Eclipse.app/Contents/MacOS/eclipse}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
cp -R "$HERE/src" "$TMP/src"
"$ECLIPSE" -nosplash -data "$TMP/ws" -configuration "$TMP/cfg" \
  -application org.eclipse.jdt.core.JavaCodeFormatter -quiet \
  -config "$HERE/.settings/org.eclipse.jdt.core.prefs" "$TMP/src" > "$TMP/eclipse.log" 2>&1 \
  || { cat "$TMP/eclipse.log"; exit 2; }
if diff -ru "$HERE/src" "$TMP/src"; then
  echo "포맷 검사 통과"
else
  echo "포맷이 다른 파일이 있습니다"
  exit 1
fi
