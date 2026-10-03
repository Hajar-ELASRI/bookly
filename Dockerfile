FROM node:24-alpine AS frontend-build
WORKDIR /workspace/frontend

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /workspace/backend

COPY backend/pom.xml ./
RUN mvn --batch-mode dependency:go-offline

COPY backend/src ./src
COPY --from=frontend-build /workspace/frontend/dist/frontend/browser ./src/main/resources/static
RUN mvn --batch-mode -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S bookly && adduser -S bookly -G bookly
COPY --from=backend-build --chown=bookly:bookly /workspace/backend/target/bookly-api-0.0.1-SNAPSHOT.jar ./bookly.jar

USER bookly:bookly
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/bookly.jar"]
