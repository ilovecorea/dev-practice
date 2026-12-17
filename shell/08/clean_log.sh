#!/bin/bash
# 로그 정리: 압축일수가 지난 로그는 gzip으로 압축해 보관 폴더로 옮기고,
#           보관 폴더에서 삭제일수가 지난 압축 파일은 지운다.
# 사용: ./clean_log.sh [-n] 로그폴더 압축일수 삭제일수
#   -n  옮기거나 지우지 않고 대상 목록만 출력한다(dry-run).
set -euo pipefail

usage() { echo "사용: $0 [-n] 로그폴더 압축일수 삭제일수" >&2; exit 2; }

dry=0
while getopts n opt; do
    case $opt in
        n) dry=1 ;;
        *) usage ;;
    esac
done
shift $((OPTIND - 1))
[ $# -eq 3 ] || usage

log_dir=$1 zip_days=$2 del_days=$3
case $zip_days$del_days in
    ''|*[!0-9]*) echo "일수는 숫자로 넣으세요: $zip_days $del_days" >&2; exit 2 ;;
esac
[ -d "$log_dir" ] || { echo "폴더 없음: $log_dir" >&2; exit 2; }
arc_dir=$log_dir/archive
[ "$dry" -eq 1 ] || mkdir -p "$arc_dir"

# 1) 압축일수가 지난 로그를 압축해 보관 폴더로 옮긴다.
#    gzip은 압축 파일의 수정 시각을 원본과 같게 둔다.
find "$log_dir" -maxdepth 1 -type f -name 'app_*.log' -mtime +"$zip_days" -print0 |
while IFS= read -r -d '' f; do
    if [ "$dry" -eq 1 ]; then
        echo "[압축 예정] $f"
        continue
    fi
    gzip "$f"
    mv "$f.gz" "$arc_dir/"
    echo "[압축] $arc_dir/${f##*/}.gz"
done

# 2) 보관 폴더에서 삭제일수가 지난 압축 파일을 지운다.
[ -d "$arc_dir" ] || exit 0
if [ "$dry" -eq 1 ]; then
    find "$arc_dir" -type f -name 'app_*.log.gz' -mtime +"$del_days" -printf '[삭제 예정] %p\n'
else
    find "$arc_dir" -type f -name 'app_*.log.gz' -mtime +"$del_days" -printf '[삭제] %p\n' -delete
fi
