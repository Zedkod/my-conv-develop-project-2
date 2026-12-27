FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:17-jre AS runtime

WORKDIR /app

COPY --from=build /app/target/finance-manager-1.0.0.jar app.jar

# Команда запуска
ENTRYPOINT ["java", "-cp", "app.jar", "finance.Main"]