"""거래 로그 한 줄의 정규식"""
import re

LINE = re.compile(
    r"(?P<ts>\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3}) "
    r"(?P<level>[A-Z]+) +\[(?P<thread>[^\]]+)\] "
    r"tx=(?P<tx>\w+) acct=(?P<acct>\d+) elapsed=(?P<ms>\d+)ms "
    r"result=(?P<result>\w+)(?: code=(?P<code>\w+))?"
)
