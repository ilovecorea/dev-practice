import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// 연습 문제의 풀이
public class ExerciseAnswer {

    // 1. 계좌번호와 지점 코드가 같으면 같은 키다.
    static final class AccountKey {
        private final String no;
        private final String branch;

        AccountKey(String no, String branch) {
            this.no = Objects.requireNonNull(no, "no");
            this.branch = Objects.requireNonNull(branch, "branch");
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof AccountKey)) {
                return false;
            }
            AccountKey other = (AccountKey) o;
            return no.equals(other.no) && branch.equals(other.branch);
        }

        @Override
        public int hashCode() { return Objects.hash(no, branch); }
    }

    // 2. 받은 리스트를 복사해 수정할 수 없게 감싼다.
    static final class Slip {
        private final List<String> lines;

        Slip(List<String> lines) {
            this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        }

        List<String> getLines() { return lines; }
    }

    // 3. 배열 필드는 Arrays.equals 와 Arrays.hashCode 를 쓴다.
    static final class OtpCode {
        private final int[] digits;

        OtpCode(int[] digits) { this.digits = digits.clone(); }

        @Override
        public boolean equals(Object o) {
            return o instanceof OtpCode
                    && Arrays.equals(digits, ((OtpCode) o).digits);
        }

        @Override
        public int hashCode() { return Arrays.hashCode(digits); }
    }

    // 4. 전화번호의 넷째부터 일곱째 자리를 가린다.
    static final class Customer {
        private final String name;
        private final String phone;

        Customer(String name, String phone) {
            this.name = name;
            this.phone = phone;
        }

        @Override
        public String toString() {
            String masked;
            if (phone == null) {
                masked = "null";
            } else if (phone.length() < 8) {
                masked = phone.replaceAll(".", "*"); // 짧은 번호는 모두 가린다.
            } else {
                masked = phone.substring(0, 3) + "****" + phone.substring(7);
            }
            return "Customer{name=" + name + ", phone=" + masked + "}";
        }
    }

    public static void main(String[] args) {
        Map<AccountKey, String> grades = new HashMap<>();
        grades.put(new AccountKey("110-001", "001"), "GOLD");
        grades.put(new AccountKey("110-001", "001"), "GOLD");
        System.out.println("1. size=" + grades.size()
                + ", get=" + grades.get(new AccountKey("110-001", "001")));

        List<String> lines = new ArrayList<>();
        lines.add("입금 30000");
        Slip slip = new Slip(lines);
        lines.add("출금 10000");
        String add;
        try {
            slip.getLines().add("이체 5000");
            add = "성공";
        } catch (UnsupportedOperationException e) {
            add = "UnsupportedOperationException";
        }
        System.out.println("2. 줄 수=" + slip.getLines().size() + ", 추가=" + add);

        OtpCode x = new OtpCode(new int[] {1, 2, 3, 4});
        OtpCode y = new OtpCode(new int[] {1, 2, 3, 4});
        System.out.println("3. equals=" + x.equals(y)
                + ", 해시 코드 같음=" + (x.hashCode() == y.hashCode()));

        System.out.println("4. " + new Customer("kim", "01012345678")
                + ", " + new Customer("lee", null));

        String[] amounts = {"1000", "1000.0", "1000.00"};
        Set<BigDecimal> raw = new HashSet<>();
        Set<BigDecimal> scaled = new HashSet<>();
        for (String s : amounts) {
            raw.add(new BigDecimal(s));
            scaled.add(new BigDecimal(s).setScale(2));
        }
        System.out.println("5. 그대로=" + raw.size()
                + ", 자릿수 맞춤=" + scaled.size());
    }
}
