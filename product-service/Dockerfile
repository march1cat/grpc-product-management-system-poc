FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY product-service-0.0.1.jar app.jar

EXPOSE 9090

ENTRYPOINT ["sh", "-c", "java -jar app.jar"]