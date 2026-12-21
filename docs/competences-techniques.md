# Compétences mobilisées dans le projet

Cette synthèse recense les compétences techniques mobilisées pendant le projet avec l'assistance de GitHub Copilot. Elle décrit le travail réalisé; l'étudiant doit pouvoir expliquer et défendre les choix et le code.

## Développement web

- **Angular et TypeScript strict :** composants standalone, injection avec `inject()`, routes paresseuses, formulaires réactifs et séparation entre pages, composants et services.
- **Signaux Angular et mode zoneless :** `signal` représente un état réactif modifiable; `set` et `update` le font évoluer; `computed` dérive une valeur telle qu'une liste triée. Les signaux de chargement et d'erreur pilotent aussi l'interface. Angular 21 utilise par défaut la détection zoneless; les signaux et le mode zoneless sont deux notions distinctes. Les requêtes HTTP restent asynchrones via `HttpClient` et RxJS.
- **SCSS et interface adaptative :** tokens visuels partagés, composants stylés, états de focus clavier, contrastes et adaptation aux petits écrans.
- **Java 21 et Spring Boot :** API REST JSON, contrôleurs, services, dépôts, DTO, validation, gestion explicite des erreurs et documentation OpenAPI.
- **Données et montants :** PostgreSQL et JPA; `BigDecimal` côté Java et calcul des répartitions en unités mineures pour éviter les erreurs d'arrondi.
- **Sécurité applicative :** authentification JWT Bearer, mots de passe hachés, rôles, contrôle de propriété des groupes, validation des données et jetons d'action à usage limité.

## Qualité et livraison

- **Tests :** tests unitaires et d'intégration du backend, tests des services et composants Angular, vérification du contrat OpenAPI et tests des formulaires.
- **Docker Compose :** construction des images, orchestration de PostgreSQL, du backend et du frontend, contrôles de santé et conservation des données dans un volume.
- **Débogage et vérification :** utilisation des tests, du build, de Prettier, de `git diff --check` et du navigateur pour vérifier les parcours, le responsive et le clavier.
- **Git et GitHub :** branches de fonctionnalité, commits Conventional Commits, Pull Requests, revue des changements et synchronisation avec `main`.
- **Assistance par IA :** recherche ciblée dans le dépôt, génération et revue de changements limités, exécution des vérifications et validation dans le navigateur. Les décisions, la confidentialité et la validation finale restent sous contrôle humain.

## Exemples à montrer au professeur

- Signaux d'état dans un composant : `frontend/src/app/pages/groupes/groupes-page.ts` et `frontend/src/app/pages/groupes/groupes-page.html`.
- Signaux de collection et `computed` : `frontend/src/app/core/services/groupe.service.ts`.
- Gestion des chargements et erreurs : `frontend/src/app/core/api/etat-requetes.ts`.
- Contrat OpenAPI et sécurité Bearer : `backend/src/main/java/com/trabelsi/quidoitquoi/configuration/OpenApiConfiguration.java`.
- Calcul des soldes et tests : `backend/src/main/java/com/trabelsi/quidoitquoi/service/SoldeService.java` et les tests associés.
- Environnement de démonstration : `docker-compose.yml` et les instructions de `README.md`.
- Consignes réutilisables de développement full-stack : `.github/skills/fullstack-angular-springboot/SKILL.md`.
