FROM eclipse-temurin:21.0.3_9-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew build -x test --parallel

FROM openjdk:21-jdk
LABEL authors="Fivesec"
WORKDIR /app
COPY --from=build /app/build/libs/dns-1.0.jar .
EXPOSE 8080
CMD ["java","-Djava.security.egd=file:/dev/./urandom", "-jar", "dns-1.0.jar"]