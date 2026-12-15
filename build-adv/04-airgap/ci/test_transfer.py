#!/usr/bin/env python3
"""반입 스크립트(export_assets.py, import_assets.py)를 Nexus 없이 확인한다.

Nexus의 REST API 가운데 두 스크립트가 쓰는 부분만 흉내 낸 작은 HTTP 서버를 띄운다.
  - GET /service/rest/v1/assets?repository=...  : 파일 목록. 한 번에 PAGE 개씩, continuationToken 으로 다음 쪽
  - GET /repository/<저장소>/<경로>               : 파일 내려받기
  - PUT /repository/<저장소>/<경로>               : 파일 올리기. 이미 있으면 409(ALLOW_ONCE 와 같은 동작)
인증 헤더가 없거나 틀리면 401, Content-Type 이 폼 형식이면 400을 돌려준다.

확인하는 것
  1) export_assets.py 가 여러 쪽의 목록을 끝까지 읽고, 체크섬 파일과 maven-metadata.xml 은 받지 않는다.
  2) import_assets.py 가 같은 경로로 올리고, 두 번째 실행에서는 모두 건너뛴다.
  3) 체크섬이 다르면 export_assets.py 가 멈춘다.
사용법: python3 -I ci/test_transfer.py <export_assets.py> <import_assets.py> <작업 폴더>
"""
import base64, hashlib, json, os, subprocess, sys, threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

PAGE = 3                      # 쪽 나누기를 확인하려고 실제 Nexus(100개)보다 작게 둔다
USER, PASSWORD = "ci-deploy", "test-only"
AUTH = "Basic " + base64.b64encode(f"{USER}:{PASSWORD}".encode()).decode()

# 저장소 이름 -> {경로: 내용}. 프록시 저장소 두 개에 Maven 저장소처럼 파일을 둔다.
repos = {
    "maven-central": {
        "org/junit/junit-bom/6.1.3/junit-bom-6.1.3.pom": b"<project>junit-bom</project>",
        "org/junit/junit-bom/6.1.3/junit-bom-6.1.3.pom.sha1": b"ignored",
        "org/apache/commons/commons-text/1.15.0/commons-text-1.15.0.pom": b"<project>text</project>",
        "org/apache/commons/commons-text/1.15.0/commons-text-1.15.0.jar": os.urandom(2048),
        "org/apache/commons/commons-text/maven-metadata.xml": b"<metadata/>",
        "org/apache/commons/commons-text/1.15.0/commons-text-1.15.0.jar.md5": b"ignored",
    },
    "gradle-plugins-proxy": {
        "org/example/plugin/1.0/plugin-1.0.module": b"{}",
        "org/example/plugin/1.0/plugin-1.0.pom": b"<project>plugin</project>",
    },
    "airgap-hosted": {},
}
WANT = sorted(p for r in ("maven-central", "gradle-plugins-proxy") for p in repos[r]
              if not p.endswith((".sha1", ".md5", "maven-metadata.xml")))
broken = set()                # 일부러 체크섬을 틀리게 알려 줄 경로


class Nexus(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def reply(self, code, body=b""):
        self.send_response(code)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def authorized(self):
        if self.headers.get("Authorization") != AUTH:
            self.reply(401, b"Unauthorized")
            return False
        return True

    def do_GET(self):
        if not self.authorized():
            return
        u = urlparse(self.path)
        if u.path == "/service/rest/v1/assets":
            q = parse_qs(u.query)
            repo = q["repository"][0]
            start = int(q.get("continuationToken", ["0"])[0])
            paths = sorted(repos[repo])
            items = []
            for p in paths[start:start + PAGE]:
                sha1 = hashlib.sha1(repos[repo][p]).hexdigest()
                if p in broken:
                    sha1 = "0" * 40
                items.append({"path": "/" + p,
                              "downloadUrl": f"http://{self.headers['Host']}/repository/{repo}/{p}",
                              "checksum": {"sha1": sha1}})
            nxt = start + PAGE
            token = str(nxt) if nxt < len(paths) else None
            self.reply(200, json.dumps({"items": items, "continuationToken": token}).encode())
            return
        parts = u.path.split("/", 3)          # ['', 'repository', '<저장소>', '<경로>']
        if len(parts) == 4 and parts[1] == "repository" and parts[3] in repos.get(parts[2], {}):
            self.reply(200, repos[parts[2]][parts[3]])
        else:
            self.reply(404)

    def do_PUT(self):
        if not self.authorized():
            return
        if self.headers.get("Content-Type", "").startswith("application/x-www-form-urlencoded"):
            self.reply(400, b"Unable to parse form content")
            return
        body = self.rfile.read(int(self.headers["Content-Length"]))
        _, _, repo, path = self.path.split("/", 3)
        if path in repos[repo]:
            self.reply(409, b"cannot be updated as asset already exists and redeploy is not allowed")
            return
        repos[repo][path] = body
        self.reply(201)


def run(script, *args):
    env = dict(os.environ, NEXUS_USER=USER, NEXUS_PASSWORD=PASSWORD)
    r = subprocess.run([sys.executable, "-I", script, *args], env=env,
                       capture_output=True, text=True)
    return r.returncode, (r.stdout + r.stderr).strip()


def check(cond, msg):
    if not cond:
        sys.exit("검사 실패: " + msg)
    print("  확인: " + msg)


def main():
    export_py, import_py, work = sys.argv[1:4]
    server = ThreadingHTTPServer(("127.0.0.1", 0), Nexus)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    base = f"http://127.0.0.1:{server.server_port}"
    out = os.path.join(work, "export")

    code, msg = run(export_py, base, out, "maven-central", "gradle-plugins-proxy")
    print("  export_assets.py: " + msg)
    check(code == 0, "export_assets.py 가 성공한다")
    got = sorted(os.path.relpath(os.path.join(r, f), out).replace(os.sep, "/")
                 for r, _, fs in os.walk(out) for f in fs)
    check(got == WANT, f"체크섬 파일과 maven-metadata.xml 을 빼고 {len(WANT)}개 파일을 받는다")
    check(msg.startswith(f"{len(WANT)}개 파일"), "받은 파일 개수를 출력한다")

    hosted = f"{base}/repository/airgap-hosted"
    code, msg = run(import_py, out, hosted)
    print("  import_assets.py 1회: " + msg)
    check(code == 0 and msg == f"올림 {len(WANT)}개, 건너뜀 0개", "처음에는 모든 파일을 올린다")
    code, msg = run(import_py, out, hosted)
    print("  import_assets.py 2회: " + msg)
    check(code == 0 and msg == f"올림 0개, 건너뜀 {len(WANT)}개", "두 번째에는 409를 받은 파일을 모두 건너뛴다")
    for p in WANT:
        src = next(repos[r][p] for r in ("maven-central", "gradle-plugins-proxy") if p in repos[r])
        check(repos["airgap-hosted"][p] == src, f"같은 경로, 같은 내용으로 올라간다: {p}")

    broken.add("org/junit/junit-bom/6.1.3/junit-bom-6.1.3.pom")
    code, msg = run(export_py, base, os.path.join(work, "export-broken"), "maven-central")
    print("  export_assets.py(체크섬 불일치): " + msg)
    check(code != 0 and "체크섬 불일치" in msg, "체크섬이 다르면 멈춘다")
    server.shutdown()


if __name__ == "__main__":
    main()
