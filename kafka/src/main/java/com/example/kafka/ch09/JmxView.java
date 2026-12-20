package com.example.kafka.ch09;

import java.io.IOException;
import javax.management.InstanceNotFoundException;
import javax.management.JMException;
import javax.management.MBeanServerConnection;
import javax.management.ObjectName;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;

// 브로커 두 대의 JMX 지표를 한 번 읽어 출력한다.
public class JmxView {

    // 지표 이름과 읽을 속성
    private static final String[][] METRICS = {
        {"kafka.server:type=ReplicaManager,name=UnderReplicatedPartitions", "Value"},
        {"kafka.server:type=ReplicaManager,name=UnderMinIsrPartitionCount", "Value"},
        {"kafka.log:type=LogManager,name=OfflineLogDirectoryCount", "Value"},
        {"kafka.server:type=BrokerTopicMetrics,name=BytesInPerSec", "OneMinuteRate"},
        // 아래 셋은 컨트롤러에만 있다
        {"kafka.controller:type=KafkaController,name=ActiveControllerCount", "Value"},
        {"kafka.controller:type=KafkaController,name=OfflinePartitionsCount", "Value"},
        {"kafka.controller:type=KafkaController,name=FencedBrokerCount", "Value"},
    };

    public static void main(String[] args) {
        for (int port : new int[] {49099, 49098}) {
            System.out.println("localhost:" + port);
            try {
                show(port);
            } catch (IOException | JMException e) {
                System.out.println("  접속 실패: " + e.getClass().getSimpleName());
            }
        }
    }

    static void show(int port) throws IOException, JMException {
        JMXServiceURL url = new JMXServiceURL(
                "service:jmx:rmi:///jndi/rmi://localhost:" + port + "/jmxrmi");
        try (JMXConnector connector = JMXConnectorFactory.connect(url)) {
            MBeanServerConnection server = connector.getMBeanServerConnection();
            for (String[] m : METRICS) {
                ObjectName name = new ObjectName(m[0]);
                try {
                    Object value = server.getAttribute(name, m[1]);
                    System.out.printf("  %-30s %s%n", name.getKeyProperty("name"),
                            value instanceof Double
                                    ? String.format("%.2f", value) : value);
                } catch (InstanceNotFoundException e) {
                    // 이 브로커에 없는 지표는 건너뛴다
                }
            }
        }
    }
}
