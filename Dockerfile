FROM gradle:jdk21-alpine AS builder

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar LaudoAPI.jar

EXPOSE 9101

ENTRYPOINT ["java", "-Duser.timezone=America/Sao_Paulo", "-jar", "LaudoAPI.jar"]
