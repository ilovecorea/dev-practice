# Tomcat 11 + Java 25 JDK(jcmd 로 스레드 덤프를 받으려고 JDK 이미지를 쓴다) + Oracle JDBC 드라이버
FROM tomcat:11.0-jdk25-temurin
ADD https://repo1.maven.org/maven2/com/oracle/database/jdbc/ojdbc17/23.26.4.0.0/ojdbc17-23.26.4.0.0.jar /usr/local/tomcat/lib/
COPY server.xml context.xml /usr/local/tomcat/conf/
COPY ROOT /usr/local/tomcat/webapps/ROOT
