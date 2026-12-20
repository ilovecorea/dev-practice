package com.example.camel.ch08;

import java.util.Set;
import java.util.TreeSet;

import javax.management.MBeanServerConnection;
import javax.management.ObjectName;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;

// 다른 JVM에서 실행 중인 Camel 라우트를 조회하고 중지·시작한다.
// 사용법: RouteAdmin <포트> list | RouteAdmin <포트> stop|start <라우트 ID>
public class RouteAdmin {

    public static void main(String[] args) throws Exception {
        JMXServiceURL url = new JMXServiceURL(
                "service:jmx:rmi:///jndi/rmi://localhost:" + args[0] + "/jmxrmi");
        try (JMXConnector connector = JMXConnectorFactory.connect(url)) {
            MBeanServerConnection server = connector.getMBeanServerConnection();
            if (!"list".equals(args[1])) {
                // 예: org.apache.camel:context=ops-app,type=routes,name="pay"
                ObjectName pattern = new ObjectName(
                        "org.apache.camel:type=routes,name=\"" + args[2] + "\",*");
                for (ObjectName route : server.queryNames(pattern, null)) {
                    long begin = System.currentTimeMillis();
                    server.invoke(route, args[1], null, null);   // 인자 없는 stop() 또는 start()
                    System.out.printf("%s %s: %.1f초%n", args[2], args[1],
                            (System.currentTimeMillis() - begin) / 1000.0);
                }
            }
            list(server);
        }
    }

    static void list(MBeanServerConnection server) throws Exception {
        Set<ObjectName> routes = new TreeSet<>(
                server.queryNames(new ObjectName("org.apache.camel:type=routes,*"), null));
        System.out.printf("%-10s %-8s %6s %6s %6s %8s %8s%n",
                "route", "state", "total", "failed", "inflt", "mean(ms)", "max(ms)");
        for (ObjectName route : routes) {
            System.out.printf("%-10s %-8s %6s %6s %6s %8s %8s%n",
                    server.getAttribute(route, "RouteId"),
                    server.getAttribute(route, "State"),
                    server.getAttribute(route, "ExchangesTotal"),
                    server.getAttribute(route, "ExchangesFailed"),
                    server.getAttribute(route, "ExchangesInflight"),
                    server.getAttribute(route, "MeanProcessingTime"),
                    server.getAttribute(route, "MaxProcessingTime"));
        }
    }
}
