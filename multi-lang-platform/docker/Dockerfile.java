FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY services/java-core-engine/pom.xml .
COPY services/java-core-engine/src ./src
RUN apk add --no-cache maven
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
