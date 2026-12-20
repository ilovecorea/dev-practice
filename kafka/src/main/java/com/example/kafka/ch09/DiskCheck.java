package com.example.kafka.ch09;

import java.util.Collection;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.LogDirDescription;
import org.apache.kafka.common.Node;

// 브로커마다 로그 디렉터리의 사용률을 출력한다. 인자: 경고할 사용률(%)
public class DiskCheck {

    public static void main(String[] args) throws Exception {
        int limit = args.length > 0 ? Integer.parseInt(args[0]) : 80;
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:49092,localhost:49093");
        try (AdminClient admin = AdminClient.create(props)) {
            Collection<Integer> brokers = admin.describeCluster().nodes().get()
                    .stream().map(Node::id).sorted().collect(Collectors.toList());
            Map<Integer, Map<String, LogDirDescription>> all =
                    admin.describeLogDirs(brokers).allDescriptions().get();
            for (int id : brokers) {
                all.get(id).forEach((dir, d) -> {
                    long total = d.totalBytes().orElse(-1);
                    long usable = d.usableBytes().orElse(-1);
                    int used = usedPercent(total, usable);
                    System.out.printf("브로커 %d %s 전체 %dMB 남음 %dMB 사용률 %d%% %s%n",
                            id, dir, total >> 20, usable >> 20, used,
                            used >= limit ? "경고" : "정상");
                });
            }
        }
    }

    static int usedPercent(long total, long usable) {
        return total <= 0 ? -1 : (int) Math.round((total - usable) * 100.0 / total);
    }
}
