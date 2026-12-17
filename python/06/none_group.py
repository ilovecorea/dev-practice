import re

line = "2026-12-16 09:28:44.9"
ms = re.search(r"elapsed=(\d+)ms", line).group(1)
