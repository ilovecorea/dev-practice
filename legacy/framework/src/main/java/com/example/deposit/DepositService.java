package com.example.deposit;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fw.BizException;
import com.example.fw.CommonDao;
import com.example.fw.CryptoUtil;
import com.example.fw.DateUtil;
import com.example.fw.TxService;
import com.example.fw.TxCode;

/** DP2001 입금 */
@TxCode("DP2001")
@Service("depositService")
public class DepositService implements TxService {

    private final CommonDao commonDao;

    public DepositService(CommonDao commonDao) {
        this.commonDao = commonDao;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> execute(Map<String, String> in) {
        long txAmt = Long.parseLong(in.get("txAmt"));
        if (txAmt <= 0) {
            throw new BizException("E2001", "입금액은 0보다 커야 합니다");
        }

        Map<String, Object> param = new HashMap<String, Object>(in);
        param.put("lock", "Y");
        Map<String, Object> acct = (Map<String, Object>) commonDao.select("Account.selectAccount", param);
        if (acct == null) {
            throw new BizException("E1001", "계좌가 없습니다: " + in.get("acctNo"));
        }
        if ("9".equals(acct.get("acctSt"))) {
            throw new BizException("E2002", "해지된 계좌입니다");
        }

        String txDt = DateUtil.today();
        String txTm = DateUtil.nowTime();
        long aftBal = ((BigDecimal) acct.get("bal")).longValue() + txAmt;
        Long txSeq = (Long) commonDao.select("Account.selectNextTxSeq", param);

        param.put("txAmt", txAmt);
        param.put("txDt", txDt);
        param.put("txTm", txTm);
        param.put("txCd", "DP2001");
        param.put("txSeq", txSeq);
        param.put("aftBal", aftBal);
        param.put("txKey", CryptoUtil.txKey(in.get("acctNo") + txDt + txTm + txSeq));
        commonDao.update("Account.updateBalance", param);
        commonDao.insert("Account.insertTxHistory", param);

        Map<String, Object> out = new HashMap<String, Object>();
        out.put("acctNo", in.get("acctNo"));
        out.put("txSeq", txSeq);
        out.put("aftBal", aftBal);
        return out;
    }
}
