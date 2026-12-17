FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S contextgate && adduser -S -G contextgate contextgate

WORKDIR /app
COPY build/libs/infsys.jar app.jar

USER contextgate

EXPOSE 8080 8888

ENTRYPOINT ["java", "-jar", "app.jar"]
