import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// 중간 연산은 최종 연산을 호출할 때 실행되고,
// 원소 하나가 파이프라인 끝까지 간 뒤 다음 원소가 시작된다.
public class LazyDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        System.out.println("1. 최종 연산이 없는 스트림");
        Stream<Tx> pipeline = txs.stream()
                .filter(tx -> {
                    System.out.println("  filter " + tx);
                    return tx.isDeposit();
                });
        System.out.println("  (아무것도 출력되지 않았다)");

        System.out.println("2. 최종 연산 findFirst 호출");
        Optional<String> first = pipeline
                .map(tx -> {
                    System.out.println("  map    " + tx);
                    return tx.getAccountNo();
                })
                .filter(no -> no.equals("110-002"))
                .findFirst();
        System.out.println("  결과 " + first.get());
    }
}
