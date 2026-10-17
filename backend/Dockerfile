# =========================================
# STAGE 1 : BUILD the jar using Maven
# =========================================
FROM maven:3.9-eclipse-temurin-17 AS build

# Work inside the /app folder
WORKDIR /app

# Copy only pom.xml first, then download dependencies.
# Docker remembers this step, so next builds are faster.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Now copy our source code and build the jar
COPY src ./src
RUN mvn clean package -DskipTests -B


# =========================================
# STAGE 2 : RUN the jar with small Java image
# =========================================
FROM eclipse-temurin:17-jre

WORKDIR /app

# Take only the jar from stage 1
COPY --from=build /app/target/*.jar app.jar

# Our app runs on port 8080
EXPOSE 8080

# Limit Java memory to 512 MB (good for 8 GB laptop), then start the app
ENTRYPOINT ["java", "-Xmx512m", "-jar", "app.jar"]