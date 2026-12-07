FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Copy executable jar
COPY vetautet-start/target/vetautet-start-1.0-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
