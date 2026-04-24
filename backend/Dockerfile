# ActivityMonitor API - Multi-stage Docker build
# Java 21 + Spring Boot 3.3

FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Maven wrapper ve pom.xml'leri kopyala
COPY pom.xml .
COPY activitymonitor-domain/pom.xml activitymonitor-domain/
COPY activitymonitor-application/pom.xml activitymonitor-application/
COPY activitymonitor-adapters-web/pom.xml activitymonitor-adapters-web/
COPY activitymonitor-adapters-persistence/pom.xml activitymonitor-adapters-persistence/
COPY activitymonitor-adapters-storage/pom.xml activitymonitor-adapters-storage/
COPY activitymonitor-adapters-messaging/pom.xml activitymonitor-adapters-messaging/
COPY activitymonitor-api/pom.xml activitymonitor-api/

# Maven wrapper
COPY .mvn/ .mvn/
COPY mvnw .
RUN chmod +x mvnw

# Bağımlılıkları indir (cache katmanı)
# RUN ./mvnw dependency:go-offline -B

# Kaynak kodları kopyala
COPY activitymonitor-domain/src activitymonitor-domain/src
COPY activitymonitor-application/src activitymonitor-application/src
COPY activitymonitor-adapters-web/src activitymonitor-adapters-web/src
COPY activitymonitor-adapters-persistence/src activitymonitor-adapters-persistence/src
COPY activitymonitor-adapters-storage/src activitymonitor-adapters-storage/src
COPY activitymonitor-adapters-messaging/src activitymonitor-adapters-messaging/src
COPY activitymonitor-api/src activitymonitor-api/src

# Build
RUN ./mvnw package -DskipTests -pl activitymonitor-api -am

# Runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Güvenlik: root olmayan kullanıcı
RUN addgroup -S activitymonitor && adduser -S activitymonitor -G activitymonitor
USER activitymonitor

COPY --from=builder /app/activitymonitor-api/target/activitymonitor-api-*.jar app.jar

EXPOSE 8080

# Java 21 Virtual Threads aktif
ENTRYPOINT ["java", \
            "-XX:+UseVirtualThreads", \
            "-XX:MaxRAMPercentage=75.0", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", "app.jar"]
