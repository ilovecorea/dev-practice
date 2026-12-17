# GNU date가 없는 서버에서 날짜를 더하고 빼는 awk 함수(POSIX awk 문법만 사용).
# 사용: awk -v d=YYYYMMDD -v n=더할일수 -f dateadd.awk
#   n이 음수이면 그만큼 앞 날짜를 출력한다. 예: n=-1 은 전날

# 날짜를 일련번호(0000년 3월 1일부터 센 날 수)로 바꾼다.
function dnum(y, m, d) {
    m = (m + 9) % 12
    y = y - int(m / 10)
    return 365*y + int(y/4) - int(y/100) + int(y/400) + int((m*306 + 5) / 10) + d - 1
}

# 일련번호를 YYYYMMDD로 바꾼다.
function ymd(g,    y, r, mi, m, d) {
    y = int((10000*g + 14780) / 3652425)
    r = g - (365*y + int(y/4) - int(y/100) + int(y/400))
    if (r < 0) {
        y--
        r = g - (365*y + int(y/4) - int(y/100) + int(y/400))
    }
    mi = int((100*r + 52) / 3060)
    m = (mi + 2) % 12 + 1
    y = y + int((mi + 2) / 12)
    d = r - int((mi*306 + 5) / 10) + 1
    return sprintf("%04d%02d%02d", y, m, d)
}

BEGIN {
    g = dnum(substr(d, 1, 4) + 0, substr(d, 5, 2) + 0, substr(d, 7, 2) + 0)
    # 요일: 일련번호 0(0000-03-01)이 수요일이므로 (g + 2) % 7 + 1 이 1(월)~7(일)이다.
    print ymd(g + n), (g + n + 2) % 7 + 1
}
