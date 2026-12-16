// 이체 요청 전문. 항목마다 순서와 길이를 어노테이션으로 적는다.
public class TransferRequest {

    @FixedLength(order = 1, value = 2)
    String txCode = "03";

    @FixedLength(order = 2, value = 14)
    String fromAccount = "110-001";

    @FixedLength(order = 3, value = 14)
    String toAccount = "110-002";

    @FixedLength(order = 4, value = 12)
    String amount = "5000";

    String memo = "전문에 넣지 않는 필드";
}
