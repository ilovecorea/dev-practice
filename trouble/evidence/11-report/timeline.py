# 11편: incident.sh 가 남긴 파일을 시각 순서로 합쳐 장애 타임라인 초안을 만든다.
# 사용법: python3 evidence/11-report/timeline.py evidence/11-report/<폴더 이름>
import sys, os, re
d = sys.argv[1]
rows = []
def add(t, src, msg): rows.append((t, src, msg))

for line in open(os.path.join(d, "events.txt")):          # 운영자가 한 일
    t, msg = line.rstrip("\n").split(" ", 1); add(t, "조치", msg)

prev = None                                               # 감시용 요청: 상태가 바뀐 시각만 남긴다
for line in open(os.path.join(d, "probe.txt")):
    t, _, code, sec = line.split()
    ok = code == "200" and float(sec) < 1
    if ok != prev:
        add(t, "감시", ("정상" if ok else "실패 또는 지연") + f" (응답 {code}, {float(sec):.1f}초)")
    prev = ok

seen = set()                                              # 지표: 처음 나타난 순간만 남긴다
for line in open(os.path.join(d, "metrics.txt")):
    t, act, pend, busy = line.split()
    if act == "5" and "full" not in seen: seen.add("full"); add(t, "지표", "커넥션 5개 모두 사용 중")
    if pend not in ("0", "-") and "pend" not in seen: seen.add("pend"); add(t, "지표", f"커넥션 대기 {pend}건 발생")
    if busy == "20" and "busy" not in seen: seen.add("busy"); add(t, "지표", "작업 스레드 20개 모두 사용 중")
    if act == "-" and "miss" not in seen: seen.add("miss"); add(t, "지표", "지표 조회 실패(2초 안에 응답 없음)")
    if act == "-": seen.add("missing")
    if act != "-" and "missing" in seen and "back" not in seen: seen.add("back"); add(t, "지표", "지표 조회 다시 성공")

first = min(r[0] for r in rows)                           # 앱 로그: 이번 실행 시간대의 오류를 예외별로 묶는다
last = max(r[0] for r in rows)
errs = {}
for line in open(os.path.join(d, "app-errors.txt"), errors="replace"):
    m = re.match(r"\d{4}-\d\d-\d\dT(\d\d:\d\d:\d\d)\.\d+\+09:00\s+(\w+).*?(\w+Exception)", line)
    if m and first <= m.group(1) <= last:
        errs.setdefault(m.group(3), []).append(m.group(1))
for ex, ts in errs.items():
    add(min(ts), "앱 로그", f"{ex} 처음 기록(모두 {len(ts)}건)")
    if len(ts) > 1: add(max(ts), "앱 로그", f"{ex} 마지막 기록")

codes = {}                                                # 이체 결과 집계
for line in open(os.path.join(d, "transfer.txt")):
    t, _, n, code, sec = line.split(); codes.setdefault(code, []).append(float(sec))

for t, src, msg in sorted(rows):
    print(f"{t}  {src:<5} {msg}")
print()
for c, v in sorted(codes.items()):
    print(f"이체 응답 {c}: {len(v)}건, 최소 {min(v):.1f}초, 최대 {max(v):.1f}초")
