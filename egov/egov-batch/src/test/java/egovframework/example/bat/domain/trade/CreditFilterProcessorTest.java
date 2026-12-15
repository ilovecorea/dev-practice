package egovframework.example.bat.domain.trade;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * 9편: Processor 가 기준값보다 작은 고객에게 null 을 돌려줘 걸러 내는지 확인한다.
 * 작업 전체는 README 의 명령으로 실행해 확인한다.
 */
class CreditFilterProcessorTest {

    private CustomerCredit customer(String name, String credit) {
        CustomerCredit c = new CustomerCredit();
        c.setName(name);
        c.setCredit(new BigDecimal(credit));
        return c;
    }

    @Test
    void filtersBelowMinCredit() {
        CreditFilterProcessor processor = new CreditFilterProcessor();
        processor.setMinCredit("1000");

        assertThat(processor.process(customer("customer5", "300"))).isNull();
        assertThat(processor.process(customer("customer7", "800"))).isNull();
        assertThat(processor.process(customer("customer6", "2500"))).isNotNull();
        // 기준값과 같으면 통과한다
        assertThat(processor.process(customer("boundary", "1000"))).isNotNull();
    }
}
