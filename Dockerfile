FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /workspace

COPY gradlew ./
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY src/main ./src/main
RUN sh ./gradlew --no-daemon bootJar

FROM eclipse-temurin:25-jre-noble
WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar ./app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
