# 1편 쿠버네티스 실습용 이미지. ./gradlew bootJar 로 만든 jar 를 그대로 복사한다.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY build/libs/demo-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
