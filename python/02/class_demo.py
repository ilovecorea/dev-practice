# 클래스와 dataclass
from dataclasses import FrozenInstanceError, dataclass

import ledger
from ledger import Txn


class Account:
    def __init__(self, number, balance=0):
        self.number = number
        self.balance = balance

    def deposit(self, amount):
        if amount <= 0:
            raise ValueError("입금액은 0보다 커야 합니다")
        self.balance += amount

    def __repr__(self):
        return f"Account({self.number!r}, {self.balance})"


acct = Account("110-123-456789")
acct.deposit(5000)
print(acct, acct.balance)

t1 = ledger.parse("T0001|110-123-456789|15000|OK\n")
t2 = Txn("T0001", "110-123-456789", 15000)
print(t1)
print(t1 == t2)


@dataclass(frozen=True)
class Branch:
    code: str
    name: str


b = Branch("0101", "강남")
try:
    b.name = "잠실"
except FrozenInstanceError as e:
    print("바꿀 수 없음:", e)
