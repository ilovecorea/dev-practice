# 10편: Pinpoint 웹 서버의 API로 거래 목록과 호출 트리를 텍스트로 뽑는다.
# 사용법:
#   python3 pp.py list <시작 epoch ms> <끝 epoch ms>          거래 목록(시각, URI, 응답 시간, 예외 여부, traceId)
#   python3 pp.py trace <traceId> <collectorAcceptTime> <spanId> <agentId>   호출 트리
#   python3 pp.py pick <시작> <끝> <URI 일부, 끝에 $면 전체> <max|min|err>   조건에 맞는 거래 하나의 호출 트리
#   python3 pp.py sum <시작> <끝>       URI별 건수와 응답 시간, 커넥션 대기, SQL 실행 시간의 평균
import json, sys, urllib.parse, urllib.request
WEB = "http://localhost:18088/api"
BASE = {"serviceName": "trouble-practice", "application": "trouble-app", "serviceTypeName": "JAVA"}

def get(path, **q):
    with urllib.request.urlopen(WEB + path + "?" + urllib.parse.urlencode(q)) as r:
        return json.load(r)

def rows(frm, to):
    d = get("/heatmap/drag", **BASE, **{"from": frm, "to": to, "x1": frm, "x2": to, "y1": 0, "y2": 600000})
    return sorted(d["metadata"], key=lambda m: m["startTime"])

def tx_list(frm, to):
    for m in rows(frm, to):
        print(m["startTime"], m["application"], m["elapsed"], m["exception"], m["traceId"], m["collectorAcceptTime"], m["spanId"], m["agentId"])

def trace(tid, ts, span, agent):
    d = get("/transaction/trace", traceId=tid, focusTimestamp=ts, spanId=span, agentId=agent)
    idx = d["callStackIndex"]
    print(f"{'Method':<48} {'Exec':>6} {'Gap':>6} {'Self':>6}  Class  Argument")
    for r in d["callStack"]:
        if not r[idx["isMethod"]] and not r[idx["hasException"]] and r[idx["title"]] not in ("SQL", "SQL-BindValue", "http.status.code"):
            continue
        tab = "  " * r[idx["tab"]]
        title, arg = r[idx["title"]], r[idx["arguments"]] or ""
        if r[idx["isMethod"]]:
            name = f"{tab}{title}"
            name = name if len(name) <= 48 else name[:45] + "..."
            print(f"{name:<48} {r[idx['elapsedTime']]!s:>6} {r[idx['gap']]!s:>6} {r[idx['executionMilliseconds']]!s:>6}  {r[idx['simpleClassName']]}  {arg[:60]}")
        else:
            print(f"{tab}{title}: {arg[:150]}")

def breakdown(m):
    d = get("/transaction/trace", traceId=m["traceId"], focusTimestamp=m["collectorAcceptTime"], spanId=m["spanId"], agentId=m["agentId"])
    idx = d["callStackIndex"]; conn = sql = 0
    for r in d["callStack"]:
        if not r[idx["isMethod"]]:
            continue
        t = r[idx["title"]]
        if t.startswith("getConnection"):
            conn += r[idx["elapsedTime"]]
        elif t.startswith(("executeQuery", "executeUpdate", "execute(")):
            sql += r[idx["elapsedTime"]]
    return conn, sql

if sys.argv[1] == "sum":
    agg = {}
    for m in rows(int(sys.argv[2]), int(sys.argv[3])):
        c, q = breakdown(m)
        a = agg.setdefault(m["application"], [])
        a.append((m["elapsed"], c, q, m["exception"]))
    print(f"{'URI':<28} {'건수':>4} {'응답 평균':>9} {'최대':>7} {'커넥션 대기':>10} {'SQL 실행':>8} {'예외':>4}")
    for u, a in agg.items():
        n = len(a)
        print(f"{u:<28} {n:>4} {sum(x[0] for x in a)/n:>9.0f} {max(x[0] for x in a):>7} {sum(x[1] for x in a)/n:>10.0f} {sum(x[2] for x in a)/n:>8.0f} {sum(1 for x in a if x[3]):>4}")
elif sys.argv[1] == "list":
    tx_list(int(sys.argv[2]), int(sys.argv[3]))
elif sys.argv[1] == "pick":
    key = sys.argv[4]  # 끝에 $를 붙이면 URI 전체가 같은 것만 고른다
    ms = [m for m in rows(int(sys.argv[2]), int(sys.argv[3]))
          if (m["application"] == key[:-1] if key.endswith("$") else key in m["application"])]
    how = sys.argv[5]
    if how == "err":
        ms = [m for m in ms if m["exception"]]
    m = max(ms, key=lambda m: m["elapsed"]) if how != "min" else min(ms, key=lambda m: m["elapsed"])
    print("#", m["application"], m["elapsed"], "ms", m["traceId"])
    trace(m["traceId"], m["collectorAcceptTime"], m["spanId"], m["agentId"])
else:
    trace(*sys.argv[2:6])
