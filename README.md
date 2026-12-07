# Plateforme de gestion de rendez-vous médicaux

Mini-projet « Développement Avancé » (Sujet 1) : des patients réservent un créneau dans le calendrier d'un médecin, et une notification est envoyée automatiquement à la création du rendez-vous.

Stack : Java 21, Spring Boot 3.3.2, Spring Cloud 2023.0.3, Maven, RabbitMQ, base H2 en mémoire pour chaque service.

## Architecture

```mermaid
flowchart LR
    client([Client / Postman]) -->|"HTTP + JWT"| gateway["api-gateway :8888<br/>validation JWT, rôles"]

    gateway -->|"/auth/**"| auth["auth-service :8081"]
    gateway -->|"/doctors/**"| doctor["doctor-service :8082"]
    gateway -->|"/appointments/**"| appointment["appointment-service :8083"]
    gateway -->|"/notifications/**"| notification["notification-service :8084<br/>WebFlux"]

    appointment -->|"REST, réservation du créneau"| doctor
    appointment -->|"appointment.created"| rabbit{{"RabbitMQ :5672<br/>appointment.exchange"}}
    rabbit -->|"appointment.notification.queue"| notification

    eureka[("discovery-server :8761<br/>Eureka")]
    gateway -.->|"enregistrement et résolution"| eureka
    auth -.-> eureka
    doctor -.-> eureka
    appointment -.-> eureka
    notification -.-> eureka
```

Traits pleins : appels HTTP et messages. Traits pointillés : enregistrement dans Eureka.

| Exigence du sujet | Réalisation |
|---|---|
| 3 microservices minimum | `auth-service`, `doctor-service`, `appointment-service`, `notification-service` |
| 1 Gateway + 1 Discovery | `api-gateway` (Spring Cloud Gateway), `discovery-server` (Eureka) |
| JWT obligatoire | `auth-service` émet le token (claim `role`), la gateway le valide et applique les rôles |
| Communication asynchrone | RabbitMQ : événement `appointment.created` |
| 1 service en WebFlux | `notification-service` (`Flux`, flux SSE) |
| 1 test de contrat | Spring Cloud Contract : `doctor-service` (producteur) / `appointment-service` (consommateur) |

### Scénario de réservation

1. Le patient se connecte (`POST /auth/login`) et reçoit un JWT.
2. `POST /appointments {doctorId, slotId}` : la gateway valide le JWT, vérifie le rôle PATIENT et ajoute `X-User-Name` / `X-User-Role`.
3. `appointment-service` appelle `doctor-service` (nom Eureka, load balancer) pour réserver le créneau. Un créneau déjà pris renvoie 409.
4. Le rendez-vous est enregistré, puis l'événement `appointment.created` est publié sur RabbitMQ (JSON).
5. `notification-service` consomme l'événement, enregistre la notification et la pousse en temps réel sur le flux SSE du patient.

## Services

| Service | Port | Rôle |
|---|---|---|
| `discovery-server` | 8761 | annuaire Eureka |
| `api-gateway` | 8888 | point d'entrée unique, JWT, rôles |
| `auth-service` | 8081 | comptes (mots de passe BCrypt), émission des JWT |
| `doctor-service` | 8082 | médecins et créneaux de disponibilité, réservation interne |
| `appointment-service` | 8083 | rendez-vous, publication des événements |
| `notification-service` | 8084 | notifications (WebFlux), consommation RabbitMQ |

### Routes exposées par la gateway

| Route | Rôle |
|---|---|
| `POST /auth/login`, `POST /auth/register` | public |
| `POST /auth/register-doctor`, `POST /doctors`, `GET /notifications` | ADMIN |
| `POST /doctors/{id}/slots` | DOCTOR, ADMIN |
| `POST /appointments` | PATIENT |
| `GET /doctors`, `GET /doctors/{id}`, `GET /doctors/{id}/slots?status=FREE` | tout utilisateur authentifié |
| `GET /appointments/me`, `GET /appointments/{id}` | tout utilisateur authentifié (un patient ne voit que les siens) |
| `GET /notifications/me`, `GET /notifications/stream` (SSE) | tout utilisateur authentifié (uniquement ses notifications) |

La gateway supprime les en-têtes `X-User-*` envoyés par le client et les remplace par ceux du token vérifié. `/internal/**` n'est pas routé : seul `appointment-service` appelle `doctor-service` pour réserver un créneau.

### Données de démonstration

- Comptes : `admin/admin123`, `dr.sami/doctor123`, `dr.leila/doctor123`.
- `doctor-service` crée 2 médecins avec 4 créneaux libres chacun (le lendemain à partir de 9h).
- Le secret JWT par défaut (`jwt.secret`) est destiné au développement : définir `JWT_SECRET` (base64, 256 bits minimum) pour `auth-service` **et** `api-gateway` (même valeur).

## Lancer

Prérequis : Java 21+ (ex. `C:\Program Files\Java\jdk-23`), Maven, Docker, Node.js / npm (pour l'interface web).

### Démarrage rapide (Windows PowerShell — 1 commande)

Les scripts `start-all.ps1` et `stop-all.ps1` lancent toute la pile (RabbitMQ, les 6 services dans des onglets Windows Terminal, et le frontend React sur `http://localhost:5173`) :

```powershell
# Première installation du frontend (une seule fois)
cd frontend; npm install; cd ..

# Lancer toute la pile (utiliser -Build pour recompiler les JARs)
.\start-all.ps1 -Build

# Tout arrêter
.\stop-all.ps1
```

### Démarrage manuel

**1. RabbitMQ**

```bash
docker compose up -d
```

Identifiants par défaut : `guest/guest`, interface http://localhost:15672. Le port 5672 doit être libre : si un autre RabbitMQ tourne déjà dessus (`docker ps`), l'arrêter, ou fournir ses identifiants aux deux services qui l'utilisent (voir Dépannage).

**2. Les six services**, un terminal chacun, dans cet ordre :

```bash
cd discovery-server    && mvn spring-boot:run   # attendre qu'il soit démarré
cd auth-service        && mvn spring-boot:run
cd doctor-service      && mvn spring-boot:run
cd appointment-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd api-gateway         && mvn spring-boot:run   # en dernier
```

Utiliser `mvn` et non `./mvnw` (le wrapper télécharge Maven 3.10.0). Vérifier sur http://localhost:8761 que les 5 services (hors discovery-server) sont `UP`, ce qui peut prendre environ 30 secondes.

Pour consommer moins de mémoire (ou sous Windows si le chemin du projet contient des accents), construire les jars (`mvn -o -DskipTests package`) et lancer `java -Xmx256m -jar target/<service>-1.0.0.jar` : cela évite une JVM Maven par service.

**3. Interface Web (`frontend/`)**

```bash
cd frontend
npm install   # première fois uniquement
npm run dev   # accessible sur http://localhost:5173
```

**4. Arrêt** : `Ctrl+C` dans chaque terminal, puis `docker compose down`.

### Dépannage

- `ACCESS_REFUSED - Login was refused` au démarrage de `notification-service` ou `appointment-service` : le RabbitMQ qui répond sur 5672 n'accepte pas `guest/guest`. Arrêter l'ancien conteneur puis relancer `docker compose up -d`, ou définir avant le démarrage des deux services :

  ```bash
  export SPRING_RABBITMQ_USERNAME=<utilisateur> SPRING_RABBITMQ_PASSWORD=<mot de passe>   # fish : set -x NOM valeur
  ```

- `503` de la gateway : le service ciblé n'est pas encore enregistré dans Eureka. Attendre ou vérifier ses logs.
- Une notification n'arrive pas : vérifier dans l'interface RabbitMQ que la file `appointment.notification.queue` a 1 consommateur.

## Collection Postman

`postman/mini-projet.postman_collection.json` : 24 requêtes dans 5 dossiers (authentification, médecins et créneaux, rendez-vous, notifications, sécurité de la gateway).

1. Importer le fichier dans Postman.
2. Lancer toute la pile (voir ci-dessus).
3. Exécuter la collection entière (Collection Runner) ou les requêtes une par une, dans l'ordre.

L'URL (`http://localhost:8888`) et le patient (`aymen`, mot de passe `secret1`) sont écrits en dur. Seuls les tokens et identifiants renvoyés par l'API sont enregistrés dans des variables de la collection pour enchaîner les requêtes. Chaque requête contient un test (onglet « Test Results »). Le compte `aymen` existe après la première exécution : le 409 de l'inscription aux exécutions suivantes est accepté.

Flux temps réel (SSE), à lancer pendant qu'un rendez-vous est réservé depuis Postman :

```bash
curl -N -H "Authorization: Bearer <token du patient>" http://localhost:8888/notifications/stream
```

## Tests

| Module | Contenu |
|---|---|
| `auth-service` | inscription, connexion, contenu du JWT, doublon de nom d'utilisateur |
| `api-gateway` | filtre JWT : 401 sans token ou token modifié ou expiré, 403 selon le rôle, routes publiques, `/internal` non routé |
| `doctor-service` | tests de contrat générés (réservation OK, créneau déjà pris, créneau inconnu) |
| `appointment-service` | client `doctor-service` testé contre les stubs du contrat |
| `notification-service` | `/notifications/me` filtré par utilisateur, flux SSE en temps réel |

### Test de contrat

L'ordre compte : le producteur publie les stubs, puis le consommateur les utilise.

```bash
(cd doctor-service && mvn clean install)   # génère et exécute les tests, publie les stubs dans ~/.m2
(cd appointment-service && mvn test)       # le client est testé contre les stubs (StubRunner)
```

Les contrats sont dans `doctor-service/src/test/resources/contracts/`. Le plugin `spring-cloud-contract-maven-plugin` est épinglé en 4.1.2 dans `doctor-service/pom.xml` : les versions 4.1.3 et 4.1.4 exigent Java 22.

Les autres modules se testent avec `mvn test` (sans que la pile soit démarrée).
