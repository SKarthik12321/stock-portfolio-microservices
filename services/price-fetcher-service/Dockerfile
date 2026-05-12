FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY config-server/pom.xml config-server/
COPY eureka-server/pom.xml eureka-server/
COPY api-gateway/pom.xml api-gateway/
COPY services/auth-service/pom.xml services/auth-service/
COPY services/user-service/pom.xml services/user-service/
COPY services/portfolio-service/pom.xml services/portfolio-service/
COPY services/price-fetcher-service/pom.xml services/price-fetcher-service/
COPY services/alert-service/pom.xml services/alert-service/
COPY services/notification-service/pom.xml services/notification-service/
COPY services/report-service/pom.xml services/report-service/
COPY services/price-fetcher-service/src services/price-fetcher-service/src
RUN mvn -pl services/price-fetcher-service -am clean package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /build/services/price-fetcher-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
