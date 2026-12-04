# Décisions techniques

## Phase 1 — Mise en place

- **Nommage :** respecter les conventions standard des frameworks, outils et types de fichiers. Employer le français ASCII pour les noms métier définis par le projet; conserver les noms techniques et les préfixes Git conventionnels, notamment `feature/`.
- **Dépôt de travail :** conserver le dépôt courant comme source de vérité. Toute migration future devra être décidée explicitement et préserver l'historique Git.
- **Angular :** utiliser Angular CLI 21.2.24, compatible avec la version minimale Node.js 20.19 déclarée dans `frontend/package.json`. Les versions exactes des dépendances sont verrouillées dans `package-lock.json`.
- **Tests Angular :** conserver le moteur Vitest généré par la version du CLI choisie.
- **Backend :** utiliser Spring Boot 3.5.16, Java 21 et Maven, conformément au cahier des charges.
- **Maven :** inclure le Maven Wrapper afin que le projet ne dépende pas d'une installation Maven globale.
- **Tests backend de démarrage :** utiliser H2 uniquement pour le profil de test; PostgreSQL reste la base de données d'exécution.
- **Audit npm :** ne pas appliquer `npm audit fix --force`, car la solution proposée rétrograde Angular CLI en version 18.2.21. Les vulnérabilités restantes concernent les outils de développement; l'audit des dépendances de production est propre. Réévaluer le correctif lors d'une mise à jour compatible du CLI et de Node.js.

## Phase 2 — Backend de base

- **Entités et API :** exposer `Groupe`, `Membre` et `Depense` via des DTO dédiés; les entités JPA ne sortent pas des services.
- **Suppression d'un groupe :** utiliser les cascades JPA du groupe vers ses membres et dépenses; une dépense référence ses membres sans cascade de suppression.
- **Suppression ou déplacement d'un membre :** refuser avec HTTP 409 si le membre intervient dans une dépense afin de préserver l'appartenance au groupe.
- **Validation :** appliquer Bean Validation aux DTO et vérifier dans le service les règles dépendant de plusieurs entités, notamment l'unicité des participants et leur appartenance au groupe.
- **Données de démonstration :** créer un groupe d'exemple seulement lorsque la base ne contient encore aucun groupe.
- **Erreurs API :** retourner le format `{horodatage, statut, message, chemin}` et des messages français pour les erreurs métier et de validation.
- **Tests :** utiliser MockMvc avec H2 pour valider les parcours HTTP, la validation des requêtes, les conflits métier et les suppressions en cascade.
- **Schéma initial :** laisser Hibernate mettre à jour le schéma PostgreSQL pendant le développement afin que le démarrage crée les tables nécessaires; la gestion des migrations pourra être introduite si le projet l'exige.

## Phase 3 — Calcul des soldes

- **Précision monétaire :** convertir les montants validés en centimes entiers pour les répartitions; reconvertir en `BigDecimal` à l'échelle 2 pour les réponses.
- **Centimes restants :** trier les participants par identifiant croissant et attribuer un centime supplémentaire aux premiers jusqu'à épuisement du reste.
- **Solde :** calculer pour chaque membre le total payé moins les parts dues; chaque dépense répartie exactement conserve une somme de soldes nulle.
- **API :** exposer les soldes avec `GET /api/groupes/{id}/soldes` et un DTO dédié.

## Phase 4 — Documentation Swagger

- **Bibliothèque OpenAPI :** utiliser springdoc-openapi 2.10.1, la version documentée pour Spring Boot 3.
- **Accès Swagger UI :** configurer `/swagger`; conserver `/v3/api-docs` pour le document OpenAPI JSON.
- **Contrat API :** documenter chaque endpoint, paramètre, corps de requête et réponse en français; décrire chaque champ de DTO avec un exemple.
- **Vérification :** tester la présence des chemins, opérations, réponses et schémas générés ainsi que l'accès à Swagger UI.

## Phase 5 — Conteneurisation Docker

- **Construction :** utiliser des images multi-étapes afin de ne conserver que les artefacts nécessaires dans les images d'exécution.
- **Orchestration :** lancer PostgreSQL, le backend et le frontend avec Docker Compose; attendre la santé de PostgreSQL avant le démarrage du backend, puis celle du backend avant le frontend.
- **Construction Maven :** appeler Maven depuis l'image `maven:3.9.9-eclipse-temurin-21-alpine` plutôt que le Wrapper, qui téléchargerait une seconde distribution pendant le build.
- **Persistance :** conserver les données PostgreSQL dans le volume nommé `postgres_data`, indépendant du cycle de vie des conteneurs.
- **Réseau et accès :** utiliser les noms de services Compose pour les communications internes; exposer l'application sur le port `4200` et le backend sur le port `5000`. Nginx transmet `/api` au backend.
- **Image Nginx :** utiliser `nginx:1.29-alpine`. L'image `nginx:stable-alpine` récupérée pendant les essais présentait un script d'entrée vide et empêchait le démarrage du frontend; l'image versionnée a été vérifiée et fonctionne.
- **Configuration locale :** fournir `.env.example` avec des valeurs fictives; les identifiants réels restent dans `.env`, ignoré par Git.
