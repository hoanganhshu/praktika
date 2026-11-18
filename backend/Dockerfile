# Build stage. The runtime image contains no Maven sources or build tools.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

# Runtime stage: only the Spring Boot executable is deployed.
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN useradd --system --create-home --uid 10001 meliya
COPY --from=build /workspace/target/meliya-backend-*.jar /app/meliya-backend.jar
RUN chown -R meliya:meliya /app

USER meliya
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-jar", "/app/meliya-backend.jar"]
