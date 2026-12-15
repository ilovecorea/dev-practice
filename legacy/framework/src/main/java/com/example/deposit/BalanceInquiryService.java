package com.example.deposit;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.fw.BizException;
import com.example.fw.CommonDao;
import com.example.fw.TxService;
import com.example.fw.TxCode;

/** DP1001 잔액 조회 */
@TxCode("DP1001")
@Service("balanceInquiryService")
public class BalanceInquiryService implements TxService {

    private final CommonDao commonDao;

    public BalanceInquiryService(CommonDao commonDao) {
        this.commonDao = commonDao;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> execute(Map<String, String> in) {
        Map<String, Object> acct = (Map<String, Object>) commonDao.select("Account.selectAccount", in);
        if (acct == null) {
            throw new BizException("E1001", "계좌가 없습니다: " + in.get("acctNo"));
        }
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("acctNo", acct.get("acctNo"));
        out.put("custNm", mask((String) acct.get("custNm")));
        out.put("prodNm", acct.get("prodNm"));
        out.put("bal", acct.get("bal"));
        out.put("acctSt", acct.get("acctSt"));
        return out;
    }

    /** 이름의 가운데 글자를 * 로 가린다 */
    private String mask(String name) {
        if (name.length() < 3) {
            return name.substring(0, 1) + "*";
        }
        return name.substring(0, 1) + "*" + name.substring(2);
    }
}
