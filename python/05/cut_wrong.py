raw = "ABC상사물산".encode("euc-kr")
print(len(raw), "바이트")
print(raw[:10].decode("euc-kr"))
