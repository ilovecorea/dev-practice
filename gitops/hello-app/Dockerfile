FROM harbor.gitops.test:8443/library/eclipse-temurin:25.0.5.1_2-jre
# 기반 이미지가 다시 배포되기 전에 나온 보안 업데이트를 적용한다
RUN apt-get update \
    && apt-get upgrade -y --no-install-recommends \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY target/hello-app.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
