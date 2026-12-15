"""거래를 넣고 커밋한다. 커밋 응답을 받은 거래 번호만 /tmp/committed.txt 에 기록한다.
사용법: python /writer.py <DB 주소> <초> [동시 접속 수, 기본 1]
"""
import sys, time, datetime, threading, psycopg

host, seconds = sys.argv[1], float(sys.argv[2])
workers = int(sys.argv[3]) if len(sys.argv) > 3 else 1
now = lambda: datetime.datetime.now().strftime("%H:%M:%S.%f")[:-3]
end = time.time() + seconds
committed, lat, errors = [], [], []
lock = threading.Lock()

def work():
    try:
        with psycopg.connect(host=host, user="postgres", dbname="postgres", connect_timeout=3) as conn:
            while time.time() < end:
                t0 = time.perf_counter()
                tx_id = conn.execute("INSERT INTO tx(amount) VALUES (1000) RETURNING id").fetchone()[0]
                conn.commit()                      # 커밋 응답을 받은 뒤에만 기록한다
                with lock:
                    committed.append(tx_id)
                    lat.append((time.perf_counter() - t0) * 1000)
    except Exception as e:
        with lock:
            errors.append(f"{type(e).__name__}: {str(e).splitlines()[0]}")

threads = [threading.Thread(target=work) for _ in range(workers)]
for t in threads: t.start()
for t in threads: t.join()
with open("/tmp/committed.txt", "w") as f:
    f.write("\n".join(map(str, committed)))
if errors:
    print(f"{now()} 오류 {errors[0]} (접속 {len(errors)}개)")
avg = sum(lat) / len(lat) if lat else 0
print(f"{now()} 커밋 응답 {len(committed)}건, 가장 큰 거래 번호 {max(committed) if committed else '-'}, 평균 커밋 시간 {avg:.1f}ms")
