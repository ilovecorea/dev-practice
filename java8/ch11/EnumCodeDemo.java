// enum 상수의 이름, 선언 순서, 코드 값을 출력하고,
// 이름과 코드 값으로 상수를 찾는다.
public class EnumCodeDemo {
    public static void main(String[] args) {
        // values(): 선언한 순서대로 상수를 돌려준다.
        for (TxType type : TxType.values()) {
            System.out.println(type.ordinal() + " " + type.name()
                    + " " + type.code() + " " + type.label());
        }

        // valueOf 는 상수의 이름으로 찾는다.
        System.out.println("valueOf(DEPOSIT)  "
                + TxType.valueOf("DEPOSIT").label());
        try {
            TxType.valueOf("01");
        } catch (IllegalArgumentException e) {
            System.out.println("valueOf(01)       " + e.getMessage());
        }

        // fromCode 는 코드 값으로 찾는다.
        // DB와 전문에서 읽은 값은 이 메서드로 바꾼다.
        System.out.println("fromCode(03)      " + TxType.fromCode("03"));
        try {
            TxType.fromCode("99");
        } catch (IllegalArgumentException e) {
            System.out.println("fromCode(99)      " + e.getMessage());
        }
    }
}
