import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// 연습 문제 2, 3의 풀이. DB 없이 SQL 문자열만 만든다.
public class ExerciseAnswer {

    // 2. 정렬 열은 ? 로 넣을 수 없으므로, 허용한 열 이름일 때만 SQL에 넣는다.
    static final Set<String> SORTABLE = new HashSet<>(
            Arrays.asList("account_no", "owner", "balance"));

    static String orderBy(String column) {
        if (!SORTABLE.contains(column)) {
            throw new IllegalArgumentException("정렬할 수 없는 열: " + column);
        }
        return "SELECT account_no, owner, balance FROM account ORDER BY " + column;
    }

    // 3. IN 조건의 ? 를 값의 개수만큼 만든다.
    static String inSql(int count) {
        return "SELECT account_no, balance FROM account WHERE account_no IN ("
                + String.join(", ", Collections.nCopies(count, "?")) + ")";
    }

    public static void main(String[] args) {
        System.out.println("2. " + orderBy("balance"));
        try {
            orderBy("balance; DROP TABLE account");
        } catch (IllegalArgumentException e) {
            System.out.println("2. " + e.getMessage());
        }
        System.out.println("3. " + inSql(3));
    }
}
