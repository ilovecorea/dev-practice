# Pinpoint가 배포하는 HBase 이미지는 amd64용만 있다. Apple Silicon에서 x86 에뮬레이션으로 실행하면
# JVM이 길게 멈춰 ZooKeeper 세션이 끊기므로, 같은 파일을 arm64용 Java 8 이미지에 옮겨 담는다.
# amd64 기계에서는 이 이미지 대신 pinpointdocker/pinpoint-hbase를 그대로 써도 된다.
ARG PINPOINT_VERSION=4.0.1
FROM --platform=linux/amd64 pinpointdocker/pinpoint-hbase:${PINPOINT_VERSION} AS src

FROM eclipse-temurin:8-jdk
ENV BASE_DIR=/opt/hbase HBASE_HOME=/opt/hbase/hbase-2.2.6
COPY --from=src /opt/hbase /opt/hbase
COPY --from=src /usr/local/bin/ /usr/local/bin/
WORKDIR /opt/hbase
VOLUME ["/home/pinpoint/hbase", "/home/pinpoint/zookeeper"]
CMD ["/bin/sh", "-c", "/usr/local/bin/initialize-hbase.sh && tail -f /dev/null"]
