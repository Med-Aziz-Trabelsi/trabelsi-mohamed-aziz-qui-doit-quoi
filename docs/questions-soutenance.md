# Questions de soutenance

## Phase 1 — Mise en place

1. **Pourquoi séparer le frontend et le backend ?**

   Cette séparation clarifie les responsabilités : Angular gère l'interface et Spring Boot expose les règles et les données via une API.

2. **Pourquoi utiliser des composants Angular standalone ?**

   Ils déclarent directement leurs dépendances et évitent la configuration de modules NgModule pour les nouvelles fonctionnalités.

3. **Pourquoi garder Java 21 comme version cible ?**

   C'est la version retenue dans le cahier des charges; les environnements de build et de déploiement doivent donc rester compatibles.

4. **Pourquoi utiliser le Maven Wrapper ?**

   Il permet de lancer Maven avec une version contrôlée par le projet sans exiger une installation Maven globale.

5. **Pourquoi H2 est-il uniquement utilisé pour les tests ?**

   Il fournit une base isolée et rapide pour les tests; l'application utilise PostgreSQL en fonctionnement normal.

## Phase 2 — Backend de base

1. **Pourquoi les contrôleurs retournent-ils des DTO plutôt que des entités JPA ?**

   Les DTO définissent le contrat REST sans exposer la structure interne de persistance ni les relations lazy des entités.
2. **Où sont vérifiées les règles qui impliquent plusieurs entités ?**

   Elles sont vérifiées dans les services, qui chargent les groupes et membres concernés avant d'enregistrer une dépense.
3. **Pourquoi le payeur et chaque participant doivent-ils appartenir au groupe de la dépense ?**

   Cette règle garantit que les dépenses et les soldes futurs sont cohérents à l'intérieur d'un seul groupe.
4. **Pourquoi un membre utilisé dans une dépense ne peut-il pas être supprimé ou déplacé ?**

   La dépense garde des références vers son payeur et ses participants; supprimer ou déplacer le membre rendrait ces références incohérentes.
5. **Comment les erreurs de l'API restent-elles cohérentes ?**

   Un gestionnaire global traduit les erreurs métier, de validation et d'intégrité en réponses HTTP avec le même format JSON et un message explicite.

## Phase 3 — Calcul des soldes

1. **Pourquoi convertir les montants en centimes entiers pour la répartition ?**

   L'arithmétique entière évite les erreurs d'arrondi et garantit que chaque centime est affecté.

2. **Comment le centime restant est-il attribué lors d'un partage inégal ?**

   Les participants sont triés par identifiant croissant; les premiers reçoivent chacun un centime supplémentaire jusqu'à épuisement du reste.

3. **Comment interpréter un solde positif ou négatif ?**

   Le solde est le total payé moins les parts dues : un montant positif est à recevoir et un montant négatif est à rembourser.

4. **Le payeur doit-il participer à la dépense ?**

   Non. Le payeur avance le montant total, tandis que seules les parts des participants lui sont imputées dans le calcul.

5. **Pourquoi la somme des soldes d'un groupe est-elle nulle ?**

   Pour chaque dépense, le montant ajouté au payeur est égal à la somme exacte des parts soustraites aux participants.

## Phase 4 — Documentation Swagger

1. **À quoi sert springdoc-openapi dans l'application ?**

   La bibliothèque génère le document OpenAPI à partir des contrôleurs et annotations, puis expose une interface Swagger UI pour explorer l'API.

2. **Pourquoi attribuer un tag à chaque contrôleur ?**

   Les tags regroupent les opérations par ressource dans Swagger UI et facilitent la consultation des endpoints.

3. **Quelles informations une opération doit-elle documenter ?**

   Son objectif, ses paramètres, son corps de requête éventuel et les réponses HTTP possibles avec leur structure.

4. **À quoi servent les descriptions et exemples de `@Schema` ?**

   Ils rendent les champs et valeurs attendues compréhensibles dans le schéma OpenAPI et les exemples affichés par Swagger UI.

5. **Comment vérifier que la documentation couvre l'API ?**

   Les tests examinent `/v3/api-docs` pour vérifier tous les chemins, opérations, réponses et champs de DTO, puis testent l'accès à `/swagger`.

## Phase 5 — Conteneurisation Docker

1. **Pourquoi utiliser des constructions multi-étapes ?**

   Elles séparent les outils de compilation de l'image d'exécution et évitent d'embarquer Maven ou Node.js dans les conteneurs qui servent l'application.

2. **Comment les services se trouvent-ils dans Docker Compose ?**

   Ils communiquent sur le réseau Compose en utilisant leurs noms de service, par exemple `db` pour PostgreSQL et `backend` pour l'API.

3. **Comment les données PostgreSQL sont-elles conservées ?**

   Le volume nommé `postgres_data` survit à l'arrêt et à la recréation des conteneurs; il n'est supprimé qu'avec une action explicite qui supprime ce volume.

4. **Quel est le rôle du proxy Nginx ?**

   Nginx sert les fichiers Angular et transmet les requêtes commençant par `/api` au backend, ce qui permet au navigateur d'utiliser une même origine.

5. **Comment l'ordre de démarrage des services est-il assuré ?**

   Les contrôles de santé vérifient PostgreSQL et le backend; les dépendances Compose attendent que chaque service requis soit sain avant de démarrer le suivant.
