
# SINGLE STAGE DOCKER FILE :

#FROM eclipse-temurin:21-jre-alpine
#WORKDIR /app
#COPY target/*.jar app.jar
#EXPOSE 8085
#ENTRYPOINT ["java" , "-jar" , "app.jar"]


# MULTI STAGE DOCKER FILE :

#   STAGE 1 : BUILD THE JAR INSIDE DOCKER
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build


# 1. COPY pom.xml first SO DOCKER CACHES DOWNLOAD DEPENDENCIES

COPY pom.xml .
RUN  mvn dependency:go-offline -B

# 2. COPY SOURCE CODE ABD PACKAGE THE JAR FILE
COPY src ./src
RUN mvn package -Dmaven.test.skip=true -B

#   STAGE 2 : JRE ENVIRONMENT IMAGE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java","-jar","app.jar"]

