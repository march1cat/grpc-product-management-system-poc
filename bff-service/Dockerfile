FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

ENV PRODUCT_SERVICE="static://127.0.0.1:9090" 
ENV COMMENT_SERVICE="static://127.0.0.1:9091" 


COPY bff-service-0.0.1.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -jar app.jar"]