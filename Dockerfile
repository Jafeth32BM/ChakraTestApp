FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY pom.xml settings.gradle ./
COPY src ./src

RUN ./gradlew clean build -x test

FROM eclipse-temurin:17-jre-jammy


EXPOSE 8080

COPY --from=build /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]