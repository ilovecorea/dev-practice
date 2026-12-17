#!/bin/bash
# 4편 실습 파일을 만든다. ~/work/04 에서 실행한다.
mkdir -p recv
printf 'branch,amount\n101,12000\n' > recv/txn_20261216_101.csv
: > recv/txn_20261216_102.csv
printf 'branch,amount\n104,3000\n' > recv/txn_20261216_104.csv
