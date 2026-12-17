from collections import Counter, defaultdict

from logpat import LINE

levels, codes, per_minute = Counter(), Counter(), Counter()
fails = defaultdict(list)
with open("app.log", encoding="utf-8") as f:
    for line in f:
        m = LINE.fullmatch(line.rstrip("\n"))
        if not m:
            continue
        levels[m["level"]] += 1
        per_minute[m["ts"][:16]] += 1          # "2026-12-16 09:00" 까지
        if m["result"] == "FAIL":
            codes[(m["tx"], m["code"])] += 1
            fails[m["code"]].append(m["ts"][11:19])

print("레벨:", levels)
print("실패 상위:", codes.most_common(3))
for code in sorted(fails):
    times = fails[code]
    print(code, len(times), "건, 처음", times[0], "마지막", times[-1])
print("분당 건수 상위:", per_minute.most_common(3))
print("분당 건수 하위:", per_minute.most_common()[-3:])
