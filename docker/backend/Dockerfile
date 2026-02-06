# Base image
FROM eclipse-temurin:17-jdk-alpine

# Working directory
WORKDIR /app

# Argument for JAR file
ARG JAR_FILE

# Copy JAR
COPY ${JAR_FILE} app.jar

# JVM options
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Expose port (will be overridden by K8s or Docker)
EXPOSE 8080

# Entry point
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
