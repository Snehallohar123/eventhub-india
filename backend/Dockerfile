# ---- build stage: compile the jar (no Maven wrapper in the project, so use a Maven image)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Render's shared build servers get rate-limited (HTTP 429) by Maven Central, so download
# from Google's mirror of Central instead.
RUN mkdir -p /root/.m2 && printf '%s\n' \
  '<settings><mirrors><mirror><id>google-central</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' \
  > /root/.m2/settings.xml

COPY pom.xml .
COPY src ./src
RUN mvn -B -q -DskipTests -Dmaven.wagon.http.retryHandler.count=5 package

# ---- run stage: small JRE image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Render's free tier gives 512 MB. Cap the heap at ~70% of container memory,
# use the low-memory serial GC and a smaller thread stack so Spring Boot fits.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
