FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp package

FROM tomcat:10.1-jdk21-temurin
ENV CATALINA_OPTS="-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"
COPY --from=build /build/target/SqlConnection/WEB-INF/lib/postgresql-*.jar /usr/local/tomcat/lib/
RUN sed -i 's/port="8080"/address="0.0.0.0" port="${PORT:-8080}"/' /usr/local/tomcat/conf/server.xml
COPY --from=build /build/target/SqlConnection.war /usr/local/tomcat/webapps/ROOT.war
