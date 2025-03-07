FROM hydrogene-dependencies AS frontend-build
# On crée un workspace pour le frontend
WORKDIR /frontend
# On copie le reste du code source du frontend
COPY ./hydrogen_frontend/public ./public
COPY ./hydrogen_frontend/src ./src
# On build le frontend
RUN npm run build

FROM hydrogene-dependencies AS backend-build
# On crée un workspace pour le backend
WORKDIR /app
# On copie le cache des dépendances Maven
COPY --from=hydrogene-dependencies /root/.m2 /root/.m2
# On copie le code source dans notre workspace
COPY ./src ./src
# On copie le build du frontend depuis l'image frontend-build
COPY --from=frontend-build /frontend/build ./hydrogen_frontend/build
# On compile le projet
RUN mvn clean install

FROM openjdk:17-jdk
WORKDIR /app
# On copie le fichier jar qu'on a produit depuis l'image backend-build dans notre workspace en le renommant app.jar
COPY --from=backend-build /app/target/project-2024.1.0.0-SNAPSHOT.jar app.jar
# On lance l'application
ENTRYPOINT ["java", "-jar", "app.jar", "--spring"]