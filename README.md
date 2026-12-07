# eBanking — Application distribuée

Application de gestion des bénéficiaires et des virements, avec une interface web et un assistant bancaire.

## Architecture

```text
Frontend React (5173)
        |
API Gateway (8888) ---- Eureka (8761)
        |
        +-- beneficiary-service (8081) --+
        +-- transfer-service (8082) -----+-- Axon Server (8124)
        +-- chat-bot-service (8083)      |
                    |                   +-- Projections H2 par service
                    +-- API Gateway
```

- **discovery-service** : annuaire des services.
- **gateway-service** : point d'entrée HTTP et routage vers les services enregistrés.
- **beneficiary-service** : création et consultation des bénéficiaires.
- **transfer-service** : création, consultation et changement d'état des virements.
- **chat-bot-service** : reconnaît des mots-clés et consulte les services via `McpToolsService`. L'implémentation actuelle utilise des appels HTTP ; elle ne comporte ni modèle de langage ni serveur MCP complet.
- **frontend** : interface React avec les onglets Bénéficiaires, Virements et Assistant IA.

Les services métier suivent **CQRS / Event Sourcing** : une commande est validée par un agrégat, qui produit un événement conservé dans Axon Server. Les projections alimentent H2 pour les lectures. La projection peut être disponible légèrement après la réponse à une commande.

## Prérequis

- JDK **21**, avec `JAVA_HOME` pointant vers ce JDK.
- Docker et Docker Compose, moteur démarré.
- Node.js et npm ; Node.js 22 est utilisé pour le frontend.
- Accès Internet pour télécharger les dépendances.

Le Maven Wrapper est fourni : aucune installation Maven séparée n'est nécessaire.

```powershell
java -version
.\mvnw.cmd -version
docker version
node -v
npm -v
```

Les commandes suivantes sont à exécuter depuis la racine du projet, sauf indication contraire. Sous Linux/macOS, remplacer `.\mvnw.cmd` par `./mvnw`.

## 1. Démarrer Axon Server

```powershell
docker compose up -d
docker compose logs -f axon-server
```

Interface : <http://localhost:8024>. Le port de communication des services est `8124`.

Le fichier `docker-compose.yml` configure l'initialisation automatique du contexte `default`. Si un ancien conteneur non initialisé est déjà utilisé :

```powershell
docker exec axon-server java -jar /axonserver/axonserver-cli.jar init-cluster
```

Cette initialisation est destinée à un serveur non initialisé, pas à chaque démarrage. Vérifier les contextes :

```powershell
docker exec axon-server java -jar /axonserver/axonserver-cli.jar contexts
```

## 2. Autoriser les appels du navigateur

Le frontend appelle directement `http://localhost:8888` depuis `http://localhost:5173`.
Avant de compiler, ajouter `globalcors` sous le bloc **existant** `spring.cloud.gateway` dans `gateway-service/src/main/resources/application.yml`, en conservant la configuration `discovery` :

```yaml
spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      globalcors:
        add-to-simple-url-handler-mapping: true
        cors-configurations:
          '[/**]':
            allowedOrigins:
              - "http://localhost:5173"
            allowedMethods:
              - GET
              - POST
              - PUT
              - OPTIONS
            allowedHeaders: "*"
```

Ne pas créer un second bloc `spring` dans le fichier.

## 3. Compiler le backend

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd package -DskipTests
```

Le projet utilise Java 21. En cas de `release version 21 not supported`, corriger `JAVA_HOME` puis vérifier `.\mvnw.cmd -version`.
Arrêter les applications utilisant les JAR avant un `clean`, notamment sous Windows.

## 4. Démarrer les services

Ouvrir **un terminal par service**, depuis la racine. Attendre le démarrage d'Eureka avant les autres services.

### Terminal 1 — Annuaire Eureka

```powershell
java -jar discovery-service/target/discovery-service-1.0.0.jar
```

Ouvrir <http://localhost:8761>.

### Terminal 2 — Gateway

```powershell
java -jar gateway-service/target/gateway-service-1.0.0.jar
```

### Terminal 3 — Bénéficiaires

```powershell
java -jar beneficiary-service/target/beneficiary-service-1.0.0.jar
```

### Terminal 4 — Virements

```powershell
java -jar transfer-service/target/transfer-service-1.0.0.jar
```

### Terminal 5 — Assistant

```powershell
java -jar chat-bot-service/target/chat-bot-service-1.0.0.jar --gateway.base-url=http://localhost:8888
```

L'option est nécessaire en exécution locale : la configuration du chatbot contient par défaut `http://gateway-service:8888`, un nom qui n'est pas automatiquement résolu sur la machine hôte.

Attendre que les services apparaissent dans Eureka avant de tester les routes du gateway. Docker Compose démarre uniquement Axon Server ; les applications Java sont lancées séparément.

## 5. Démarrer le frontend

Dans un nouveau terminal :

```powershell
cd frontend
npm ci
npm run dev
```

Ouvrir <http://localhost:5173>. Utiliser cette adresse exacte pour correspondre à l'origine CORS autorisée.

Compilation du frontend :

```powershell
npm run build
```

## 6. Tester les API

### Test automatisé du bénéficiaire

Depuis la racine, avec le service démarré :

```powershell
.\scripts\test-beneficiary.ps1
```

Le script crée un bénéficiaire, vérifie une réponse HTTP 200 et un UUID valide, puis contrôle les données dans la projection. Chaque exécution crée un nouveau bénéficiaire.

### Créer et consulter un bénéficiaire via le gateway

```powershell
$body = @{
    nom = "Alami"
    prenom = "Mohamed"
    rib = "123456789012345678901234"
    typePersonne = "PHYSIQUE"
} | ConvertTo-Json

$id = Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8888/beneficiary-service/commands/beneficiaries" `
    -ContentType "application/json" -Body $body

$id
Invoke-RestMethod "http://localhost:8888/beneficiary-service/queries/beneficiaries"
```

Le RIB doit contenir exactement **24 chiffres**. Les types acceptés sont `PHYSIQUE` et `MORALE`.

### Créer et exécuter un virement

```powershell
$body = @{
    sourceRib = "123456789012345678901234"
    destinationRib = "234567890123456789012345"
    amount = 1500
    type = "NORMAL"
} | ConvertTo-Json

$transferId = Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8888/transfer-service/commands/transfers" `
    -ContentType "application/json" -Body $body

Invoke-RestMethod -Method Put `
    -Uri "http://localhost:8888/transfer-service/commands/transfers/$transferId/status" `
    -ContentType "application/json" -Body '{"state":"EXECUTED"}'

Invoke-RestMethod "http://localhost:8888/transfer-service/queries/transfers"
```

- Montant strictement supérieur à **100 DH**.
- Solde simulé de **10 000 DH** : les montants supérieurs sont refusés.
- Types : `NORMAL`, `INSTANTANE`.
- État initial : `PENDING`.
- États : `PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`.
- Passage direct de `REJECTED` ou `CANCELED` vers `EXECUTED` interdit.

### Interroger l'assistant

```powershell
Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8888/chat-bot-service/chat" `
    -ContentType "application/json" -Body '{"query":"Liste mes beneficiaires"}'
```

Autre exemple : `Affiche mes virements`.

## Accès utiles

- Frontend : <http://localhost:5173>
- Eureka : <http://localhost:8761>
- Axon Server : <http://localhost:8024>
- Gateway : `http://localhost:8888`
- Console H2 bénéficiaires : <http://localhost:8081/h2-console>
  - URL JDBC : `jdbc:h2:mem:beneficiarydb`
- Console H2 virements : <http://localhost:8082/h2-console>
  - URL JDBC : `jdbc:h2:mem:transferdb`
- Identifiants H2 : utilisateur `sa`, mot de passe vide.

Les bases H2 sont en mémoire et sont recréées au redémarrage. Les événements et les projections ont des cycles de vie distincts ; ne pas considérer H2 comme un stockage durable.

## Dépannage

- **`AXONIQ-4003` avec `AXONIQ-1302` dans les logs** : vérifier que le contexte Axon `default` existe, puis initialiser le serveur si nécessaire (étape 1).
- **Erreur de sérialisation** : vérifier dans les deux services métier que `axon.serializer.general`, `events` et `messages` valent `jackson`, puis reconstruire et redémarrer.
- **Gateway 503 / route indisponible** : vérifier les services dans Eureka et attendre la propagation de leur enregistrement.
- **Erreur CORS dans le navigateur** : appliquer l'étape 2 puis reconstruire et redémarrer le gateway.
- **Chatbot inaccessible au gateway** : lancer le chatbot avec `--gateway.base-url=http://localhost:8888`.
- **Port déjà occupé** : arrêter l'ancienne instance, notamment celle lancée depuis l'IDE.
- **Liste pas encore actualisée après création** : rafraîchir après le traitement de la projection.

## Arrêter le projet

Utiliser `Ctrl+C` dans chaque terminal Java et dans celui du frontend, puis :

```powershell
docker compose stop
```

Cette commande arrête l'infrastructure sans supprimer le conteneur ni ses volumes.
