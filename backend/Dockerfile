FROM eclipse-temurin:22-jdk AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:resolve dependency:resolve-plugins
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /workspace/target/eventhub-india-backend.jar /app/eventhub-india-backend.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/eventhub-india-backend.jar"]
