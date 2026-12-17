#!/bin/bash
# clean-tmp-v1.sh: 작업 디렉터리의 임시 파일을 지운다(문제가 있는 버전)
WORK_DIR=$1
cd $WORK_DIR
rm -f *.tmp
echo "정리 완료: `pwd`"
