#!/usr/bin/env python3
"""대조 실습용 원장 파일과 기관 파일을 만든다.

원장: ledger_YYYYMMDD.csv (UTF-8, 쉼표 구분, 헤더 있음)
기관: partner_YYYYMMDD.txt (CP949, | 구분, CRLF, 헤더 있음, 순서 섞음)
--clean 을 주면 두 파일의 내용이 서로 맞게 만든다.
"""
import argparse
import random
from datetime import datetime, timedelta

STATUS_CODE = {"OK": "00", "CANCEL": "01"}
MEMOS = ["이체", "입금", "출금", "자동이체", "급여"]


def main():
    p = argparse.ArgumentParser(description="대조 실습용 파일을 만든다.")
    p.add_argument("date", help="기준일(YYYYMMDD)")
    p.add_argument("--count", type=int, default=1000, help="원장 거래 건수(기본 1000)")
    p.add_argument("--clean", action="store_true", help="차이 없이 만든다")
    args = p.parse_args()

    random.seed(int(args.date) + args.count)  # 같은 인자면 같은 파일이 나온다
    day = datetime.strptime(args.date, "%Y%m%d")
    n = args.count
    ledger = []
    for i in range(1, n + 1):
        tx_id = f"T{day:%y%m%d}{i:07d}"
        account = f"110-{random.randint(100, 999)}-{random.randint(0, 999999):06d}"
        amount = random.randint(1, 5000) * 100
        status = "CANCEL" if random.random() < 0.02 else "OK"
        ledger.append([tx_id, args.date, account, amount, status])

    partner = [list(r) for r in ledger]
    if not args.clean:
        partner[14][3] -= 1000           # 금액 다름: 15번째 거래
        partner[299][3] *= 10            # 금액 다름: 300번째 거래(자릿수 오류)
        partner[41][4] = "CANCEL" if ledger[41][4] == "OK" else "OK"  # 상태 다름: 42번째 거래
        partner.append(list(partner[99]))  # 기관 중복: 100번째 거래를 두 번
        del partner[n - 3]               # 원장에만 있음: 끝에서 세 번째 거래
        del partner[6]                   # 원장에만 있음: 7번째 거래
        prev = f"{day - timedelta(days=1):%Y%m%d}"
        partner.append([f"T{day:%y%m%d}9000001", args.date, "110-555-000001", 31000, "OK"])  # 기관에만 있음
        partner.append([f"T{prev[2:]}0099999", prev, "110-555-000002", 52000, "OK"])         # 기준일이 다른 거래
    random.shuffle(partner)

    with open(f"ledger_{args.date}.csv", "w", encoding="utf-8", newline="") as f:
        f.write("tx_id,tx_date,account,amount,status\n")
        for r in ledger:
            f.write(",".join(map(str, r)) + "\n")

    with open(f"partner_{args.date}.txt", "w", encoding="cp949", newline="") as f:
        f.write("거래번호|거래일자|계좌번호|금액|상태|적요\r\n")
        for tx_id, d, account, amount, status in partner:
            fields = [
                f"{tx_id:<18}",                          # 뒤를 공백으로 채운다
                f"{d[:4]}-{d[4:6]}-{d[6:]}",             # YYYY-MM-DD
                account.replace("-", ""),                # 하이픈 없음
                f"{amount:012d}",                        # 앞을 0으로 채운다
                STATUS_CODE[status],                     # 00 정상, 01 취소
                random.choice(MEMOS),
            ]
            f.write("|".join(fields) + "\r\n")

    print(f"ledger_{args.date}.csv {len(ledger)}건, partner_{args.date}.txt {len(partner)}건")


if __name__ == "__main__":
    main()
