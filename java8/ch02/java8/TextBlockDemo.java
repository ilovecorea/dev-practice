// Java 8: 줄마다 문자열을 나눠 + 로 잇고, 줄 끝에 \n 을 직접 적는다.
public class TextBlockDemo {
    public static void main(String[] args) {
        String sql = "SELECT account_no, balance\n"
                + "  FROM account\n"
                + " WHERE owner = ?\n"
                + "   AND status = 'OPEN'\n";
        System.out.print(sql);
        System.out.println("길이 = " + sql.length());
    }
}
