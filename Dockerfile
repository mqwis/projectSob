# Сборка серверного jar: в образ копируется только модуль server,
# поэтому вместо корневого settings.gradle.kts (где есть :app) берётся
# deploy/settings-server.gradle.kts.
FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY gradlew gradle.properties ./
COPY gradle ./gradle
COPY server ./server
COPY deploy/settings-server.gradle.kts ./settings.gradle.kts
RUN chmod +x gradlew && ./gradlew :server:bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/server/build/libs/server-1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
