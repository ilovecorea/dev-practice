<%-- 만들어진 요청 처리 스레드 수와 커넥션 풀의 현재 상태를 출력한다 --%>
<%@ page contentType="text/plain; charset=UTF-8" trimDirectiveWhitespaces="true"
         import="javax.naming.InitialContext, org.apache.tomcat.dbcp.dbcp2.BasicDataSource" %><%
    BasicDataSource ds = (BasicDataSource) new InitialContext().lookup("java:comp/env/jdbc/infra");
    long threads = Thread.getAllStackTraces().keySet().stream()
            .filter(t -> t.getName().startsWith("http-nio-8080-exec-")).count();
    out.println("http_threads=" + threads);
    out.println("db_active=" + ds.getNumActive() + " db_idle=" + ds.getNumIdle() + " db_maxTotal=" + ds.getMaxTotal());
%>
