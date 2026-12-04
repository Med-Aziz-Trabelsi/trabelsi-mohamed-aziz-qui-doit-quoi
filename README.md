# Qui Doit Quoi

Application web de partage des dépenses entre amis ou colocataires. Créez un groupe, ajoutez les dépenses communes et consultez les soldes de chaque membre.

## Technologies

- Frontend : Angular standalone, TypeScript strict et SCSS.
- Backend : Spring Boot 3, Java 21 et Maven.
- Base de données : PostgreSQL.
- Documentation API : Swagger UI.
- Conteneurisation : Docker Compose.

## Avancement

Le socle Angular et Spring Boot est en place. Les fonctionnalités, l'API Swagger et le lancement Docker seront documentés au fur et à mesure de leur implémentation.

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

- `GET`, `POST`, `PUT` et `DELETE /api/groupes`
- `GET`, `POST`, `PUT` et `DELETE /api/membres` (filtre facultatif `groupeId`)
- `GET`, `POST`, `PUT` et `DELETE /api/depenses` (filtre facultatif `groupeId`)

Les ressources sont échangées sous forme de DTO JSON. Une dépense vérifie que son payeur et ses participants appartiennent au groupe choisi. Un membre associé à une dépense ne peut pas être supprimé ni déplacé vers un autre groupe.

Une base vide est initialisée avec un groupe et des données de démonstration. La documentation Swagger sera ajoutée dans la phase dédiée.
