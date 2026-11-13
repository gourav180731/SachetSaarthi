# ==========================================
# Stage 1: Build Application
# ==========================================
FROM eclipse-temurin:22-jdk-jammy AS builder

WORKDIR /build

# Copy Maven wrapper & POM files
COPY backend/pom.xml .
COPY backend/app/pom.xml app/

# Cache dependencies
RUN ./mvnw dependency:go-offline -B || true

# Copy source code and build production jar
COPY backend/app/src app/src
RUN mvn clean package -DskipTests -Dmaven.compiler.release=22

# ==========================================
# Stage 2: Minimal Hardened Runtime
# ==========================================
FROM eclipse-temurin:22-jre-jammy

# Create unprivileged system user (Non-Negotiable Security Invariant)
RUN groupadd -g 10001 sachetgroup && \
    useradd -u 10001 -g sachetgroup -s /bin/bash -m sachetuser

WORKDIR /app

# Copy artifact from builder
COPY --from=builder --chown=sachetuser:sachetgroup /build/app/target/sachetsaarthi-app-*.jar app.jar

# Configuration directories
RUN mkdir -p /app/storage /app/logs && \
    chown -R sachetuser:sachetgroup /app

USER sachetuser

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-Xms512m -Xmx2048m -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError"

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
