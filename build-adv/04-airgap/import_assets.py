#!/usr/bin/env python3
"""폴더의 파일을 Nexus 호스티드 저장소에 같은 경로로 올린다. 이미 있는 파일은 건너뛴다."""
# 반입한 폴더를 폐쇄망 Nexus의 호스티드 저장소(예: airgap-hosted)에 올린다.
# 사용법: python3 import_assets.py <폴더> <호스티드 저장소 주소>
# 계정은 환경 변수 NEXUS_USER, NEXUS_PASSWORD 에서 읽는다. 저장소의 add, edit, read 권한이 필요하다.
# Python 표준 라이브러리만 쓴다.
import base64, os, sys, urllib.error, urllib.request

src, url = sys.argv[1], sys.argv[2].rstrip("/")   # 예: ./export  http://localhost:8081/repository/airgap-hosted
auth = "Basic " + base64.b64encode(
    f"{os.environ['NEXUS_USER']}:{os.environ['NEXUS_PASSWORD']}".encode()).decode()

done = skipped = 0
for root, _, files in os.walk(src):
    for name in sorted(files):
        full = os.path.join(root, name)
        # 폴더 안의 상대 경로가 곧 저장소 안의 경로다.
        path = os.path.relpath(full, src).replace(os.sep, "/")
        with open(full, "rb") as f:
            # Content-Type 을 지정하지 않으면 Python이 폼 데이터 형식으로 보내고 Nexus가 400을 돌려준다.
            req = urllib.request.Request(f"{url}/{path}", data=f.read(), method="PUT",
                                         headers={"Authorization": auth,
                                                  "Content-Type": "application/octet-stream"})
        try:
            urllib.request.urlopen(req).close()
            done += 1
        except urllib.error.HTTPError as e:
            # 409는 배포 정책 ALLOW_ONCE 가 이미 있는 파일을 덮어쓰지 못하게 막은 응답이다.
            # 이미 올린 파일이므로 건너뛴 파일로 센다. 다른 오류는 멈춘다.
            if e.code != 409:
                sys.exit(f"{e.code} {path}")
            skipped += 1
print(f"올림 {done}개, 건너뜀 {skipped}개")
