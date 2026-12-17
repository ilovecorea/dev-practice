#!/bin/bash
# 함수 안의 exit가 어디까지 끝내는지 확인한다
die() {
  echo "오류: $1" >&2
  exit 1
}
get_dir() {
  [ -d "$1" ] || die "폴더가 없습니다: $1"
  echo "$1"
}
dir=$(get_dir /nosuch)
echo "명령 치환의 종료 코드 $?, dir=[$dir]"
get_dir /nosuch
echo "이 줄은 출력되지 않습니다"
