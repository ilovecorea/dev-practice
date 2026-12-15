import http.server, os, sys
ROOT = sys.argv[2]

class H(http.server.BaseHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'

    def _path(self):
        p = os.path.normpath(os.path.join(ROOT, self.path.lstrip('/')))
        if not p.startswith(ROOT):
            raise ValueError(self.path)
        return p

    def do_GET(self):
        p = self._path()
        if not os.path.isfile(p):
            self.send_response(404); self.send_header('Content-Length', '0'); self.end_headers(); return
        data = open(p, 'rb').read()
        self.send_response(200); self.send_header('Content-Length', str(len(data))); self.end_headers()
        self.wfile.write(data)

    def do_HEAD(self):
        p = self._path()
        self.send_response(200 if os.path.isfile(p) else 404); self.send_header('Content-Length', '0'); self.end_headers()

    def do_PUT(self):
        p = self._path()
        os.makedirs(os.path.dirname(p), exist_ok=True)
        n = int(self.headers.get('Content-Length', 0))
        open(p, 'wb').write(self.rfile.read(n))
        self.send_response(201); self.send_header('Content-Length', '0'); self.end_headers()

http.server.ThreadingHTTPServer(('127.0.0.1', int(sys.argv[1])), H).serve_forever()
