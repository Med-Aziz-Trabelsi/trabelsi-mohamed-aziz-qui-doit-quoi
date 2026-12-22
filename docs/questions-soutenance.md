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

1. **Pourquoi convertir les montants en unités mineures entières pour la répartition ?**

   L'arithmétique entière évite les erreurs d'arrondi et garantit que chaque unité mineure de la devise est affectée.

2. **Comment l'unité mineure restante est-elle attribuée lors d'un partage inégal ?**

   Les participants sont triés par identifiant croissant; les premiers reçoivent chacun une unité mineure supplémentaire jusqu'à épuisement du reste.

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

## Phase 11 — Améliorations Angular

1. **Pourquoi proposer une liste de devises plutôt qu'un champ libre ?**

   Une liste rend les choix courants plus faciles et cohérents, tout en conservant une option personnalisée pour les devises qui ne sont pas prédéfinies.

2. **Pourquoi utiliser le code TND tout en affichant DT ?**

   TND est le code de devise à trois lettres utilisé par le contrat API et les outils de formatage; DT reste un libellé familier pour le dinar tunisien.

3. **Changer la devise convertit-il les dépenses déjà enregistrées ?**

   Non. La devise identifie l'unité utilisée par le groupe; aucune conversion de taux de change n'est effectuée et les montants sont conservés.

4. **Comment la précision des montants dépend-elle de la devise ?**

   Le backend et le formulaire utilisent le nombre de décimales associé à la devise. Le dinar tunisien accepte les millimes; une devise avec moins de décimales ne peut pas être choisie si cela rendrait une dépense existante impossible à représenter.

5. **Comment la page publique cohabite-t-elle avec les écrans privés ?**

   La racine affiche la présentation aux visiteurs et propose l'inscription ou la connexion. Les comptes déjà connectés sont dirigés vers leurs groupes, tandis que les routes de groupes et de dépenses restent protégées par la garde d'authentification.

## Phase 12 — Profil et changement de mot de passe

1. **Pourquoi demander le mot de passe actuel avant de le remplacer ?**

   Cette vérification protège le compte si une session déjà ouverte est utilisée par une personne non autorisée; le nouveau mot de passe est ensuite haché avec BCrypt.

2. **Pourquoi le courriel et le rôle sont-ils affichés en lecture seule ?**

   Le modèle de compte ne contient que ces informations. Le rôle est attribué côté serveur et la modification du courriel attend la vérification email afin d'éviter de perdre l'accès au compte.

3. **Pourquoi la session reste-t-elle active après le changement ?**

   L'API utilise des JWT stateless sans mécanisme de révocation; le jeton courant reste valide jusqu'à son expiration. Une révocation immédiate de toutes les sessions demanderait une gestion supplémentaire des jetons côté serveur.

## Phase 13 — Vérification email et récupération

1. **Pourquoi vérifier l'adresse courriel avant la première connexion ?**

   La vérification confirme que le nouvel utilisateur peut recevoir les liens nécessaires au compte, notamment la récupération de mot de passe.

2. **Comment un lien de vérification ou de récupération est-il protégé ?**

   Le lien contient une valeur aléatoire à usage unique; seule son empreinte SHA-256 est stockée et chaque jeton expire après une durée définie.

3. **Pourquoi les anciens comptes restent-ils accessibles après l'ajout de la vérification ?**

   La nouvelle colonne de vérification a une valeur par défaut vraie pour les comptes déjà enregistrés; seules les nouvelles inscriptions commencent en attente de confirmation.

4. **Comment la demande de récupération limite-t-elle l'énumération des comptes ?**

   La réponse publique est identique que l'adresse existe ou non; le message ne révèle pas l'état du compte.

5. **Que se passe-t-il sans configuration SMTP ?**

   L'application reste disponible, mais les opérations qui doivent envoyer un courriel retournent une erreur explicite. Aucun compte non vérifié n'est conservé si l'envoi de son lien échoue.

6. **La livraison réelle des courriels a-t-elle été validée ?**

   Oui, un courriel de vérification envoyé par Gmail a été reçu et son lien a été utilisé avec succès. Les tests automatisés restent indépendants du réseau grâce à un expéditeur simulé; la livraison en production dépendra toujours de la configuration et de la réputation du fournisseur SMTP choisi.

7. **Pourquoi ne pas ajouter un endpoint de test qui accepte un destinataire et un message libres ?**

   Un tel endpoint pourrait être détourné pour envoyer du spam. La validation réelle passe par les parcours existants d'inscription et de récupération, qui n'envoient qu'à l'adresse du compte concerné.

8. **Comment Gmail est-il configuré sans exposer de mot de passe ?**

   Un compte de test avec validation en deux étapes utilise un mot de passe d'application conservé dans le `.env` local ignoré par Git. La documentation ne contient que des valeurs fictives; les tests automatisés ne contactent pas Gmail.

## Phase 14 — Invitations de groupe

1. **Pourquoi inviter par nom d'utilisateur plutôt que par adresse courriel ?**

   Le nom d'utilisateur est unique et rattaché à un compte existant; l'application peut donc éviter de créer ou d'inviter par erreur un compte inexistant. Le courriel reste privé dans le flux d'invitation et sert à la connexion.

2. **Pourquoi exiger la vérification du compte avant l'invitation ?**

   Le compte doit pouvoir recevoir le lien et son identité doit déjà être confirmée; une invitation ne constitue jamais une inscription.

3. **Comment empêcher une autre personne d'accepter l'invitation ?**

   Le lien contient un jeton aléatoire à usage unique dont seule l'empreinte est conservée. L'acceptation exige une session authentifiée du compte précis ciblé par l'invitation.

4. **Quand le compte invité obtient-il accès au groupe ?**

   Seulement après acceptation du lien. L'accès collaborateur autorise la consultation du groupe et la création ou modification de dépenses, mais pas l'administration des membres, du groupe ou des invitations.

5. **Que se passe-t-il si plusieurs participants historiques correspondent au compte invité ?**

   L'acceptation est refusée avec un conflit; les données ne sont pas fusionnées automatiquement et les dépenses historiques restent inchangées.

6. **Comment le propriétaire garde-t-il le contrôle du groupe ?**

   Les opérations d'administration et les suppressions restent réservées au propriétaire. Les contrôles sont appliqués par l'API, même si une requête est envoyée sans utiliser l'interface.

## Phase 15 — Refonte visuelle

1. **Pourquoi définir une identité visuelle dédiée à l'application ?**

   Le concept de carnet de comptes collectif relie les couleurs, la typographie et les cartes au partage des dépenses, tout en donnant une apparence cohérente aux pages.

2. **Pourquoi centraliser les tokens et les styles communs ?**

   Une palette et des règles partagées évitent les variations entre les pages et permettent d'ajuster l'ensemble de l'interface à un seul endroit.

3. **Comment l'interface s'adapte-t-elle aux écrans mobiles ?**

   Les mises en page passent en colonnes, les formulaires et cartes utilisent la largeur disponible, et la navigation s'adapte sans imposer de largeur minimale qui créerait un défilement horizontal.

4. **Quelles mesures d'accessibilité visuelle ont été prises ?**

   Le focus clavier reste visible, les textes accentués utilisent des teintes vérifiées pour leur contraste et les animations peuvent être réduites selon la préférence du système.

5. **Pourquoi masquer certaines actions de groupe aux collaborateurs ?**

   Les actions d'administration sont affichées seulement lorsque le groupe indique que le compte peut administrer. Cette condition améliore la clarté de l'interface, tandis que l'API conserve la responsabilité d'autoriser ou de refuser chaque opération.

## Phase 16 — Démonstration et compétences

1. **Comment tester l'API depuis Swagger ?**

   Ouvrir `/swagger`, consulter les opérations et leurs schémas, puis exécuter `POST /api/auth/connexion` avec le compte local de démonstration. Après avoir renseigné le JWT dans **Authorize**, on peut appeler les routes protégées, par exemple `GET /api/groupes` et `GET /api/groupes/{id}/soldes`. Le document OpenAPI brut est accessible sur `/v3/api-docs`.

2. **À quoi servent les signaux Angular dans le projet, et remplacent-ils Zone.js ?**

   Un `signal` contient un état réactif, comme la liste des groupes ou l'état de chargement. `set` et `update` modifient cet état; `computed` calcule une vue dérivée, par exemple le tri. Les signaux ne sont pas Zone.js : ils représentent l'état et notifient Angular lorsqu'une valeur lue par le gabarit change. Le projet utilise Angular 21, dont le mode zoneless est activé par défaut; `HttpClient` et RxJS gèrent toujours les requêtes réseau asynchrones. Un exemple est disponible dans `docs/signaux-angular.md`.

3. **Comment Docker Compose aide-t-il la démonstration ?**

   Il démarre PostgreSQL, le backend et Angular ensemble. Après `docker compose up --build -d` et la vérification avec `docker compose ps`, l'application est sur le port 4200 et l'API/Swagger sur le port 5000.

4. **Quel a été le rôle de l'assistance IA ?**

   Elle a aidé à explorer le code, proposer des modifications et exécuter des vérifications. L'étudiant doit toutefois expliquer les décisions, comprendre le code livré et vérifier les résultats; l'assistance ne remplace pas cette responsabilité.

## Phase 17 — Refonte UI Tailwind

1. **Pourquoi retenir une direction « carnet de voyage » ?**

   Elle relie les pages au contexte des séjours et des dépenses partagées, tout en donnant une identité éditoriale cohérente au produit.

2. **Pourquoi migrer les styles vers Tailwind progressivement ?**

   L'intégration a d'abord été vérifiée avec Angular; les pages ont ensuite été converties par familles pour conserver leurs parcours et leurs tests pendant la migration.

3. **Pourquoi utiliser des illustrations SVG originales ?**

   Elles restent légères, adaptables et locales. Elles évitent les images distantes et permettent d'attendre des photos fournies et autorisées.

4. **Comment l'interface tient-elle compte de l'accessibilité et des mobiles ?**

   Les vues se réorganisent sur petits écrans, les actions conservent un focus visible et les animations sont réduites lorsque le système le demande.

5. **La refonte a-t-elle changé les fonctionnalités financières ?**

   Non. Les routes, les API, les formulaires, les calculs et les contrôles de permission existants sont conservés; seuls les gabarits et styles visuels ont été retravaillés.

## Phase 18 — Organisation des styles et logo

1. **Pourquoi garder Tailwind tout en réintroduisant les feuilles SCSS ?**

   Tailwind fournit la normalisation, le thème et les tokens partagés. Les styles propres à chaque page ou composant restent dans des fichiers SCSS locaux afin de garder des templates lisibles et une présentation facile à maintenir.

2. **Les classes Tailwind dans les templates étaient-elles des styles inline ?**

   Non : elles n'étaient pas des attributs HTML `style`, mais les longues listes d'utilitaires mêlaient structure et présentation dans le balisage. Elles ont été remplacées par des classes sémantiques reliées aux feuilles SCSS.

3. **Comment le logo est-il servi ?**

   Le logo est un asset local du frontend; l'interface ne dépend d'aucune ressource distante pour l'afficher.

## Phase 20 — Configuration locale et secrets

1. **Pourquoi un clone peut-il démarrer sans recevoir le fichier `.env` de l'auteur ?**

   Docker Compose dispose de valeurs fictives réservées à la démonstration locale. Chaque développeur peut créer son propre `.env` ignoré par Git pour remplacer ces valeurs; les identifiants, secrets JWT, mots de passe SMTP et données PostgreSQL réels ne sont jamais partagés dans le dépôt.

2. **Comment tester les courriels de vérification sans divulguer un mot de passe Gmail ?**

   La configuration Compose par défaut dirige les messages vers Mailpit, accessible sur le poste à `http://localhost:8025`. Pour tester un vrai fournisseur, chaque poste configure son compte SMTP et son secret dans son propre `.env`; ces valeurs ne sont pas publiées.

3. **Pourquoi Gmail n'est-il pas configuré automatiquement dans un clone ?**

   Le dépôt fournit les paramètres SMTP publics, mais pas les identifiants du compte. Sans `.env`, Compose utilise Mailpit; chaque clone doit fournir son propre nom d'utilisateur et son mot de passe d'application Gmail dans son fichier local ignoré par Git. Publier l'adresse seule ne permet pas de s'authentifier ni d'envoyer des messages.
