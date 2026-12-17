"""원장 파일과 기관 파일을 읽어 같은 형식의 레코드로 바꾼다."""
import csv
from collections import namedtuple
from decimal import Decimal, InvalidOperation

# 대조에 쓰는 공통 레코드: 두 파일을 모두 이 형식으로 바꾼 뒤 비교한다.
Rec = namedtuple("Rec", "key date account amount status where")

LEDGER_STATUS = {"OK": "정상", "CANCEL": "취소"}
PARTNER_STATUS = {"00": "정상", "01": "취소"}


def norm_key(text):
    """거래번호: 앞뒤 공백을 지우고 대문자로 맞춘다."""
    return text.strip().upper()


def norm_date(text, where):
    """날짜: YYYYMMDD와 YYYY-MM-DD를 모두 YYYYMMDD로 맞춘다."""
    value = text.strip().replace("-", "")
    if len(value) != 8 or not value.isdigit():
        raise ValueError(f"{where}: 날짜 형식 오류 {text!r}")
    return value


def norm_account(text):
    """계좌번호: 하이픈과 공백을 지운다."""
    return text.replace("-", "").strip()


def norm_amount(text, where):
    """금액: 앞의 0과 공백이 있어도 Decimal로 바꾼다."""
    try:
        return Decimal(text.strip())
    except InvalidOperation:
        raise ValueError(f"{where}: 금액 형식 오류 {text!r}") from None


def norm_status(text, table, where):
    """상태: 파일마다 다른 코드를 '정상', '취소'로 맞춘다."""
    try:
        return table[text.strip().upper()]
    except KeyError:
        raise ValueError(f"{where}: 알 수 없는 상태 {text!r}") from None


def read_ledger(path):
    """원장 CSV(UTF-8, 헤더 있음)를 한 줄씩 Rec로 바꿔 돌려준다."""
    with open(path, encoding="utf-8", newline="") as f:
        for no, row in enumerate(csv.DictReader(f), 2):  # 1번째 줄은 헤더
            where = f"{path}:{no}"
            yield Rec(
                norm_key(row["tx_id"]),
                norm_date(row["tx_date"], where),
                norm_account(row["account"]),
                norm_amount(row["amount"], where),
                norm_status(row["status"], LEDGER_STATUS, where),
                where,
            )


def read_partner(path):
    """기관 파일(CP949, | 구분, 헤더 있음)을 한 줄씩 Rec로 바꿔 돌려준다."""
    with open(path, encoding="cp949", newline="") as f:
        next(f)  # 헤더
        for no, line in enumerate(f, 2):
            where = f"{path}:{no}"
            fields = line.rstrip("\r\n").split("|")
            if len(fields) != 6:
                raise ValueError(f"{where}: 필드 수 {len(fields)}개, 6개여야 함")
            tx_id, tx_date, account, amount, status, _memo = fields
            yield Rec(
                norm_key(tx_id),
                norm_date(tx_date, where),
                norm_account(account),
                norm_amount(amount, where),
                norm_status(status, PARTNER_STATUS, where),
                where,
            )
