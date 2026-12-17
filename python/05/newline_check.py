import csv

# 엑셀에서 셀 안에 줄을 바꾼 CSV처럼, 따옴표 안에 CRLF가 든 파일을 만든다
with open("multi.csv", "wb") as f:
    f.write('id,memo\r\n1,"첫 줄\r\n둘째 줄"\r\n2,보통\r\n'.encode("utf-8"))

for nl in (None, ""):
    with open("multi.csv", encoding="utf-8", newline=nl) as f:
        print(f"newline={nl!r}:", list(csv.reader(f)))
