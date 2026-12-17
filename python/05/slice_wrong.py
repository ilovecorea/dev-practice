# 문자열로 디코딩한 뒤 바이트 위치로 자르면, 한글 뒤 필드가 어긋난다
with open("partner_20261216.dat", encoding="euc-kr") as f:
    for line in f:
        if line[0] != "D":
            continue
        print(repr(line[23:33]), repr(line[33:34]), repr(line[34:47]))
