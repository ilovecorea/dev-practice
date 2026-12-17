"""두 CSV 파일을 거래 번호로 대조한다."""
import csv
from decimal import Decimal


def read_amounts(path, key="tx_id", value="amount"):
    """CSV 파일을 읽어 {거래 번호: 금액} 사전을 돌려준다."""
    result = {}
    with open(path, newline="", encoding="utf-8") as f:
        for row in csv.DictReader(f):
            k = row[key].strip()
            if k in result:
                raise ValueError("거래 번호 중복: %s" % k)
            result[k] = Decimal(row[value].strip())
    return result


def compare(a, b):
    """한쪽에만 있는 키와 금액이 다른 키를 정렬해 돌려준다."""
    only_a = sorted(a.keys() - b.keys())
    only_b = sorted(b.keys() - a.keys())
    diff = sorted(k for k in a.keys() & b.keys() if a[k] != b[k])
    return only_a, only_b, diff
