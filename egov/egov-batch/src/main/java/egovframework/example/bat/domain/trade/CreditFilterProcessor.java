package egovframework.example.bat.domain.trade;

import java.math.BigDecimal;

import org.springframework.batch.item.ItemProcessor;

/**
 * 9편: 신용 한도가 기준값(minCredit) 이상인 고객만 Writer 로 넘긴다.
 * 기준값은 작업 파라미터로 받는다(creditReportJob.xml 의 #{jobParameters['minCredit']}).
 */
public class CreditFilterProcessor implements ItemProcessor<CustomerCredit, CustomerCredit> {

    private BigDecimal minCredit;

    public void setMinCredit(String minCredit) {
        this.minCredit = new BigDecimal(minCredit);
    }

    @Override
    public CustomerCredit process(CustomerCredit item) {
        // null 을 돌려주면 이 항목은 Writer로 넘어가지 않는다
        return item.getCredit().compareTo(minCredit) >= 0 ? item : null;
    }
}
