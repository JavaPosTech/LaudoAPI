FROM gradle:jdk21-alpine AS builder

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew :laudos-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/laudos-service/build/libs/*.jar laudos-service.jar

EXPOSE 9101

ENTRYPOINT ["java", "-jar", "laudos-service.jar"]
