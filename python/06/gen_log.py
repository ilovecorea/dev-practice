#!/usr/bin/env python3
"""실습용 거래 로그를 만든다. 같은 seed면 언제 실행해도 같은 로그가 나온다."""
import gzip
import random
from datetime import datetime, timedelta

TX = {"DP101": 30, "DP102": 40, "DP205": 120, "DP301": 15}   # 거래 코드: 응답 시간 기준값(ms)
STACK = {
    "E1003": ["java.net.SocketTimeoutException: Read timed out",
              "\tat com.example.ext.Client.call(Client.java:88)",
              "\tat com.example.tx.Transfer.run(Transfer.java:41)"],
    "E9999": ["java.lang.NullPointerException: null",
              "\tat com.example.tx.Deposit.post(Deposit.java:57)"],
}


def make(day, seed, count):
    rnd = random.Random(seed)
    t = datetime.strptime(day + " 09:00:00", "%Y-%m-%d %H:%M:%S")
    lines = []
    for i in range(count):
        t += timedelta(milliseconds=rnd.randint(50, 1100))
        ts = t.strftime("%Y-%m-%d %H:%M:%S.") + f"{t.microsecond // 1000:03d}"
        if i % 500 == 499:                       # 형식이 다른 줄
            lines.append(f"{ts} INFO  [main] checkpoint processed={i + 1}")
            continue
        tx = rnd.choice(list(TX))
        ms = int(rnd.lognormvariate(0, 0.6) * TX[tx])
        level, result, code = "INFO ", "OK", ""
        r = rnd.random()
        if tx == "DP205" and r < 0.03:
            level, result, code, ms = "ERROR", "FAIL", "E1003", 3000 + rnd.randint(0, 20)
        elif tx == "DP102" and r < 0.05:
            level, result, code = "WARN ", "FAIL", "E2001"
        elif r > 0.998:
            level, result, code = "ERROR", "FAIL", "E9999"
        elif ms >= 1000:
            level = "WARN "
        acct = f"1101200{rnd.randint(0, 99999):05d}"
        line = (f"{ts} {level} [worker-{rnd.randint(1, 4)}] tx={tx} acct={acct} "
                f"elapsed={ms}ms result={result}")
        lines.append(line + (f" code={code}" if code else ""))
        lines += STACK.get(code, [])
    lines.append(t.strftime("%Y-%m-%d %H:%M:%S.") + "9")   # 끊긴 마지막 줄
    return "\n".join(lines) + "\n"


with open("app.log", "w", encoding="utf-8") as f:
    f.write(make("2026-12-16", 20261216, 3000))
with gzip.open("app.log.2026-12-15.gz", "wt", encoding="utf-8") as f:
    f.write(make("2026-12-15", 20261215, 2000))
