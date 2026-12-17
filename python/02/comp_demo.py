# 컴프리헨션
texts = ["1000", "2500", "-300", "4000"]
nums = [int(t) for t in texts]
print(nums)
print([n for n in nums if n > 0])
print(sum(n for n in nums if n < 0))

rows = [("110-01", 1000), ("110-02", 2500), ("110-01", 700)]
print({acct: amt for acct, amt in rows})
print(sorted({acct for acct, _ in rows}))
