# try, except, else, finally 와 raise
def parse_amount(text):
    try:
        value = int(text)
    except ValueError as e:
        print("변환 실패:", e)
        return None
    else:
        print("변환 성공:", value)
        return value
    finally:
        print("  parse_amount 끝:", repr(text))


for t in ["1500", "1,500"]:
    parse_amount(t)


class BalanceError(Exception):
    pass


def withdraw(balance, amount):
    if amount > balance:
        raise BalanceError(f"잔액 부족: 잔액 {balance}, 출금 {amount}")
    return balance - amount


try:
    withdraw(1000, 5000)
except BalanceError as e:
    print("처리하지 못한 거래:", e)

totals = {"0101": 150000}
for key in ["0101", "0109"]:
    try:
        print(key, totals[key])
    except (KeyError, IndexError) as e:
        print("없는 키:", type(e).__name__, e)
