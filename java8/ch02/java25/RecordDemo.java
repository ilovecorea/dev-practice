// Java 16의 record: 필드, 생성자, 접근 메서드, equals, hashCode, toString 을
// 컴파일러가 만든다.
public class RecordDemo {

    record Account(String no, String owner, long balance) {
        Account {
            if (balance < 0) {
                throw new IllegalArgumentException(
                        "잔액은 0 이상이어야 합니다: " + balance);
            }
        }
    }

    public static void main(String[] args) {
        Account a = new Account("110-001", "kim", 50_000L);
        Account b = new Account("110-001", "kim", 50_000L);
        System.out.println(a);
        System.out.println("a.equals(b) = " + a.equals(b));
        System.out.println("해시 같음 = " + (a.hashCode() == b.hashCode()));
        System.out.println("owner = " + a.owner());
    }
}
