#!/usr/bin/env python3
"""Nexus 저장소의 파일을 내려받아 폴더에 저장한다. 체크섬 파일과 maven-metadata.xml은 받지 않는다."""
# 인터넷망 Nexus의 프록시 저장소에 모인 파일을 반입용 폴더로 내려받는다.
# 사용법: python3 export_assets.py <Nexus 주소> <저장할 폴더> <저장소 이름...>
# 계정은 환경 변수 NEXUS_USER, NEXUS_PASSWORD 에서 읽는다. 프록시 저장소마다 읽기 권한이 필요하다.
# Python 표준 라이브러리만 쓴다.
import base64, hashlib, json, os, sys, urllib.parse, urllib.request

base, out = sys.argv[1], sys.argv[2]          # 예: http://localhost:8081  ./export
repos = sys.argv[3:]                          # 예: maven-central egovframe-proxy
# 모든 요청에 붙이는 Basic 인증 헤더
auth = "Basic " + base64.b64encode(
    f"{os.environ['NEXUS_USER']}:{os.environ['NEXUS_PASSWORD']}".encode()).decode()

def get(url):
    """인증 헤더를 붙여 GET 요청을 보내고 응답 본문을 돌려준다."""
    req = urllib.request.Request(url, headers={"Authorization": auth})
    with urllib.request.urlopen(req) as r:
        return r.read()

# 폐쇄망 Nexus의 호스티드 저장소가 파일을 받으면 체크섬과 메타데이터를 직접 만들므로 받지 않는다.
skip = (".sha1", ".sha256", ".sha512", ".md5", "maven-metadata.xml")
count = size = 0
for repo in repos:
    token = None
    # Assets API는 목록을 한 번에 100개씩 돌려주고, 다음 페이지는 continuationToken 으로 읽는다.
    while True:
        q = {"repository": repo}
        if token:
            q["continuationToken"] = token
        page = json.loads(get(f"{base}/service/rest/v1/assets?{urllib.parse.urlencode(q)}"))
        for a in page["items"]:
            # Assets API의 path 는 / 로 시작하므로 지운다. 지우지 않으면 루트(/)에 쓰려다 실패한다.
            path = a["path"].lstrip("/")
            if path.endswith(skip):
                continue
            data = get(a["downloadUrl"])
            # 받은 파일의 SHA-1이 Nexus가 알려 준 값과 다르면 멈춘다.
            if hashlib.sha1(data).hexdigest() != a["checksum"]["sha1"]:
                sys.exit(f"체크섬 불일치: {path}")
            # 저장소와 같은 경로로 저장한다.
            dest = os.path.join(out, path)
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            with open(dest, "wb") as f:
                f.write(data)
            count += 1
            size += len(data)
        token = page["continuationToken"]
        if not token:
            break
print(f"{count}개 파일, {size / 1024 / 1024:.1f} MB")
