# 파라미터 확장을 셸마다 실행해 보기
f=/data/recv/20261217/TRX_B001_20261217.csv.gz
name=${f##*/}
echo "1 ${#f} ${name%%.*} ${f%/*}"
echo "2 ${BIZ_DATE:-20261216} ${OUT_DIR:=/tmp/out}"
echo "3 ${name:4:4}"
echo "4 ${name//_/-}"
echo "5 ${name,,}"
