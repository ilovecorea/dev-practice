# 레이어로 나눈 이미지. 코드를 고치면 application 레이어만 바뀐다.
# docker build -t demo:layered .

# 1단계: jar를 레이어별 디렉터리로 푼다
FROM bellsoft/liberica-openjre-debian:25-cds AS builder
WORKDIR /builder
COPY build/libs/demo-0.0.1-SNAPSHOT.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# 2단계: 바뀌는 빈도가 낮은 레이어부터 복사한다
FROM bellsoft/liberica-openjre-debian:25-cds
WORKDIR /application
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./
ENTRYPOINT ["java", "-jar", "application.jar"]
