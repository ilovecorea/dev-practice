<%-- 직렬화할 수 없는 객체(Thread)를 세션에 넣어 보고, 결과를 출력한다 --%>
<%@ page contentType="text/plain; charset=UTF-8" trimDirectiveWhitespaces="true" %><%
    try {
        session.setAttribute("worker", new Thread());
        out.println("저장함");
    } catch (IllegalArgumentException e) {
        response.setStatus(500);
        out.println(e);
    }
%>
