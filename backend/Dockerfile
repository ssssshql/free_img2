# Build stage
FROM maven:3.9.11-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy pom.xml and download dependencies first (better caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy the jar file from builder stage
COPY --from=builder /build/target/freeimg2-*.jar app.jar

# Expose the application port
EXPOSE 8080

# Set environment variable for profile
ENV SPRING_PROFILES_ACTIVE=prod

# JVM options
ENV JAVA_OPTS="-Xms512m -Xmx1g"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
