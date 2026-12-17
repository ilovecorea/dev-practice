#!/usr/bin/env python3
"""float와 Decimal로 이자를 계산해 원 미만을 절사한 결과를 비교한다."""
from decimal import Decimal, ROUND_DOWN

# 원금(원), 연이율(%), 예치 일수
ROWS = [
    ("1000000", "3.5", 30),
    ("700000", "2.8", 365),
    ("1400000", "2.8", 146),
]

for principal, rate, days in ROWS:
    # float: 문자열을 float로 바꿔 계산하고 int()로 원 미만을 버린다.
    f_value = float(principal) * float(rate) / 100 * days / 365
    f_won = int(f_value)
    # Decimal: 문자열로 만든 Decimal로 계산하고 quantize로 원 미만을 버린다.
    d_value = Decimal(principal) * Decimal(rate) / 100 * days / 365
    d_won = d_value.quantize(Decimal("1"), rounding=ROUND_DOWN)
    diff = "" if f_won == d_won else " (1원 차이)"
    print(f"{principal}원 {rate}% {days}일: float {f_value!r} -> {f_won}원, Decimal {d_won}원{diff}")
