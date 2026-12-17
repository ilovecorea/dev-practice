import re

text = "[worker-1] retry [2/3]"
print("탐욕:", re.search(r"\[(.*)\]", text).group(1))
print("게으른:", re.search(r"\[(.*?)\]", text).group(1))
print("부정 문자 집합:", re.search(r"\[([^\]]*)\]", text).group(1))

msg = "tx=DP205 result=FAIL"
print("일반 문자열:", re.search("\bDP205\b", msg))
print("raw 문자열:", re.search(r"\bDP205\b", msg))
