# Traceback 읽기
def to_amount(row):
    return int(row.split(",")[2])


def load(rows):
    return [to_amount(r) for r in rows]


rows = ["0101,A,1000", "0102,B,1500원", "0103,C"]
print(load(rows))
