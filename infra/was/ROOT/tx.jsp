<%@ page contentType="text/plain; charset=UTF-8"
         import="java.sql.*, javax.naming.InitialContext, javax.sql.DataSource" %><%
    String rid = request.getHeader("X-Request-ID");
    String was = java.net.InetAddress.getLocalHost().getHostName();
    int wasDelay = Integer.parseInt(request.getParameter("wasDelay") == null ? "0" : request.getParameter("wasDelay"));
    int dbDelay = Integer.parseInt(request.getParameter("dbDelay") == null ? "0" : request.getParameter("dbDelay"));

    if (wasDelay > 0) Thread.sleep(wasDelay);

    DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/infra");
    long t0 = System.nanoTime();
    try (Connection c = ds.getConnection()) {
        if (dbDelay > 0) {
            try (CallableStatement cs = c.prepareCall("begin dbms_session.sleep(?); end;")) {
                cs.setInt(1, dbDelay);
                cs.execute();
            }
        }
        try (PreparedStatement ps = c.prepareStatement("insert into req_log (rid, was) values (?, ?)")) {
            ps.setString(1, rid);
            ps.setString(2, was);
            ps.executeUpdate();
        }
    }
    long dbMs = (System.nanoTime() - t0) / 1_000_000;

    out.println("rid=" + rid);
    out.println("was=" + was);
    out.println("db_ms=" + dbMs);
%>
