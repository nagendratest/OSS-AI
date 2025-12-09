FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY . /app
RUN mvn -pl mcp-service -am clean package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/mcp-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
