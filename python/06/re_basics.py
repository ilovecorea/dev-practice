import re

line = ("2026-12-16 09:00:40.020 ERROR [worker-1] tx=DP205 acct=110120014260 "
        "elapsed=3012ms result=FAIL code=E1003")

print("1", re.match(r"\d{4}-\d{2}-\d{2}", line))
print("2", re.match(r"ERROR", line))
print("3", re.search(r"ERROR", line))
print("4", re.fullmatch(r"E\d{4}", "E1003"), re.fullmatch(r"E\d{4}", "E1003x"))

m = re.search(r"elapsed=(\d+)ms", line)
print("5", m.group(0), m.group(1), int(m.group(1)) + 1)
print("6", re.findall(r"(\w+)=(\S+)", line))
