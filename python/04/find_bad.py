import sys

data = open(sys.argv[1], "rb").read()
try:
    data.decode(sys.argv[2])
    print("문제없음")
except UnicodeDecodeError as e:
    line_no = data.count(b"\n", 0, e.start) + 1
    line_start = data.rfind(b"\n", 0, e.start) + 1
    line_end = data.find(b"\n", e.start)
    print(f"{e.start}번째 바이트, {line_no}번째 줄: {e.reason}")
    print(data[line_start:line_end])
