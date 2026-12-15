FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y wget
RUN wget -q https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.1/postgresql-42.7.1.jar -O /app/postgresql.jar
COPY TaskService.java .
RUN javac -cp /app/postgresql.jar TaskService.java
EXPOSE 8080
CMD ["java", "-cp", ".:/app/postgresql.jar", "TaskService"]
