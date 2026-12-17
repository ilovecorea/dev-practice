# 동적 타입과 숫자 연산
amount = 1000
print(type(amount))
amount = "1,000원"
print(type(amount))

big = 2 ** 63
print(big, big * 10)
print(7 / 2, 7 // 2, 7 % 2)
print(-7 // 2, -7 % 2)
print(int("00123"), float("1.5"), str(42) + "건")
print(0.1 + 0.2)
