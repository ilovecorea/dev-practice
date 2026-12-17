import java.util.List;
import java.util.stream.Collectors;

// 스트림의 단계마다 결과를 리스트로 모아 출력한다.
// 실제 코드에서는 단계를 한 줄로 잇는다.
// 여기서는 단계마다 무엇이 남는지 보려고 나눴다.
public class StepDemo {
    public static void main(String[] args) {
        List<Tx> txs = Tx.sample();
        System.out.println("원본          " + txs.size() + "건 " + txs);

        // 1단계: 입금만 남긴다. 원소의 타입은 그대로 Tx 다.
        List<Tx> deposits = txs.stream()
                .filter(Tx::isDeposit)
                .collect(Collectors.toList());
        System.out.println("filter(입금)  " + deposits.size() + "건 " + deposits);

        // 2단계: 1만 원이 넘는 거래만 남긴다.
        List<Tx> large = deposits.stream()
                .filter(tx -> tx.getAmount() > 10_000L)
                .collect(Collectors.toList());
        System.out.println("filter(금액)  " + large.size() + "건 " + large);

        // 3단계: 거래(Tx)마다 계좌번호(String)를 꺼낸다. 원소의 타입이 바뀐다.
        List<String> accountNos = large.stream()
                .map(Tx::getAccountNo)
                .collect(Collectors.toList());
        System.out.println("map(계좌번호) " + accountNos.size() + "건 "
                + accountNos);
    }
}
