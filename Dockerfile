FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
COPY . .
RUN ./gradlew clean build -x test

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN addgroup --system spring && adduser --system spring --ingroup spring
RUN mkdir logs && chown spring:spring logs
USER spring:spring

COPY --from=build /app/build/libs/*.jar app.jar
