// 줄을 나눠 이을 때 공백을 빠뜨리면 SQL이 붙어 버린다.
public class MissingSpace {
    public static void main(String[] args) {
        String sql = "SELECT account_no, balance"
                + "FROM account"
                + "WHERE owner = ?";
        System.out.println(sql);
    }
}
