// PriceBand 를 실행해 보는 클래스. 글에서는 PriceBandTest 로 확인한다.
public class PriceBandMain {
    public static void main(String[] args) {
        System.out.println(PriceBand.of(0) + ", " + PriceBand.of(9_000) + ", " + PriceBand.of(10_000));
    }
}
