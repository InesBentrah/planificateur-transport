#FROM maven:3.9.9-eclipse-temurin-17-alpine
FROM maven:3.9-eclipse-temurin-23-alpine

WORKDIR /app

# Installer Node et npm
RUN apk add --update nodejs npm
RUN apk add --update npm

# Copier les fichiers package.json et package-lock.json du projet React puis installer les dépendances npm
COPY hydrogen_frontend/package.json ./hydrogen_frontend/
COPY hydrogen_frontend/package-lock.json ./hydrogen_frontend/
RUN npm --prefix ./hydrogen_frontend install

# Copier le pom du projet Spring Boot, puis installer les dépendances Maven
COPY pom.xml .
RUN mvn dependency:go-offline

# Copier les fichiers des projets Spring Boot et React
COPY src/ src/
COPY hydrogen_frontend/ ./hydrogen_frontend/

# CMD : copier le build react dans le projet, build Maven et lancer le jar
CMD npm run build --prefix ./hydrogen_frontend \
  && mvn clean package \
  && java -jar target/*.jar --spring
