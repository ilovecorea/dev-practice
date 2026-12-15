FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY build/libs/perf-practice-0.1.0.jar app.jar
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
