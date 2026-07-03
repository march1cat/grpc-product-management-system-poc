FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY comment-service-0.0.1.jar app.jar

EXPOSE 9091

ENTRYPOINT ["sh", "-c", "java -jar app.jar"]