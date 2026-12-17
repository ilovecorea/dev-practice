#!/bin/bash
# 3편 실습 파일을 만든다. ~/work/03 에서 실행한다.
mkdir -p inbox
printf 'branch,amount\n101,12000\n102,8000\n' > inbox/txn_20261216.csv
printf 'branch,amount\n103,5000\n' > 'inbox/txn 20261216 add.csv'
printf '101 지점 마감 완료\n' > inbox/notice.txt
printf 'H20261216\nD101000012000\n' > inbox/ledger_20261216.DAT
: > inbox/empty.csv
printf 'branch,amount\n104,3000\n' > inbox/txn_20261215.csv.bak
cat > branches.txt <<'EOF'
101
  102
C:\batch\103
104
EOF
printf '105' >> branches.txt
