# for, range, enumerate, zip, while
for i in range(3):
    print("i =", i)
print(list(range(1, 10, 3)))

for no, code in enumerate(["0101", "0102"], start=1):
    print(no, code)

codes = ["0101", "0102", "0103"]
amounts = [150000, 80000]
for code, amt in zip(codes, amounts):
    print(code, amt)

n = 0
while True:
    n += 1
    if n % 2 == 0:
        continue
    if n > 5:
        break
    print("홀수", n)
