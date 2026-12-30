# Java 17 (comme <java.version> dans le pom.xml)
FROM eclipse-temurin:17

# Port d'execution de MS3
EXPOSE 8083

# Copier le jar genere par "mvnw clean install" dans l'image
ADD target/group-service-0.0.1-SNAPSHOT.jar group-service.jar

# Commande lancee au demarrage du conteneur
ENTRYPOINT ["java", "-jar", "/group-service.jar"]