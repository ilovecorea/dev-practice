import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// 같은 일을 반복문과 스트림으로 쓴다: 1만 원이 넘는 입금 거래의 계좌번호를 모은다.
public class LoopToStream {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();

        // 반복문
        List<String> byLoop = new ArrayList<>();
        for (Tx tx : txs) {
            if (tx.isDeposit() && tx.getAmount() > 10_000L) {
                byLoop.add(tx.getAccountNo());
            }
        }
        System.out.println("반복문 : " + byLoop);

        // 스트림
        List<String> byStream = txs.stream()
                .filter(Tx::isDeposit)
                .filter(tx -> tx.getAmount() > 10_000L)
                .map(Tx::getAccountNo)
                .collect(Collectors.toList());
        System.out.println("스트림 : " + byStream);

        // 합계
        long total = 0L;
        for (Tx tx : txs) {
            if (tx.isDeposit()) {
                total += tx.getAmount();
            }
        }
        long totalByStream = txs.stream()
                .filter(Tx::isDeposit)
                .mapToLong(Tx::getAmount)
                .sum();
        System.out.println("입금 합계 : " + total + " " + totalByStream);
    }
}
