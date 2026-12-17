# 함수: 기본값, 키워드 인자, 가변 인자, 여러 값 돌려주기
def fee(amount, rate=0.001, minimum=500):
    return max(int(amount * rate), minimum)


print(fee(1000000), fee(1000000, rate=0.002), fee(amount=100, minimum=0))


def show(*amounts, **opts):
    print(amounts, opts)


show(100, 200, unit="원", sep=",")


def stats(nums):
    return min(nums), max(nums), sum(nums) / len(nums)


lo, hi, avg = stats([1000, 2500, 4000])
print(lo, hi, avg)
print(stats([1000, 2500, 4000]))

fee()
