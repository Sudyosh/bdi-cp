# Stage 1: Build the application with Java 24
FROM eclipse-temurin:24-jdk AS build
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Download dependencies (optional step for caching)
RUN ./mvnw dependency:go-offline

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:24-jdk

# Install necessary dependencies
RUN apt-get update && apt-get install -y fontconfig && apt-get clean

# Setup directories
VOLUME /tmp
WORKDIR /app

# Copy built jar and resources
COPY --from=build /app/target/*.jar /app/app.jar

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
