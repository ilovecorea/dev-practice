package com.example.app;

import com.example.verify.TaxUtil;
import org.apache.commons.text.StringEscapeUtils;

/**
 * 이자 10,000원의 세금을 HTML 이스케이프해 출력한다.
 * 출력이 "&lt;tax&gt; 1540" 이면 정상 tax-util 로, "&lt;tax&gt; 1000" 이면 바뀐 tax-util 로 빌드된 것이다.
 * Commons Text 는 Maven Central 에서 받는 의존성의 예로 함께 쓴다.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println(StringEscapeUtils.escapeHtml4("<tax> " + TaxUtil.tax(10000)));
    }
}
