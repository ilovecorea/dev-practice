from collections import Counter

from logpat import LINE

kinds = Counter()
others = []
with open("app.log", encoding="utf-8") as f:
    for no, line in enumerate(f, 1):
        line = line.rstrip("\n")
        m = LINE.fullmatch(line)
        if m:
            kinds["거래"] += 1
            if no == 1:
                print(m.groupdict())
        elif line.startswith("\tat ") or line.startswith("java."):
            kinds["스택"] += 1
        else:
            kinds["기타"] += 1
            others.append((no, line))

print(kinds)
for no, line in others:
    print(no, line)
