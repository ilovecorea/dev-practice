package com.example.bank;

// 7편 조치: 로그에 남기는 값의 줄바꿈 문자를 바꾸고 계좌번호를 가린다.
public final class LogSafe {
    private LogSafe() {
    }

    // 줄바꿈 문자(CR, LF)를 _ 로 바꿔, 입력값으로 로그 줄을 새로 만들지 못하게 한다.
    public static String clean(String value) {
        return value == null ? null : value.replace('\r', '_').replace('\n', '_');
    }

    // 계좌번호는 앞 3자리와 뒤 4자리만 남기고 나머지 숫자를 * 로 가린다. 예: 110-***-**7890
    public static String maskAccount(String acctNo) {
        if (acctNo == null) {
            return null;
        }
        int digits = (int) acctNo.chars().filter(Character::isDigit).count();
        StringBuilder sb = new StringBuilder();
        int seen = 0;
        for (char c : acctNo.toCharArray()) {
            if (Character.isDigit(c)) {
                seen++;
                sb.append(seen <= 3 || seen > digits - 4 ? c : '*');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
