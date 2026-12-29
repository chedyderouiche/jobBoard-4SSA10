# Bibliothèque universitaire – Projet AWD (4SSA10, ESPRIT)

Plateforme de gestion d'une bibliothèque universitaire en **architecture microservices** : catalogue de livres, emprunts, amendes, utilisateurs, réservations et notifications.

Tout le projet démarre avec **Docker Compose** ; le front React appelle uniquement l'**API Gateway**, sécurisée par **Keycloak**.

## Équipe

| Membre | Microservice | Port | Base de données | 2 entités |
|--------|--------------|------|-----------------|-----------|
| Chayma | Livres (`/api/books`, `/api/categories`) | 8081 | MongoDB | Book – Category |
| Fatma | Emprunts (`/api/loans`) | 8082 | PostgreSQL | Loan – LoanExtension |
| Chedy | Amendes (`/api/fines`, `/api/payments`) | 8083 | PostgreSQL | Fine – Payment |
| Rayen | Utilisateurs (`/api/users`) | 8084 | MySQL | User (+ Role) |
| Itaf | Réservations (`/api/reservations`) | 8085 | Redis | Reservation – WaitingList |
| Fatma | Notifications (`/api/notifications`) | 8086 | MySQL | Notification |

**Parties communes (Fatma)** : Eureka, API Gateway, configuration Keycloak, Dockerfiles et `docker-compose.yml`, base du front React.

## Architecture

| Composant | Rôle | Adresse |
|-----------|------|---------|
| Front React (Vite) | Interface, appelle uniquement la gateway | http://localhost:5173 |
| API Gateway | Point d'entrée unique, vérification du JWT, routage `lb://`, CORS, Swagger agrégé | http://localhost:8080 |
| Eureka | Découverte de services | http://localhost:8761 |
| Keycloak | Génère les JWT (realm `BibliothequeRealm`) | http://localhost:8099 |
| RabbitMQ | Messages asynchrones vers Notifications | http://localhost:15672 |

- **Sécurité** : Keycloak est utilisé **uniquement dans la gateway** (OAuth2 Resource Server). Sans token valide → 401.
- **Communication synchrone (OpenFeign)** : Emprunts → Utilisateurs + Livres (utilisateur existe, livre disponible, stock −1 / +1) ; Réservations → Livres.
- **Communication asynchrone (RabbitMQ)** : `LOAN_CREATED`, `USER_CREATED`, `BOOK_ADDED`, `FINE_CREATED`, `BOOK_AVAILABLE_FOR_RESERVATION`, consommés par Notifications.
- **Une base de données par service** : MongoDB, PostgreSQL, MySQL, Redis.

## Inscription et login (gateway + Keycloak)

- `POST /auth/register` : la gateway appelle Utilisateurs qui enregistre l'utilisateur en base, puis la gateway crée le même compte dans Keycloak.
- `POST /auth/login` (email + mot de passe) : la gateway demande à Utilisateurs de vérifier l'utilisateur en base ; s'il existe, la gateway demande à Keycloak de générer son JWT et le renvoie (`accessToken`, valable 1 heure).

Le JWT obtenu se met dans **Authorize** de Swagger pour appeler les autres API.

## Lancer le projet

Prérequis : Docker (Colima sur Mac) avec le plugin Compose, Node.js.

```bash
git clone https://github.com/chedyderouiche/jobBoard-4SSA10.git
cd jobBoard-4SSA10
docker compose up --build -d      # 14 conteneurs : bases, RabbitMQ, Keycloak, Eureka, gateway, 6 services
docker compose ps                 # tous "Up"

cd Frontend/bibliotheque-front
npm install
npm run dev                       # http://localhost:5173
```

Keycloak garde sa configuration dans `data/keycloak` (non versionné) : demander l'archive `keycloak-data.zip` à l'équipe et la décompresser à la racine du projet avant le premier démarrage.

Swagger de tous les services : http://localhost:8080/swagger-ui.html (choisir la définition en haut à droite).

Les données sont conservées dans des volumes Docker : `docker compose down` les garde, `docker compose down -v` les supprime.

## Structure du dépôt

```
├── Backend/
│   ├── eureka-server/
│   ├── gateway/
│   ├── livre-service/
│   ├── emprunt-service/
│   ├── amendes-service/
│   ├── user-service/
│   ├── reservation-service/
│   └── notification-service/
├── Frontend/bibliotheque-front/   application React (Vite)
├── database/init-postgres.sql     crée emprunts_db et amendes_db
├── Documentation/
├── docker-compose.yml
└── README.md
```

## Organisation Git

- `main` : version stable, intégrée par **pull requests**.
- Une branche par membre pour son microservice (ex. `emprunt`, `feature/microservice-amendes`, `feature/microservice-reservations`).