# list, tuple, dict, set
branches = ["0101", "0102", "0103"]
branches.append("0104")
print(branches, len(branches), branches[-1], branches[1:3])

point = ("0101", 150000)
code, amt = point
print(code, amt)

totals = {"0101": 150000, "0102": 80000}
totals["0103"] = 20000
totals["0101"] += 5000
print(totals)
print(totals.get("0109"), totals.get("0109", 0), "0101" in totals)
for code, amt in totals.items():
    print(code, amt)

a = {"T1", "T2", "T3"}
b = {"T2", "T3", "T4"}
print(sorted(a & b), sorted(a - b), sorted(b - a), sorted(a | b))

print(totals["0109"])
