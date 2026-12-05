# Builds and runs the Spring Boot backend (used by Render: Root Directory = store, Runtime = Docker).
# Configuration comes from environment variables set on the host:
#   DATABASE_URL, DATABASE_URL_UNPOOLED (Neon), ADMIN_PASSWORD, CORS_ALLOWED_ORIGINS, MAIL_* (optional)
# PORT is provided by Render; the app listens on it (server.port=${PORT:8080}).

# ---- build stage: compile and package the app (tests run locally / in CI, not here) ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:resolve
COPY src src
RUN ./mvnw -B -q -DskipTests package && cp target/*.jar app.jar

# ---- run stage: only the Java runtime and the app ----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /workspace/app.jar app.jar
USER app
# fit comfortably in Render's free 512 MB instance (measured ~360 MB under traffic with these settings):
# heap = half the container's memory, smaller thread stacks/metaspace/code cache, quick-start JIT, simple GC
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50 -Xss512k -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=64m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC"
# a small shop doesn't need Tomcat's default 200 request threads
ENV SERVER_TOMCAT_THREADS_MAX=20
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
