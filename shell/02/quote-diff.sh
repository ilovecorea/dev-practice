# quote-diff.sh: 셸마다 결과가 다른 따옴표와 변수를 실행한다
printf '1) [%s]\n' $'A\tB'
echo '2) [A\tB]'
echo "3) RANDOM=[$RANDOM]"
readonly BASE_DIR=/home/ops
BASE_DIR=/tmp
echo "4) readonly 변수에 대입한 다음 줄"
