# Qui Doit Quoi

Application web de partage des dépenses entre amis ou colocataires. Créez un groupe, ajoutez les dépenses communes et consultez les soldes de chaque membre.

## Technologies

- Frontend : Angular standalone, TypeScript strict et SCSS.
- Backend : Spring Boot 3, Java 21 et Maven.
- Base de données : PostgreSQL.
- Documentation API : Swagger UI.
- Conteneurisation : Docker Compose.

## Avancement

Les socles Angular et Spring Boot sont en place. L'API REST et sa documentation Swagger sont disponibles; la conteneurisation et l'interface fonctionnelle restent à réaliser.

## Structure

```text
frontend/   Application Angular
backend/    API REST Spring Boot
docs/       Décisions, avancement et suivi GitHub
```

## Prérequis

- Node.js compatible avec Angular 21 (voir `frontend/package.json`).
- JDK 21 pour le backend; le Maven Wrapper est fourni.
- Docker Compose v2 lorsque la phase de conteneurisation sera terminée.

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

Le backend nécessite PostgreSQL pour fonctionner. L'environnement local Docker et la commande de démarrage complète seront documentés après la phase de conteneurisation.

## API disponible

- Groupes : `GET` et `POST /api/groupes`; `GET`, `PUT` et `DELETE /api/groupes/{id}`; `GET /api/groupes/{id}/soldes`.
- Membres : `GET` et `POST /api/membres`; `GET`, `PUT` et `DELETE /api/membres/{id}`. La liste accepte le filtre facultatif `groupeId`.
- Dépenses : `GET` et `POST /api/depenses`; `GET`, `PUT` et `DELETE /api/depenses/{id}`. La liste accepte le filtre facultatif `groupeId`.

Les ressources sont échangées sous forme de DTO JSON. Une dépense vérifie que son payeur et ses participants appartiennent au groupe choisi. Un membre associé à une dépense ne peut pas être supprimé ni déplacé vers un autre groupe.

Une base vide est initialisée avec un groupe et des données de démonstration.

Lorsque le backend est lancé, Swagger UI est disponible sur `http://localhost:8080/swagger` et le document OpenAPI JSON sur `http://localhost:8080/v3/api-docs`.
