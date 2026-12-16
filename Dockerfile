# Builds the frontend and the backend, then runs both as one Spring Boot app on port 8080.
#
#   docker build -t nuclera .
#   docker run --rm -p 8080:8080 nuclera

# 1. Frontend: TypeScript + React compiled to static files in dist/
FROM node:26-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Backend: the frontend goes into Spring's static folder, then tests run and the jar is built
FROM eclipse-temurin:27-jdk AS backend
WORKDIR /app/backend
COPY backend/.mvn .mvn
COPY backend/mvnw backend/pom.xml ./
# Download dependencies in their own layer, so code changes don't download them again
RUN ./mvnw -B -q dependency:go-offline
COPY backend/src src
COPY --from=frontend /app/frontend/dist src/main/resources/static
RUN ./mvnw -B package && cp target/*.jar app.jar

# 3. Runtime: only a JRE and the jar, running as a non-root user
FROM eclipse-temurin:27-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=backend /app/backend/app.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
