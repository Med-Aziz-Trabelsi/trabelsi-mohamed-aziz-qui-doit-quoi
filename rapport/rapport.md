# Rapport de projet — Qui Doit Quoi

> Brouillon de travail à relire et compléter avant export. Les informations personnelles et institutionnelles restent sous forme de placeholders.

## Page de garde

- **Titre :** Qui Doit Quoi — application de partage des dépenses
- **Auteur :** [Nom et prénom]
- **Formation :** [Formation]
- **Établissement :** [Établissement]
- **Encadrement :** [Nom de l'encadrant]
- **Année universitaire :** [Année]

## 1. Contexte et objectifs

Les dépenses d'un logement partagé, d'un voyage ou d'une activité de groupe sont souvent avancées par une seule personne puis réparties entre plusieurs participants. Un suivi manuel rend les remboursements difficiles à vérifier et peut introduire des erreurs d'arrondi.

« Qui Doit Quoi » centralise les groupes, leurs membres et leurs dépenses. L'application calcule la part de chaque participant et présente le solde de chaque membre : une valeur positive représente une somme à recevoir et une valeur négative une somme à rembourser.

Les objectifs sont de proposer une interface simple en français, une API REST documentée, une répartition monétaire exacte, une isolation des groupes entre comptes et un lancement reproductible avec Docker Compose.

## 2. Analyse des besoins

### Acteurs

- **Utilisateur :** crée un compte, gère ses groupes et consulte leurs dépenses et soldes.
- **Administrateur :** dispose d'une portée globale pour l'administration des groupes.

### Principales histoires utilisateur

- En tant qu'utilisateur, je peux créer et modifier un groupe avec son nom, sa description et sa devise.
- En tant qu'utilisateur, je peux ajouter des membres au groupe et enregistrer les dépenses communes.
- En tant qu'utilisateur, je peux répartir une dépense à parts égales entre des participants du même groupe.
- En tant qu'utilisateur, je peux consulter les soldes du groupe et identifier qui doit recevoir ou rembourser une somme.
- En tant qu'utilisateur, je peux m'inscrire, me connecter et ne consulter que mes propres groupes.
- En tant que développeur, je peux consulter le contrat de l'API dans Swagger UI et lancer l'application avec Docker Compose.

## 3. Conception

### Architecture

```mermaid
flowchart LR
    Navigateur["Navigateur — Angular"]
    Proxy["Nginx — fichiers statiques et proxy /api"]
    API["API REST — Spring Boot"]
    Base["PostgreSQL"]
    Navigateur --> Proxy
    Proxy -->|"/api"| API
    API --> Base
```

Le frontend Angular présente les pages et envoie les requêtes HTTP. En production, Nginx sert les fichiers compilés et transmet `/api` à l'API Spring Boot. Le backend valide les DTO, applique les règles métier et accède à PostgreSQL avec Spring Data JPA. Swagger UI expose le contrat OpenAPI.

### Modèle de données

```mermaid
erDiagram
    UTILISATEUR ||--o{ GROUPE : possede
    GROUPE ||--o{ MEMBRE : contient
    GROUPE ||--o{ DEPENSE : regroupe
    MEMBRE ||--o{ DEPENSE : paie
    DEPENSE }o--o{ MEMBRE : repartit
```

Un groupe appartient à un utilisateur. Il contient des membres et des dépenses. Chaque dépense référence un payeur, son groupe et un ou plusieurs participants. Le montant est stocké en `BigDecimal` à deux décimales; l'attribution des parts est effectuée en centimes entiers.

### Parcours de navigation

```text
/connexion
/inscription
/groupes
/groupes/nouveau
/groupes/:id
/groupes/:id/modifier
/groupes/:groupeId/depenses/nouvelle
/depenses/:id/modifier
```

Les pages sont chargées à la demande. Les routes de gestion sont protégées par une garde d'authentification.

## 4. Choix techniques

- **Angular standalone et TypeScript strict :** composants autonomes, routes paresseuses et contrats typés avec l'API.
- **Signaux :** état réactif des services et de l'interface, sans ajouter de bibliothèque d'état.
- **Formulaires réactifs :** validation des montants et des participants avant l'envoi au backend.
- **Spring Boot 3 et Java 21 :** API REST, validation des requêtes, services métier et persistance JPA.
- **DTO :** séparation du contrat JSON et des entités persistées; les contrôleurs n'exposent pas les entités JPA.
- **PostgreSQL :** stockage persistant; H2 sert aux tests backend.
- **Calcul monétaire :** répartition en centimes, tri des participants par identifiant avant allocation du reste, et conservation d'une somme de soldes égale à zéro.
- **Authentification :** JWT stateless signé HS256, mots de passe hachés avec BCrypt et rôles `ADMIN` et `UTILISATEUR`.
- **Docker Compose :** orchestration de PostgreSQL, du backend et du frontend avec contrôles de santé et volume persistant.

## 5. Réalisation

### API REST

L'API fournit les opérations CRUD des groupes, des membres et des dépenses, ainsi que `GET /api/groupes/{id}/soldes`. Les données sont échangées sous forme de DTO JSON et les erreurs suivent le format commun `{horodatage, statut, message, chemin}`.

Les ressources protégées vérifient la propriété du groupe avant de traiter ses membres, ses dépenses ou ses soldes. Les groupes historiques sans propriétaire sont attribués à l'administrateur initial configuré côté serveur.

### Interface Angular

L'interface comprend les pages de connexion et d'inscription, la liste des groupes, le détail d'un groupe, les formulaires de groupe et de dépense, ainsi que les composants réutilisables de cartes, de membres, de confirmation et de résumé des soldes. Les appels HTTP et la logique d'état sont centralisés dans des services.

### Règle de partage

Pour une dépense de montant `M` et `n` participants, le montant est converti en centimes entiers puis divisé en parts égales. Les centimes restants sont attribués dans l'ordre croissant des identifiants des participants. Ainsi, chaque centime est affecté exactement une fois et la somme des soldes du groupe reste nulle.

### Documentation et déploiement

Swagger UI est disponible sur `/swagger`, avec le document OpenAPI sur `/v3/api-docs`. Docker Compose lance PostgreSQL, le backend et le frontend; le volume nommé `postgres_data` conserve les données.

## 6. Documentation Swagger

La documentation OpenAPI décrit les contrôleurs, les paramètres, les corps de requête, les réponses et les schémas de DTO en français. L'interface Swagger permet d'explorer les ressources et les routes d'authentification.

![Capture de Swagger UI](../docs/swagger.png)

## 7. Tests et vérifications

| Vérification                                                                  | Résultat observé                                                                                                              |
| ----------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| `.\mvnw.cmd clean test` depuis `backend/`                                     | Réussi — 18 tests                                                                                                             |
| `npm test` depuis `frontend/`                                                 | Réussi — 37 tests                                                                                                             |
| `npm run build` depuis `frontend/`                                            | Réussi                                                                                                                        |
| `docker compose --env-file .env.example config --quiet`                       | Réussi                                                                                                                        |
| Vérification Prettier des documents Markdown livrés                           | Réussie                                                                                                                       |
| `git diff --check`                                                            | Réussi                                                                                                                        |
| Tests Docker isolés d'inscription, d'accès ADMIN et d'isolation entre comptes | Réussis                                                                                                                       |
| Vérification Docker depuis un clone propre                                    | Réussie avec redirection temporaire des ports hôtes : backend sain, frontend HTTP 200 et chemins OpenAPI attendus accessibles |

Les tests backend couvrent notamment les contrats HTTP, l'authentification, les accès et le calcul des soldes. Les tests Angular couvrent les services HTTP, les composants, les formulaires et les routes.
La vérification depuis le clone propre a utilisé une redirection temporaire des ports hôtes pour isoler l'environnement; les ports par défaut déclarés dans Compose restent inchangés.

## 8. Gestion du projet

Le travail est organisé par phases et branches `feature/`, avec suivi par Issues et intégration par Pull Requests. Les phases 6 à 9 ont été livrées ensemble dans la PR #11. Les critères de validation et les commandes exécutées sont consignés dans les documents de suivi du dépôt.

## 9. Difficultés rencontrées et réponses apportées

- **Centimes non divisibles également :** utiliser des centimes entiers et un ordre déterministe d'allocation du reste.
- **Protection des données entre comptes :** associer un propriétaire à chaque groupe et vérifier l'accès côté services.
- **Compatibilité avec les bases existantes :** attribuer les groupes historiques sans propriétaire lors du provisionnement de l'administrateur.
- **Configuration des secrets :** utiliser des variables d'environnement et conserver `.env` hors du dépôt.
- **Reproductibilité :** construire des images multi-étapes et ordonner le démarrage des services avec des contrôles de santé.

## 10. Bilan et perspectives

Le périmètre obligatoire couvre la gestion des groupes, membres et dépenses, le calcul des soldes, la documentation API, les tests, l'authentification et le lancement conteneurisé. La phase de finitions a confirmé la construction et le démarrage depuis un clone propre avec un mapping isolé. Le lancement sur les ports par défaut reste à vérifier lorsque ceux-ci sont disponibles.

Les remboursements optimisés entre plusieurs membres sont une extension optionnelle et ne font pas partie du périmètre livré. Les évolutions éventuelles devront être décidées après la remise du projet et rester distinctes des exigences actuelles.

## 11. Sources externes et outils

- Angular, documentation officielle : <https://angular.dev/>
- Spring Boot, documentation de référence : <https://docs.spring.io/spring-boot/reference/>
- Java 21, documentation API : <https://docs.oracle.com/en/java/javase/21/>
- PostgreSQL 16, documentation : <https://www.postgresql.org/docs/16/>
- Docker Compose, documentation : <https://docs.docker.com/compose/>
- springdoc-openapi, documentation : <https://springdoc.org/>
- GitHub Copilot, documentation : <https://docs.github.com/en/copilot>

GitHub Copilot a été utilisé comme outil d'assistance au développement. Les choix, le code et les résultats de tests doivent être compris et validés avant la soutenance.
