# EUC-KR(KS X 1001 완성형)에 없는 한글을 두 인코딩으로 바꿔 본다
name = "똠방각하"
for enc in ("euc-kr", "cp949"):
    raw = name.encode(enc)
    print(enc, len(raw), "바이트", raw)
print(name.encode("cp949").decode("euc-kr"))
