<%-- 요청 하나를 처리한다. wasDelay 는 WAS에서, dbDelay 는 DB 커넥션을 잡은 채로 기다리는 시간(초)이다 --%>
<%@ page contentType="text/plain; charset=UTF-8" trimDirectiveWhitespaces="true"
         import="java.sql.*, javax.naming.InitialContext, javax.sql.DataSource" %><%
    String thread = Thread.currentThread().getName();
    double wasDelay = Double.parseDouble(request.getParameter("wasDelay") == null ? "0" : request.getParameter("wasDelay"));
    if (wasDelay > 0) Thread.sleep((long) (wasDelay * 1000));
    if (request.getParameter("dbDelay") == null) {
        out.println("thread=" + thread);
        return;
    }
    double dbDelay = Double.parseDouble(request.getParameter("dbDelay"));
    DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/infra");
    long t0 = System.nanoTime();
    try (Connection c = ds.getConnection()) {
        long waitMs = (System.nanoTime() - t0) / 1_000_000;
        try (CallableStatement cs = c.prepareCall("begin dbms_session.sleep(?); end;")) {
            cs.setDouble(1, dbDelay);
            cs.execute();
        }
        out.println("thread=" + thread + " pool_wait_ms=" + waitMs);
    } catch (SQLException e) {
        // 커넥션을 얻지 못하면 500으로 응답하고, 같은 내용을 Tomcat 로그에도 남긴다
        long waitMs = (System.nanoTime() - t0) / 1_000_000;
        response.setStatus(500);
        out.println("thread=" + thread + " pool_wait_ms=" + waitMs + " error=" + e.getMessage());
        application.log("커넥션 획득 실패 thread=" + thread + " " + e.getMessage());
    }
%>
