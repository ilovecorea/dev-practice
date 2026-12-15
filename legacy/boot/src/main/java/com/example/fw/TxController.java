package com.example.fw;

import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/** 모든 거래를 /tx.do 하나로 받아 거래 코드로 나눠 보낸다. */
@Controller
public class TxController {

    @Resource(name = "txDispatcher")
    private TxDispatcher txDispatcher;

    @RequestMapping(value = "/tx.do", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> handle(HttpServletRequest request) {
        Map<String, String> in = new HashMap<String, String>();
        for (Object key : request.getParameterMap().keySet()) {
            in.put((String) key, request.getParameter((String) key));
        }
        Map<String, Object> out = new HashMap<String, Object>();
        try {
            out.putAll(txDispatcher.dispatch(in.get("txCode"), in));
            out.put("rspCd", "0000");
        } catch (BizException e) {
            out.put("rspCd", e.getCode());
            out.put("rspMsg", e.getMessage());
        }
        return out;
    }
}
