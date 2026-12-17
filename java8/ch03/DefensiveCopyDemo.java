import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

// 필드가 final 이어도, 필드가 가리키는 객체를 바꿀 수 있으면 불변 클래스가 아니다.
public class DefensiveCopyDemo {

    // 받은 객체를 그대로 보관하는 클래스
    static final class Statement {
        private final Date issuedAt;
        private final List<String> lines;

        Statement(Date issuedAt, List<String> lines) {
            this.issuedAt = issuedAt;
            this.lines = lines;
        }

        Date getIssuedAt() { return issuedAt; }
        List<String> getLines() { return lines; }
    }

    // 생성자와 접근자에서 복사하는 클래스
    static final class SafeStatement {
        private final Date issuedAt;
        private final List<String> lines;

        SafeStatement(Date issuedAt, List<String> lines) {
            this.issuedAt = new Date(issuedAt.getTime());
            this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        }

        Date getIssuedAt() { return new Date(issuedAt.getTime()); }
        List<String> getLines() { return lines; }
    }

    public static void main(String[] args) {
        Date date = new Date(0L);
        List<String> lines = new ArrayList<>();
        lines.add("입금 30000");

        Statement s = new Statement(date, lines);
        SafeStatement safe = new SafeStatement(date, lines);

        // 객체를 만든 쪽에서 원본을 바꾼다.
        date.setTime(86_400_000L);
        lines.add("출금 10000");

        System.out.println("Statement     시각: " + s.getIssuedAt().getTime()
                + ", 줄 수: " + s.getLines().size());
        System.out.println("SafeStatement 시각: " + safe.getIssuedAt().getTime()
                + ", 줄 수: " + safe.getLines().size());

        // 접근자로 받은 값을 바꾼다.
        s.getIssuedAt().setTime(1L);
        safe.getIssuedAt().setTime(1L);
        System.out.println("Statement     시각: " + s.getIssuedAt().getTime());
        System.out.println("SafeStatement 시각: " + safe.getIssuedAt().getTime());

        try {
            safe.getLines().add("이체 5000");
        } catch (UnsupportedOperationException e) {
            System.out.println(
                    "SafeStatement 줄 추가: UnsupportedOperationException");
        }
    }
}
