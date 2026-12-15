FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY NotificationService.java .
RUN javac NotificationService.java
EXPOSE 8080
CMD ["java", "NotificationService"]
