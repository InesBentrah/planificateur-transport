FROM maven:3.9.9 AS build
# On crée un workspace
WORKDIR /app
# On copie le fichier pom.xml dans notre workspace
COPY ./pom.xml ./
# On télécharge les dépendances sans construire le projet
RUN mvn dependency:go-offline
# On copie le code source dans notre workspace
COPY ./src ./src
# On copie le build du frontend dans notre workspace
# Attention ! Cette ligne fail si le frontend n'a pas été buildé avant
COPY ./hydrogen_frontend/build ./hydrogen_frontend/build
# On compile le projet
RUN mvn clean package

FROM openjdk:17-jdk
WORKDIR /app
# On copie le fichier jar qu'on a produit depuis l'image maven "build" dans notre workspace en le renommant app.jar
COPY --from=build /app/target/project-2024.1.0.0-SNAPSHOT.jar app.jar
# On lance l'application
ENTRYPOINT ["java", "-jar", "app.jar", "--spring"]