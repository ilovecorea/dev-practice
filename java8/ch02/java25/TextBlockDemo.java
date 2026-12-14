// Java 15의 텍스트 블록: 여러 줄 문자열을 그대로 적는다.
public class TextBlockDemo {
    public static void main(String[] args) {
        String sql = """
                SELECT account_no, balance
                  FROM account
                 WHERE owner = ?
                   AND status = 'OPEN'
                """;
        System.out.print(sql);
        System.out.println("길이 = " + sql.length());
    }
}
