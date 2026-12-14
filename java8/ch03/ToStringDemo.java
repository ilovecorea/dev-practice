// toString 은 로그에 그대로 찍히므로, 감출 값은 가려서 돌려준다.
public class ToStringDemo {

    static final class Customer {
        private final String name;
        private final String residentNo;
        private final String phone;

        Customer(String name, String residentNo, String phone) {
            this.name = name;
            this.residentNo = residentNo;
            this.phone = phone;
        }

        private static String mask(String value, int visible) {
            if (value == null) {
                return "null";
            }
            if (value.length() <= visible) {
                return value;
            }
            StringBuilder sb = new StringBuilder(value.substring(0, visible));
            for (int i = visible; i < value.length(); i++) {
                sb.append('*');
            }
            return sb.toString();
        }

        @Override
        public String toString() {
            return "Customer{name=" + name
                    + ", residentNo=" + mask(residentNo, 6)
                    + ", phone=" + mask(phone, 3) + "}";
        }
    }

    public static void main(String[] args) {
        Customer c = new Customer("kim", "900101-1234567", "01012345678");
        System.out.println(c);
        System.out.println("문자열 연결: " + c);
        System.out.println(String.format("format: %s", c));

        Customer noPhone = new Customer("lee", "910202-2345678", null);
        System.out.println(noPhone);
    }
}
