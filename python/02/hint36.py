# Python 3.6에서 타입 힌트 쓰기
from typing import List, NamedTuple


class Txn(NamedTuple):
    txn_id: str
    account: str
    amount: int
    status: str = "OK"


def total(amounts: List[int]) -> int:
    return sum(amounts)


t = Txn("T0001", "110-123-456789", 15000)
print(t, t.amount)
print(total([1000, 2000]))
