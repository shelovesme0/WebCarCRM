# Backend image for hosting (Render). Build context: the backend directory.
# Stage 1 builds the jar with Maven on JDK 17; tests are run separately (they need a database).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Stage 2: only the JRE and the jar.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 1001 app
COPY --from=build /app/target/webcarcrm-*.jar app.jar
USER app
# The free instance has 512 MB of RAM: keep the heap and threads small.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
# Production profile: no development defaults for JWT_SECRET, database or CORS (application-prod.yml).
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
