package com.example.deposit;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.fw.BizException;
import com.example.fw.CommonDao;
import com.example.fw.DateUtil;
import com.example.fw.TxService;
import com.example.fw.TxCode;

/** DP3001 정기예금 해지 예상 이자 조회 */
@TxCode("DP3001")
@Service("interestInquiryService")
public class InterestInquiryService implements TxService {

    private final CommonDao commonDao;

    public InterestInquiryService(CommonDao commonDao) {
        this.commonDao = commonDao;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> execute(Map<String, String> in) {
        Map<String, Object> acct = (Map<String, Object>) commonDao.select("Account.selectAccount", in);
        if (acct == null) {
            throw new BizException("E1001", "계좌가 없습니다: " + in.get("acctNo"));
        }
        String prodCd = (String) acct.get("prodCd");
        if (!"07".equals(prodCd)) {
            throw new BizException("E3001", "정기예금 계좌가 아닙니다");
        }

        String baseDt = in.get("baseDt") == null ? DateUtil.today() : in.get("baseDt");
        String openDt = (String) acct.get("openDt");
        String mtrtDt = (String) acct.get("mtrtDt");
        long bal = ((BigDecimal) acct.get("bal")).longValue();

        double rate;
        if (baseDt.compareTo(mtrtDt) < 0) {
            rate = 0.005;      // 중도해지
        } else {
            rate = 0.031;      // 약정이율
        }
        int days = DateUtil.daysBetween(openDt, baseDt);
        double interest = bal * rate * days / 365;
        long intAmt = (long) Math.floor(interest);
        long tax = (long) (intAmt * 0.154);

        Map<String, Object> out = new HashMap<String, Object>();
        out.put("acctNo", acct.get("acctNo"));
        out.put("days", days);
        out.put("rate", rate);
        out.put("intAmt", intAmt);
        out.put("tax", tax);
        out.put("netAmt", intAmt - tax);
        return out;
    }
}
