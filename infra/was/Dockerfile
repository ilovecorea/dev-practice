FROM tomcat:11.0-jre25-temurin
ADD https://repo1.maven.org/maven2/com/oracle/database/jdbc/ojdbc17/23.26.4.0.0/ojdbc17-23.26.4.0.0.jar /usr/local/tomcat/lib/
COPY context.xml /usr/local/tomcat/conf/context.xml
COPY ROOT /usr/local/tomcat/webapps/ROOT
