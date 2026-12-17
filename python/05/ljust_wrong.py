for name in ("김민수", "ABC상사물산"):
    field = name.ljust(10)
    print(repr(field), len(field), "문자", len(field.encode("euc-kr")), "바이트")
