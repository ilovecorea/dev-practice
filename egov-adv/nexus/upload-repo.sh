#!/bin/bash
# 사용법: upload-repo.sh <로컬 저장소 폴더> <호스티드 저장소 주소>
# 사용자 이름과 비밀번호는 환경 변수 NEXUS_USER, NEXUS_PASSWORD로 받는다.
set -u
SRC=$1; DEST=$2; ok=0; skip=0; fail=0
cd "$SRC" || exit 1
while IFS= read -r f; do
  code=$(curl -s -o /dev/null -w "%{http_code}" -u "$NEXUS_USER:$NEXUS_PASSWORD" \
    --upload-file "$f" "$DEST/$f")
  case $code in
    201) ok=$((ok+1)) ;;
    409) skip=$((skip+1)) ;;   # 이미 올린 파일(ALLOW_ONCE)
    *)   fail=$((fail+1)); echo "$code $f" ;;
  esac
done < <(find . -type f \( -name "*.jar" -o -name "*.pom" \) | sed 's#^\./##' | sort)
echo "새로 올림 $ok, 이미 있음 $skip, 실패 $fail"
