package com.example.shop.web;

import com.example.shop.core.PriceFormatter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * /price 요청에 상품 가격 표시와 환경/버전을 돌려주는 서블릿. 서블릿 API 는 WAS 가 제공하므로
 * 빌드에서는 provided(Maven) 또는 providedCompile(Gradle) 로 선언한다.
 */
@WebServlet("/price")
public class PriceServlet extends HttpServlet {
    // name 매개변수로 받은 상품 이름과 고정 가격 12,000을 한 줄, 환경/버전을 한 줄로 출력한다.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        resp.getWriter().println(PriceFormatter.label(req.getParameter("name"), 12000));
        resp.getWriter().println(PriceFormatter.env());
    }
}
