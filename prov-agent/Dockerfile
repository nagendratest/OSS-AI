FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY . /app
RUN mvn -pl prov-agent -am clean package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/prov-agent/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
