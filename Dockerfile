FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle/ gradle/
COPY app/build.gradle.kts app/gradle.properties app/
COPY server/build.gradle.kts server/gradle.properties server/
COPY server/src/ server/src/
RUN ./gradlew --no-daemon -Pkotlin.compiler.execution.strategy=in-process :server:bootJar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/server/build/libs/*.jar app.jar
ENV SERVER_PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]