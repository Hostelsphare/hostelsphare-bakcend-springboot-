FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY core-api/pom.xml core-api/
RUN apk add --no-cache maven && mvn dependency:go-offline -pl core-api -am -B -q || true
COPY core-api core-api/
RUN mvn package -pl core-api -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/core-api/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
