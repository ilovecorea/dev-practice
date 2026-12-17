# 쉼표로 직접 나누면 따옴표 안의 쉼표에서 필드가 어긋난다
with open("trades.csv", encoding="utf-8") as f:
    for line in f:
        fields = line.rstrip("\n").split(",")
        print(len(fields), fields)
