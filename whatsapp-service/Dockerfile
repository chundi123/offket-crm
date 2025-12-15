# Use OpenJDK 17 as the base image
FROM openjdk:17-jdk-slim

# Set the working directory
WORKDIR /app

# Copy the JAR file into the container
COPY target/whatsapp-service-*.jar app.jar

# Expose the port the app runs on
EXPOSE 8085

# Create a non-root user to run the application
RUN addgroup --system javauser &&\
    adduser --system --group javauser

# Change ownership of the app files to the javauser
RUN chown -R javauser:javauser /app

# Switch to the non-root user
USER javauser

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]