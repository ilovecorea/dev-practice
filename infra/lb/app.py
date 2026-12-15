# 시험용 WAS: 어느 서버가 응답했는지, 세션이 유지되는지 보여 준다
import os, time, uuid, socket
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from http.cookies import SimpleCookie

NAME = socket.gethostname()
SESSIONS = {}  # 세션은 이 프로세스의 메모리에만 있다

class H(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/health":
            return self.reply(200, "OK\n")
        if self.path.startswith("/slow"):
            time.sleep(5)
        c = SimpleCookie(self.headers.get("Cookie", ""))
        sid = c["SID"].value if "SID" in c else None
        if sid not in SESSIONS:
            sid = uuid.uuid4().hex[:8]
            SESSIONS[sid] = 0
        SESSIONS[sid] += 1
        body = (f"server={NAME} sid={sid} count={SESSIONS[sid]} "
                f"client={self.client_address[0]} xff={self.headers.get('X-Forwarded-For', '-')}\n")
        self.reply(200, body, {"Set-Cookie": f"SID={sid}; Path=/"})

    def reply(self, code, body, headers={}):
        b = body.encode()
        self.send_response(code)
        for k, v in headers.items():
            self.send_header(k, v)
        self.send_header("Content-Length", str(len(b)))
        self.end_headers()
        self.wfile.write(b)

    def log_message(self, *a):
        pass

ThreadingHTTPServer(("", 8080), H).serve_forever()
