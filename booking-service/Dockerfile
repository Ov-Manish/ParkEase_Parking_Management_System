
# SINGLE STAGE DOCKER FILE :

#FROM eclipse-temurin:21-jre-alpine
#WORKDIR /app
#COPY target/*.jar app.jar
#EXPOSE 8084
#ENTRYPOINT ["java" , "-jar" , "app.jar"]


# UPDATED VERSION [MULTI STAGE DOCKER FILE ]

FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build


#   COPY pom.xml FIRST SO DOCKER CACHES DOWNLOADED DEPENDECIES
COPY pom.xml .
RUN mvn dependency:go-offline -B


#   COPY source code and package the JAR
COPY src ./src
RUN mvn package -Dmaven.test.skip=true -B


# STAGE 2 :  JRE RUNTIME IMAGE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","app.jar"]