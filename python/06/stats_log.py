import statistics
from collections import defaultdict

from logpat import LINE
from pct import percentile

elapsed = defaultdict(list)
with open("app.log", encoding="utf-8") as f:
    for line in f:
        m = LINE.fullmatch(line.rstrip("\n"))
        if m:
            elapsed[m["tx"]].append(int(m["ms"]))

print(f"{'tx':<6}{'count':>7}{'mean':>8}{'median':>8}{'p95':>6}{'p99':>6}{'max':>6}")
for tx in sorted(elapsed):
    v = elapsed[tx]
    print(f"{tx:<6}{len(v):>7,}{statistics.mean(v):>8.1f}{statistics.median(v):>8}"
          f"{percentile(v, 95):>6}{percentile(v, 99):>6}{max(v):>6}")
