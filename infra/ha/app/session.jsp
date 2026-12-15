<%-- 세션에 방문 횟수를 저장하고, 처리한 WAS와 세션 ID, 횟수를 출력한다 --%>
<%@ page contentType="text/plain; charset=UTF-8" trimDirectiveWhitespaces="true" %><%
    Integer count = (Integer) session.getAttribute("count");
    count = (count == null) ? 1 : count + 1;
    session.setAttribute("count", count);
    out.println(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + " was=" + java.net.InetAddress.getLocalHost().getHostName()
            + " session=" + session.getId().substring(0, 8) + "…" + session.getId().substring(session.getId().indexOf('.') < 0 ? session.getId().length() : session.getId().indexOf('.'))
            + " count=" + count);
%>
