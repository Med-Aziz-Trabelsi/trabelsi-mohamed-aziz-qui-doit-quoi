# Qui Doit Quoi

Application web de partage des dépenses entre amis ou colocataires. Créez un groupe, ajoutez les dépenses communes et consultez les soldes de chaque membre.

## Technologies

- Frontend : Angular standalone, TypeScript strict et SCSS.
- Backend : Spring Boot 3, Java 21 et Maven.
- Base de données : PostgreSQL.
- Documentation API : Swagger UI.
- Conteneurisation : Docker Compose.

## Avancement

Les socles Angular et Spring Boot sont en place. L'API REST, sa documentation Swagger et l'environnement Docker Compose sont disponibles; l'interface fonctionnelle reste à réaliser.

## Structure

```text
frontend/   Application Angular
backend/    API REST Spring Boot
docs/       Décisions, avancement et suivi GitHub
```

## Prérequis

- Node.js compatible avec Angular 21 (voir `frontend/package.json`).
- JDK 21 pour exécuter les tests backend hors Docker; le Maven Wrapper est fourni.
- Docker Engine et Docker Compose v2.

## Vérifications du socle

Depuis la racine du dépôt, installer les dépendances :

```powershell
Set-Location frontend
npm install
```

Pour lancer l'interface dans un terminal :

```powershell
Set-Location frontend
npm start
```

Pour vérifier l'interface :

```powershell
Set-Location frontend
npm test
npm run build
```

Pour exécuter les tests backend :

```powershell
Set-Location backend
.\mvnw.cmd test
```

## Lancement avec Docker Compose

Depuis la racine du dépôt, créer le fichier local d'environnement à partir du modèle :

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Les valeurs du modèle sont fictives. Modifier les identifiants dans `.env` pour l'environnement local; ce fichier est ignoré par Git.

Construire les images et démarrer PostgreSQL, le backend et le frontend :

```powershell
docker compose up --build
```

Cette commande reste attachée au terminal. Pour démarrer les services en arrière-plan :

```powershell
docker compose up --build -d
docker compose ps
```

Accès locaux :

- Application Angular : `http://localhost:4200`
- API REST : `http://localhost:5000/api/groupes` (et autres ressources sous `/api`)
- Swagger UI : `http://localhost:5000/swagger`
- Santé du backend : `http://localhost:5000/actuator/health`

Le proxy Nginx transmet les requêtes `/api` du frontend au backend. Le volume nommé `postgres_data` conserve les données PostgreSQL lorsque les conteneurs sont arrêtés ou recréés. Pour arrêter les services sans supprimer les données :

```powershell
docker compose down
```

## API disponible

- Groupes : `GET` et `POST /api/groupes`; `GET`, `PUT` et `DELETE /api/groupes/{id}`; `GET /api/groupes/{id}/soldes`.
- Membres : `GET` et `POST /api/membres`; `GET`, `PUT` et `DELETE /api/membres/{id}`. La liste accepte le filtre facultatif `groupeId`.
- Dépenses : `GET` et `POST /api/depenses`; `GET`, `PUT` et `DELETE /api/depenses/{id}`. La liste accepte le filtre facultatif `groupeId`.

Les ressources sont échangées sous forme de DTO JSON. Une dépense vérifie que son payeur et ses participants appartiennent au groupe choisi. Un membre associé à une dépense ne peut pas être supprimé ni déplacé vers un autre groupe.

Une base vide est initialisée avec un groupe et des données de démonstration.

Lorsque le backend est lancé directement, Swagger UI est disponible sur `http://localhost:8080/swagger` et le document OpenAPI JSON sur `http://localhost:8080/v3/api-docs`. Avec Docker Compose, le backend est accessible sur le port `5000`.
