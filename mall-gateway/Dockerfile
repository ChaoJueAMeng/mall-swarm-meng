FROM eclipse-temurin:8-jre
WORKDIR /app
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
EXPOSE 8201
ENTRYPOINT ["java","-jar","/app/app.jar"]
