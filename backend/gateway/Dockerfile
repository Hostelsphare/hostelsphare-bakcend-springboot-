FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY gateway/pom.xml gateway/
RUN apk add --no-cache maven && mvn dependency:go-offline -pl gateway -am -B -q || true
COPY gateway gateway/
RUN mvn package -pl gateway -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
