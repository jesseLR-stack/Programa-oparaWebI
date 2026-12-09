# Etapa 1: compila a aplicação (gera target/loja-web.war)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# Etapa 2: Apache Tomcat 9 (Java EE 8 / javax.servlet)
# Os dados de conexão vêm das variáveis DB_URL, DB_USER e DB_PASSWORD.
FROM tomcat:9.0-jdk17-temurin
ENV TZ=America/Araguaina
RUN rm -rf /usr/local/tomcat/webapps/*
# Publicada como ROOT: a aplicação responde na raiz "/"
COPY --from=build /app/target/loja-web.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
