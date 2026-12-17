#!/bin/bash
# 스크립트의 모든 출력을 화면과 로그 파일에 함께 남기기
LOG=$HOME/work/06/batch-b.log
exec > >(tee -a "$LOG") 2>&1
echo "$(date '+%F %T') 시작"
ls /data/recv
echo "$(date '+%F %T') 끝"
