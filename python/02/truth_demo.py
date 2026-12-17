# None, True, False 와 참 거짓 판단
for v in [0, 1, "", "0", [], [0], {}, None]:
    print(repr(v), bool(v))

rows = []
if not rows:
    print("처리할 행이 없습니다")

result = None
print(result is None)
print(True and False, True or False, not True)
