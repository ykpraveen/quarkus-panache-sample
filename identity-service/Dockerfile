FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml /workspace/pom.xml
COPY service-commons/pom.xml /workspace/service-commons/pom.xml
COPY identity-service/pom.xml /workspace/identity-service/pom.xml
COPY catalog-service/pom.xml /workspace/catalog-service/pom.xml
COPY order-service/pom.xml /workspace/order-service/pom.xml
COPY api-gateway/pom.xml /workspace/api-gateway/pom.xml
COPY service-commons/src /workspace/service-commons/src
COPY identity-service/src /workspace/identity-service/src
RUN mvn -q -Dmaven.test.skip=true -pl identity-service -am package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/identity-service/target/quarkus-app/ /app/
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/quarkus-run.jar"]