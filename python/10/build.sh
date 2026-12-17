#!/bin/bash
# app 폴더와 의존 패키지(openpyxl, et_xmlfile)를 recon.pyz 하나로 묶는다
set -euo pipefail
rm -rf build && mkdir build
cp -r app/. build/
~/venv/recon/bin/pip install --no-index --find-links wheels \
    -r requirements.txt --target build --quiet
find build -name __pycache__ -prune -exec rm -rf {} +
python3 -m zipapp build -o recon.pyz -p "/usr/bin/env python3" --compress
ls -l recon.pyz
