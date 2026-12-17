# 문자열 다루기
acct = "110-123-456789"
print(acct[0:3], acct[4:7], acct[-6:])
print(len("한글abc"))

line = "  20261216|0101|150000|OK  \n"
fields = line.strip().split("|")
print(fields)
print("|".join(["A", "B", "C"]))
print(line.strip().startswith("2026"), "OK" in line)

name = "강남"
amount = 1234567
print(f"{name} 지점 합계: {amount:,}원")
print(f"[{amount:>12,}] [{7:03d}] [{3.14159:.2f}] [{'OK':<4}]")

acct[0] = "9"
