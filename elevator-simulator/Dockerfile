FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
# verify includes unit tests, packaging and integration tests.
RUN mvn -B -ntp clean verify

# Optional image for rerunning all JUnit tests inside a container.
FROM build AS tests
ENTRYPOINT ["mvn", "-B", "-ntp", "clean", "verify"]

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
COPY --from=build /workspace/target/elevator-simulator-1.0.0.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
