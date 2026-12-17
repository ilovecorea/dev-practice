# 타입 힌트는 실행에 영향을 주지 않는다
from ledger import Txn


def double(n: int) -> int:
    return n * 2


print(double(21), double("ab"))

t = Txn("T0002", "110-123-456789", "15000")
print(repr(t.amount), type(t.amount))


def total(amounts: list[int]) -> int:
    return sum(amounts)


print(total([1000, 2000]))
