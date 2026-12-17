# 원장 CSV와 기관 고정 길이 파일을 거래 번호로 대사한다.
# 사용: awk -v bizdate=YYYYMMDD -f recon.awk 원장파일 기관파일
BEGIN { FS = " *, *" }

# 첫 번째 파일(원장): 헤더와 취소 거래를 빼고 거래 번호별 금액을 모은다.
FNR == NR {
    if (FNR == 1) next
    if (toupper($4) != "OK") next
    led[$1] = $3; lid[++ln] = $1; ls += $3
    next
}

# 두 번째 파일(기관): 헤더, 데이터, 트레일러 레코드를 나눠 읽는다.
/^H/ { hdate = substr($0, 2, 8); next }
/^D/ {
    id = substr($0, 2, 10); amt = substr($0, 12, 13) + 0
    if (!(id in cnt)) pid[++pk] = id
    cnt[id]++; par[id] = amt; pn++; ps += amt
    next
}
/^T/ { tn = substr($0, 2, 7) + 0; ts = substr($0, 9, 15) + 0 }

END {
    print "구분   건수         금액"
    printf "원장 %6d %12d\n", ln, ls
    printf "기관 %6d %12d\n", pn, ps
    printf "차이 %6d %12d\n", ln - pn, ls - ps
    bad = 0
    if (hdate != bizdate) { print "[헤더 날짜 다름] " hdate; bad++ }
    if (tn != pn || ts != ps) { print "[트레일러 불일치] " tn "건 " ts "원"; bad++ }
    for (i = 1; i <= ln; i++) {
        id = lid[i]
        if (!(id in cnt)) { print "[원장에만 있음] " id " " led[id]; bad++ }
        else if (led[id] != par[id]) { print "[금액 불일치] " id " 원장 " led[id] " 기관 " par[id]; bad++ }
    }
    for (i = 1; i <= pk; i++) {
        id = pid[i]
        if (!(id in led)) { print "[기관에만 있음] " id " " par[id]; bad++ }
        if (cnt[id] > 1) { print "[기관 중복] " id " " cnt[id] "건"; bad++ }
    }
    print (bad ? "결과: 불일치 " bad "건" : "결과: 일치")
    exit (bad ? 1 : 0)
}
