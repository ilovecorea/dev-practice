# 거래 자료형과 함수를 담은 모듈
from dataclasses import dataclass


@dataclass
class Txn:
    txn_id: str
    account: str
    amount: int
    status: str = "OK"


def parse(line):
    txn_id, account, amount, status = line.strip().split("|")
    return Txn(txn_id, account, int(amount), status)
