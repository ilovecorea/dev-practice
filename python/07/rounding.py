#!/usr/bin/env python3
"""반올림 방식별로 원 단위 결과를 비교한다."""
from decimal import Decimal, ROUND_HALF_UP, ROUND_HALF_EVEN, ROUND_DOWN, ROUND_UP, ROUND_FLOOR

WON = Decimal("1")  # 원 단위(소수점 없음)
MODES = [ROUND_HALF_UP, ROUND_HALF_EVEN, ROUND_DOWN, ROUND_UP, ROUND_FLOOR]

print("값", *MODES, sep=",")
for text in ["1234.5", "1235.5", "1234.4", "-1234.5", "-1234.4"]:
    value = Decimal(text)
    print(text, *(value.quantize(WON, rounding=m) for m in MODES), sep=",")
