#!/bin/bash
# 수신 폴더의 파일을 확장자별로 나눠 sorted 폴더 아래로 옮긴다
# 사용법: sort_inbox.sh 수신폴더
if [ $# -ne 1 ]; then
  echo "사용법: $0 수신폴더" >&2
  exit 2
fi
IN_DIR=$1
OUT_DIR=sorted
if [ ! -d "$IN_DIR" ]; then
  echo "폴더가 없습니다: $IN_DIR" >&2
  exit 2
fi

moved=0
skipped=0
for f in "$IN_DIR"/*; do
  [ -e "$f" ] || break               # 폴더가 비어 있으면 반복을 끝낸다
  if [ -f "$IN_DIR/STOP" ]; then     # 중지 파일이 있으면 남은 파일을 두고 멈춘다
    echo "중지 파일이 있어 멈춥니다"
    break
  fi
  [ -f "$f" ] || continue            # 일반 파일이 아니면 건너뛴다
  name=$(basename "$f")
  if [ ! -s "$f" ]; then
    echo "빈 파일, 건너뜀: $name"
    skipped=$((skipped + 1))
    continue
  fi
  case $name in
    *.csv|*.CSV)    dest=csv ;;
    *.txt)          dest=txt ;;
    *.[Dd][Aa][Tt]) dest=dat ;;
    *)
      echo "모르는 형식, 건너뜀: $name"
      skipped=$((skipped + 1))
      continue
      ;;
  esac
  mkdir -p "$OUT_DIR/$dest"
  if [ -e "$OUT_DIR/$dest/$name" ]; then
    echo "같은 이름이 있어 건너뜀: $name"
    skipped=$((skipped + 1))
    continue
  fi
  mv "$f" "$OUT_DIR/$dest/"
  echo "옮김: $name ($dest)"
  moved=$((moved + 1))
done
echo "옮김 ${moved}건, 건너뜀 ${skipped}건"
