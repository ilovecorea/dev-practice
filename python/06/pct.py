import math


def percentile(values, p):
    """nearest-rank 방식 백분위수: 정렬했을 때 ceil(p/100*n)번째 값"""
    data = sorted(values)
    k = max(1, math.ceil(p / 100 * len(data)))
    return data[k - 1]
