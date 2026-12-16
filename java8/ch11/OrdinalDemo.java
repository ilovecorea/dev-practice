// ordinal 은 선언 순서라서, 상수를 중간에 추가하면 같은 상수의 번호가 바뀐다.
public class OrdinalDemo {

    enum StatusV1 { NORMAL, DORMANT, CLOSED }

    enum StatusV2 { NORMAL, SUSPENDED, DORMANT, CLOSED }   // 다음 배포에서 SUSPENDED 를 추가했다

    public static void main(String[] args) {
        int saved = StatusV1.DORMANT.ordinal();            // DB에 숫자로 저장했다고 하자
        System.out.println("저장한 값 = " + saved + " (" + StatusV1.DORMANT + ")");
        System.out.println("다음 배포에서 읽은 값 = " + StatusV2.values()[saved]);
    }
}
