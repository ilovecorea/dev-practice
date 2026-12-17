import statistics

from logpat import LINE
from pct import percentile

v = []
with open("app.log", encoding="utf-8") as f:
    for line in f:
        m = LINE.fullmatch(line.rstrip("\n"))
        if m and m["tx"] == "DP205":
            v.append(int(m["ms"]))

print("건수", len(v))
for method in ("exclusive", "inclusive"):
    q = statistics.quantiles(v, n=100, method=method)
    print(method, "p95", q[94], "p99", q[98])
print("nearest-rank p95", percentile(v, 95), "p99", percentile(v, 99))
print("3000ms 이상", sum(1 for x in v if x >= 3000), "건")
