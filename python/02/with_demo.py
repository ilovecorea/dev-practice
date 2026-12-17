# with 문으로 파일 닫기
with open("sample.txt", "w", encoding="utf-8") as f:
    f.write("첫 줄\n둘째 줄\n")
print("쓰기 후 닫힘:", f.closed)

with open("sample.txt", encoding="utf-8") as f:
    for line in f:
        print(line.rstrip("\n"))

try:
    with open("sample.txt", encoding="utf-8") as f:
        raise RuntimeError("처리 중 오류")
except RuntimeError as e:
    print("오류:", e, "/ 닫힘:", f.closed)
