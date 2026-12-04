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

## Phase 6 — Fondations Angular

1. **Pourquoi définir des interfaces TypeScript à partir des DTO REST ?**

   Elles donnent au frontend un contrat typé aligné sur l'API sans dépendre des entités JPA internes au backend.

2. **Pourquoi placer les appels HTTP dans des services ?**

   Les services centralisent l'accès à l'API et la mise à jour de l'état, tandis que les composants restent dédiés à l'affichage et aux interactions.

3. **Pourquoi combiner Observables et signaux ?**

   Les Observables représentent les réponses asynchrones de HttpClient; les signaux exposent simplement l'état courant des collections aux composants.

4. **Pourquoi charger les pages avec le routage paresseux ?**

   Chaque page est chargée lorsqu'elle est demandée, ce qui évite d'inclure tous les écrans dans le bundle initial.

5. **À quoi sert le proxy `/api` en développement ?**

   Il transmet les requêtes du serveur Angular au backend sur le port 5000 tout en gardant un préfixe et un contrat d'URL cohérents avec le proxy Nginx utilisé par Docker.

## Phase 7 — Fonctionnalités Angular

1. **Pourquoi séparer les pages des composants réutilisables ?**

   Les pages coordonnent les données et les actions métier; les composants partagés affichent les cartes, membres, soldes et confirmations avec une interface d'entrées et d'événements.

2. **Comment le formulaire empêche-t-il les montants invalides ?**

   Un validateur personnalisé exige un montant supérieur à zéro et vérifie qu'il comporte au plus deux décimales; les contraintes HTML complètent ce contrôle sans remplacer la validation Angular.

3. **Pourquoi vérifier qu'au moins un participant est sélectionné ?**

   Une dépense doit être répartie entre un ou plusieurs membres; le validateur de formulaire bloque donc l'envoi d'une liste vide.

4. **Comment le détail du groupe reste-t-il cohérent avec le backend ?**

   Il charge le groupe, ses membres, ses dépenses et ses soldes depuis les services REST; le calcul des soldes reste dans le backend et les erreurs API sont affichées.

5. **Pourquoi créer des pipes pour les montants et les soldes ?**

   Ils centralisent le formatage des devises et la formulation « à recevoir », « doit » ou « soldé » pour conserver un affichage cohérent dans toute l'application.

## Phase 8 — Tests Angular

1. **Pourquoi utiliser `HttpTestingController` pour les services ?**

   Il remplace le serveur pendant les tests et permet de vérifier précisément les requêtes HTTP, leurs paramètres, leurs corps et leurs réponses.

2. **Comment les tests vérifient-ils les états de chargement ?**

   Ils observent les signaux avant et après la réponse simulée, ce qui vérifie que le chargement suit réellement le cycle asynchrone.

3. **Pourquoi tester le conflit HTTP 409 lors de la suppression d'un membre ?**

   Ce cas confirme qu'une règle métier du backend reste visible au frontend et que l'erreur est propagée sans supprimer le membre localement.

4. **À quoi sert `RouterTestingHarness` ?**

   Il active les routes comme dans l'application et permet de vérifier les paramètres transmis aux pages ainsi que leur rendu après les réponses API simulées.

5. **Pourquoi tester les formulaires invalides en plus des formulaires valides ?**

   Ces tests garantissent qu'aucune requête ne part lorsque les champs ne respectent pas les règles métier et que les erreurs restent explicites.

## Phase 9 — Authentification

1. **Pourquoi utiliser un jeton JWT sans session serveur ?**

   L'API reste stateless et peut vérifier chaque requête à partir du jeton Bearer signé, sans conserver de session applicative.

2. **Comment les mots de passe sont-ils protégés ?**

   Le backend ne les stocke jamais en clair : il enregistre uniquement leur empreinte BCrypt et compare les empreintes lors de la connexion.

3. **Comment l'inscription empêche-t-elle l'élévation de privilèges ?**

   Le DTO d'inscription n'expose aucun champ de rôle; le service fixe toujours le rôle `UTILISATEUR`. Le rôle `ADMIN` est créé uniquement au démarrage depuis la configuration serveur.

4. **Comment un compte ne peut-il pas consulter les groupes d'un autre ?**

   Le propriétaire est associé au groupe; les services contrôlent l'accès au groupe avant de traiter ses membres, dépenses ou soldes, et masquent les groupes non autorisés avec une réponse 404.

5. **Pourquoi le jeton Angular n'est-il pas stocké dans le navigateur ?**

   Le conserver seulement en mémoire évite qu'il survive dans le stockage local; la contrepartie est qu'un rechargement de page ferme la session.

6. **Comment les identifiants d'administration et le secret JWT sont-ils protégés ?**

   Ils sont fournis au backend par des variables d'environnement et ne sont pas inscrits dans le dépôt. `.env.example` ne contient que des valeurs fictives, tandis que le fichier `.env` local est ignoré par Git.

## Phase 10 — Finitions

1. **Pourquoi conserver le rapport et le plan de présentation en Markdown avant leur export ?**

   Le format Markdown facilite la relecture, les corrections et le suivi des sources avant de produire les versions finales.

2. **Comment la démonstration montre-t-elle que le calcul monétaire est exact ?**

   Une dépense de 10,00 € répartie entre trois participants produit des parts de 3,34 €, 3,33 € et 3,33 €. L'allocation des centimes restants est déterministe et la somme des soldes est nulle.

3. **Que vérifie le lancement Docker depuis un clone propre ?**

   Il confirme que les images se construisent et que PostgreSQL, l'API, le frontend et Swagger fonctionnent depuis un clone propre sur les ports par défaut 4200 et 5000.

4. **Pourquoi la capture Swagger et le scénario de démonstration font-ils partie des livrables ?**

   La capture illustre le contrat OpenAPI et le scénario rend la présentation reproductible, de la création d'un groupe à l'explication des soldes.

5. **Comment les outils d'assistance et les sources sont-ils présentés ?**

   Le README et le rapport citent la documentation officielle consultée et déclarent l'utilisation de GitHub Copilot; le code et les choix doivent être expliqués pendant la soutenance.
