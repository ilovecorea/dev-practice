#!/bin/sh
# SpotBugs 결과(XML)의 발견 항목을 CWE 번호로 두 진단 기준에 맞춰 본다.
# 사용법: sh criteria/classify.sh build/reports/spotbugs/main.xml
awk -F'|' '
  FNR == NR { if ($0 !~ /^#/) { kr[$1] = $2; ow[$1] = $3 }; next }
  /<BugInstance / {
    match($0, /type="[^"]*"/);     type = substr($0, RSTART + 6, RLENGTH - 7)
    match($0, /priority="[0-9]"/); pri  = substr($0, RSTART + 10, 1)
    cwe = "-"
    if (match($0, /cweid="[0-9]*"/)) cwe = substr($0, RSTART + 7, RLENGTH - 8)
    loc = ""; done = 0
  }
  /<SourceLine / && (loc == "" || /primary="true"/) && !done {
    match($0, /sourcefile="[^"]*"/); f = substr($0, RSTART + 12, RLENGTH - 13)
    match($0, /start="[0-9]*"/);     l = substr($0, RSTART + 7, RLENGTH - 8)
    loc = f ":" l
    if ($0 ~ /primary="true"/) done = 1
  }
  /<\/BugInstance>/ {
    k = (cwe in kr) ? kr[cwe] : "기준표에 없음"
    o = (cwe in ow) ? ow[cwe] : "기준표에 없음"
    if (cwe == "-") { k = "CWE 없음"; o = "CWE 없음" }
    c = (cwe == "-") ? "-" : "CWE-" cwe
    printf "%s|%s|%s|%s|%s|%s\n", pri, type, c, loc, k, o
  }
' criteria/cwe-map.txt "$1" | sort
