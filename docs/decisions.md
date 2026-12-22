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

- **Précision monétaire :** convertir les montants validés en unités mineures entières selon le nombre de décimales de la devise; reconvertir en `BigDecimal` à l'échelle correspondante pour les réponses.
- **Unités mineures restantes :** trier les participants par identifiant croissant et attribuer une unité mineure supplémentaire aux premiers jusqu'à épuisement du reste.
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

## Phase 6 — Fondations Angular

- **Contrat frontend :** définir des interfaces TypeScript correspondant aux DTO REST; ne pas coupler l'interface aux entités JPA.
- **Appels HTTP :** centraliser les appels REST dans des services Angular injectables; exposer les collections avec des signaux et laisser les erreurs HTTP remonter aux appelants.
- **Routage :** charger les pages de groupes et de détail par `loadComponent` afin de conserver le chargement paresseux.
- **Proxy de développement :** conserver le préfixe `/api` et le rediriger vers `http://localhost:5000`; Nginx assure le routage équivalent dans Docker.
- **Périmètre :** cette phase pose l'architecture et les pages de structure; les écrans CRUD et leurs formulaires seront traités dans une phase ultérieure.

## Phase 7 — Fonctionnalités Angular

- **Pages et routes :** conserver le chargement paresseux et ajouter les routes de création/modification des groupes et dépenses; gérer les membres depuis le détail du groupe.
- **Formulaires :** utiliser les formulaires réactifs typés; valider côté client les champs requis, le montant positif limité à deux décimales et la présence d'au moins un participant.
- **Composants partagés :** séparer les cartes et résumés visuels des pages; utiliser `@Input` et `@Output` pour les échanges avec les composants parents.
- **État réactif :** exposer dans les services les signaux de chargement, d'erreur et de collection; fournir des vues calculées triées pour l'affichage.
- **Montants et soldes :** formater les montants selon la devise du groupe et afficher le sens d'un solde avec des pipes dédiés; le calcul métier reste côté backend.
- **Chargement et erreurs :** charger en parallèle les informations d'un groupe, ses membres, ses dépenses et ses soldes; afficher explicitement les erreurs API et confirmer les suppressions.
- **Langue :** configurer la locale Angular en français pour les dates; conserver les libellés, messages et formulaires visibles en français.

## Phase 8 — Tests Angular

- **Services :** utiliser `HttpTestingController` pour vérifier les verbes, URL, paramètres, corps de requête et mises à jour des signaux de chaque ressource.
- **Échecs API :** vérifier la propagation des erreurs et le maintien des données lors d'un conflit de suppression HTTP 409.
- **Composants et formulaires :** tester les règles de validation, les requêtes émises par les formulaires, les événements de confirmation et l'affichage des erreurs.
- **Routage :** utiliser `RouterTestingHarness` pour exercer les paramètres des routes paresseuses et le rendu des erreurs de chargement sans dépendre d'un serveur réel.

## Phase 9 — Authentification

- **Comptes :** l'inscription crée uniquement un compte `UTILISATEUR`; seul le provisionnement serveur configuré par `APP_ADMIN_EMAIL` et `APP_ADMIN_PASSWORD` crée un rôle `ADMIN`.
- **Mots de passe :** hacher avec BCrypt; exiger au moins 12 caractères, et limiter à 72 octets UTF-8 conformément à la capacité de BCrypt.
- **JWT :** utiliser un jeton Bearer signé HS256, stateless, avec secret externe `APP_JWT_SECRET` d'au moins 32 octets et durée configurable par `APP_JWT_EXPIRATION_SECONDS`.
- **Propriété :** chaque groupe est associé à un utilisateur. Les requêtes sur les groupes, membres, dépenses et soldes vérifient cette propriété; les ressources d'un autre compte répondent comme introuvables. L'administrateur conserve une portée globale.
- **Données antérieures :** attribuer au premier administrateur provisionné les groupes qui n'ont pas de propriétaire, afin de préserver les bases créées avant l'authentification.
- **Frontend :** conserver le jeton uniquement en mémoire, ajouter un intercepteur Bearer, protéger les routes fonctionnelles et proposer connexion/inscription; la déconnexion ou le rechargement efface la session.
- **Routes publiques :** garder `/api/auth/**`, `/actuator/health`, Swagger UI et OpenAPI accessibles sans authentification.
- **Tests :** vérifier les parcours d'inscription/connexion, l'élévation de rôle impossible, les réponses 401/409, l'accès ADMIN et l'isolation des groupes entre comptes.
- **Configuration sensible :** fournir les identifiants initiaux et le secret JWT par variables d'environnement; `.env.example` ne contient que des valeurs fictives et `.env` reste ignoré par Git.
- **Livraison :** regrouper les phases 6 à 9 dans la PR #11 afin de valider ensemble le frontend et l'authentification intégrée; fusionner cette PR en squash dans `main`.

## Phase 10 — Finitions

- **Formats des livrables :** conserver le rapport et le plan de présentation en Markdown pour permettre leur relecture avant export; garder les données personnelles ou institutionnelles sous forme de placeholders.
- **Sources et assistance :** référencer les documentations officielles et déclarer l'utilisation de GitHub Copilot dans le README et le rapport.
- **Vérification Docker :** conserver les ports par défaut du projet dans `docker-compose.yml`; le test final depuis un clone propre avec `docker compose up --build -d` a validé le démarrage sur les ports 4200 et 5000, la santé des services et l'accès à Swagger/OpenAPI.
- **Formatage :** utiliser Prettier déjà présent dans les dépendances frontend pour vérifier les documents Markdown sans ajouter d'outil.

## Phase 11 — Améliorations Angular

- **Devises de groupe :** proposer USD, EUR et TND (affiché comme DT) et utiliser USD pour les nouveaux groupes.
- **Codes personnalisés :** accepter un code de trois lettres, normalisé en majuscules, conformément au contrat backend; conserver les codes existants qui ne figurent pas dans la liste.
- **Précision :** utiliser la précision ISO de la devise pour saisir et répartir les montants (notamment trois décimales pour TND et zéro pour JPY); appliquer deux décimales aux codes personnalisés non reconnus.
- **Montants existants :** changer la devise d'un groupe ne convertit pas ses montants; l'interface l'indique dans le formulaire.
- **Changement de devise :** refuser une devise dont la précision ne permettrait pas de représenter les dépenses enregistrées, afin d'éviter tout arrondi silencieux.
- **Schéma PostgreSQL :** conserver `ddl-auto=update` et déclarer la colonne montant en `numeric(13,3)`; une vérification sur une base PostgreSQL isolée confirme l'élargissement depuis `numeric(12,2)` sans modifier la valeur déjà stockée.
- **Accueil public :** afficher la page de présentation à la racine pour les visiteurs; rediriger les utilisateurs authentifiés vers `/groupes`.
- **Accès privé :** conserver la garde d'authentification sur les groupes et les pages financières; les liens d'accueil réutilisent les routes existantes d'inscription et de connexion.
- **Contenu :** présenter uniquement les flux déjà disponibles (groupes, dépenses et soldes); ne pas suggérer les invitations ou autres fonctions encore planifiées.

## Phase 12 — Profil et changement de mot de passe

- **Données du profil :** afficher le courriel et le rôle du compte en lecture seule; le rôle est toujours contrôlé par le backend.
- **Changement de mot de passe :** exiger le mot de passe actuel, valider le nouveau selon la politique existante (12 à 64 caractères et 72 octets UTF-8 maximum), puis enregistrer uniquement son empreinte BCrypt.
- **API :** protéger `PUT /api/auth/mot-de-passe`; seules l'inscription et la connexion restent publiques sous `/api/auth`.
- **Session :** conserver la session courante; l'architecture JWT stateless ne révoque pas les jetons déjà émis, qui expirent normalement.
- **Courriel :** reporter la modification d'adresse et la récupération du mot de passe jusqu'à la mise en place de la vérification email.

## Phase 13 — Vérification email et récupération

- **Nouvelles inscriptions :** créer les comptes non vérifiés et envoyer un lien de confirmation; interdire la connexion tant que le lien n'a pas été consommé.
- **Comptes existants :** ajouter le champ de vérification avec une valeur par défaut vraie afin de conserver leur accès lors de l'évolution du schéma.
- **Jetons d'action :** générer des valeurs aléatoires, ne stocker que leur empreinte SHA-256, limiter leur durée de vie et leur usage à une seule consommation; les remplacements invalident les précédents.
- **Durées :** 24 heures pour confirmer une adresse et 30 minutes pour réinitialiser un mot de passe.
- **Réinitialisation :** retourner le même message public que le compte existe ou non; limiter les demandes répétées par compte.
- **SMTP :** utiliser une configuration générique externe; les identifiants résident dans `.env` local. Une erreur de configuration ou d'envoi est explicite et empêche l'inscription non vérifiée de rester enregistrée.
- **Santé Actuator :** désactiver le contrôle mail automatique, car SMTP est optionnel et son absence ne doit pas empêcher le démarrage de l'application; les actions email contrôlent explicitement la configuration et l'envoi.
- **Frontend :** garder les actions de vérification et de récupération publiques, mais laisser le changement de mot de passe sous authentification; aucune session JWT n'est ouverte à l'inscription.
- **Tests automatisés :** utiliser un expéditeur simulé pour vérifier les parcours et les erreurs sans dépendre d'un fournisseur externe; la réception réelle est validée séparément avec Gmail.
- **Gmail en développement :** documenter `smtp.gmail.com:587`, la validation en deux étapes et un mot de passe d'application conservé dans `.env`; `MAIL_USERNAME` et `APP_EMAIL_FROM` désignent le même compte Gmail.
- **Transport SMTP :** exiger STARTTLS, fixer l'encodage par défaut à UTF-8 et borner les délais de connexion, lecture et écriture à 10 secondes. Le SMTP reste facultatif au démarrage.
- **Validation manuelle :** tester les parcours existants avec un compte dédié plutôt qu'un endpoint d'envoi libre, qui exposerait l'application à un usage de relais/spam. La réception Gmail du lien de vérification et sa consommation ont été confirmées; le compte temporaire et ses jetons ont ensuite été supprimés.

## Phase 14 — Invitations de groupe

- **Identité d'invitation :** inviter par nom d'utilisateur unique, normalisé sans distinction de casse; le courriel reste l'identifiant de connexion et le destinataire du lien.
- **Éligibilité :** exiger un compte existant avec une adresse vérifiée; aucune invitation ne crée de compte.
- **Acceptation :** stocker l'empreinte SHA-256 d'un jeton aléatoire valable sept jours; l'acceptation requiert une session du compte ciblé et invalide le jeton après usage. Un nouvel envoi invalide l'invitation précédente pour ce même couple compte/groupe.
- **Accès financier :** relier le compte accepté au participant existant seulement lorsque sa correspondance dans le groupe est unique. Une correspondance ambiguë retourne un conflit et ne fusionne ni participants ni dépenses.
- **Rôle collaborateur :** autoriser la consultation du groupe et la création/modification des dépenses; réserver au propriétaire l'administration du groupe, des membres, des invitations et la suppression des ressources.
- **Compatibilité :** le nom d'utilisateur demeure facultatif pour les comptes historiques jusqu'à sa définition dans le profil; les membres financiers sans compte conservent le parcours manuel existant.
- **Frontend :** afficher la gestion des invitations uniquement au propriétaire et proposer une page d'acceptation protégée pour le compte destinataire.
- **Vérification :** tests backend de droits, d'éligibilité, de jetons, d'expiration et d'ambiguïté; tests frontend et build Angular. Le test Docker/navigateur confirme l'affichage réservé au propriétaire, la validation locale du nom d'utilisateur et le message 404 pour un compte inexistant. Aucun courriel réel n'a été envoyé; le parcours positif reste vérifié par tests automatisés.

## Phase 15 — Refonte visuelle

- **Direction visuelle :** retenir le concept « carnet de comptes collectif », avec un fond papier clair, une encre bleu nuit et des accents teal, corail et safran liés aux dépenses partagées.
- **Dépendances :** privilégier les polices système et le CSS local; ne pas ajouter de bibliothèque ni de ressource distante pour le thème.
- **Architecture des styles :** centraliser les tokens, états communs, boutons, focus clavier et réduction des animations dans les styles partagés; garder les règles propres aux pages dans leurs feuilles SCSS.
- **Accessibilité :** conserver un focus clavier nettement visible, réduire les animations avec `prefers-reduced-motion` et utiliser des nuances plus foncées pour les textes accentués afin de respecter le contraste.
- **Responsive :** adapter navigation, cartes, formulaires, soldes et membres aux écrans étroits; le seuil minimal testé est 320 px et aucune largeur fixe minimale ne doit provoquer de débordement horizontal.
- **Permissions :** utiliser le champ `peutAdministrer` existant pour masquer les actions de gestion dans une carte de groupe aux collaborateurs; le backend reste l'autorité pour les contrôles d'accès.
- **Périmètre :** ne modifier ni le contrat REST ni les règles métier; les améliorations portent sur la présentation et la cohérence visuelle des pages existantes.

## Phase 16 — Préparation de la soutenance

- **Durée :** limiter le scénario technique à cinq minutes; construire et démarrer les conteneurs avant la présentation pour ne pas inclure le temps du premier build.
- **Données :** utiliser le groupe de démonstration initialisé automatiquement sur une base vide; ne pas dépendre de l'inscription email ou d'un fournisseur SMTP pendant la soutenance.
- **Swagger :** montrer l'interface `/swagger`, le contrat `/v3/api-docs`, une connexion avec les paramètres locaux et une requête protégée par JWT.
- **Secrets :** garder `.env` local et ignoré par Git; ne jamais projeter ou communiquer le mot de passe administrateur ni le jeton Bearer.
- **Compétences :** présenter les signaux Angular comme la gestion de l'état d'interface, distincte du transport HTTP effectué par `HttpClient`/RxJS; l'assistance IA ne remplace ni la compréhension ni la validation de l'étudiant.
- **Données persistantes :** arrêter la démonstration avec `docker compose down` sans `--volumes`, afin de préserver le volume PostgreSQL.

## Phase 17 — Refonte UI Tailwind

- **Direction visuelle :** adopter une composition éditoriale « carnet de voyage » avec papier chaud, encre bleu nuit, teal, corail et safran; utiliser les illustrations SVG originales en attendant les images locales.
- **Tailwind :** intégrer Tailwind CSS 4 via PostCSS et Angular; centraliser les couleurs, la typographie, les ombres et les animations dans le thème.
- **Migration initiale :** convertir le shell, les pages et composants partagés en classes utilitaires Tailwind dans les templates; les feuilles SCSS spécifiques ont été retirées lors de cette première passe.
- **Comportement :** ne modifier ni les routes, ni les appels API, ni les validations, ni les permissions; maintenir le chargement paresseux et les composants standalone.
- **Accessibilité :** conserver les libellés français, les focus visibles, les états sémantiques et les adaptations aux écrans étroits; respecter `prefers-reduced-motion`.
- **Ressources :** ne pas charger de photo, police ou bibliothèque d'icônes distante; les illustrations et icônes intégrées sont des SVG locaux définis dans les gabarits.

## Phase 18 — Feuilles de styles de composants et logo

- **Architecture des styles :** conserver Tailwind CSS 4 pour Preflight, le thème, les tokens et les styles globaux, et utiliser des feuilles SCSS locales pour les règles propres au shell, aux pages et aux composants.
- **Lisibilité :** remplacer les listes d'utilitaires dans les gabarits par des noms de classes sémantiques; mutualiser les contrôles génériques et états partagés, sans introduire `@apply` dans chaque composant, qui dupliquerait les règles compilées et dépasserait les budgets Angular.
- **Marque :** intégrer le PNG fourni dans les ressources locales et le présenter dans l'en-tête; aucun chargement distant.
- **Périmètre :** préserver les routes, API, formulaires, validations, permissions et responsive; aucun changement fonctionnel.

## Phase 19 — Préparation de la démonstration technique

- **Compte de démonstration :** conserver les identifiants réels uniquement dans le fichier local ignoré `docs/comptes-demo.local.md`; ne pas les recopier dans les guides suivis, les captures, le dépôt distant ou la présentation.
- **Swagger :** montrer la connexion publique, l'autorisation Bearer puis une lecture protégée des groupes et soldes; garder le jeton hors des captures et de l'historique partagé.
- **Signaux :** présenter `GroupesPage` pour l'état de chargement et d'erreur. Distinguer les signaux d'état de la détection zoneless activée par défaut en Angular 21; `HttpClient` et RxJS restent responsables des requêtes réseau.
- **Compétences :** décrire les pratiques et compétences mobilisées avec l'assistance IA, sans présenter les consignes du skill comme une preuve d'apprentissage autonome de l'agent.

## Phase 20 — Démarrage local reproductible

- **Démarrage clone propre :** fournir des valeurs de démonstration fictives par défaut dans Compose afin que `docker compose up --build` ne dépende pas de la présence d'un `.env`; un `.env` local demeure prioritaire pour personnaliser les paramètres.
- **Compte initial :** garder uniquement les identifiants fictifs du compte de démonstration dans la configuration publique; les comptes réels, leurs mots de passe et les bases locales ne sont jamais exportés du poste ni ajoutés au dépôt.
- **Courriels :** utiliser Mailpit local par défaut pour capturer les courriels d'inscription et de récupération; Gmail reste une option explicitement configurée dans le `.env` de chaque poste.
- **Configuration Gmail publiée :** conserver dans le README les paramètres SMTP non secrets et un exemple à compléter localement; ne jamais publier l'adresse privée ou le mot de passe d'application. Une adresse d'expéditeur publique ne fournit pas les droits d'authentification Gmail.
- **Variables PostgreSQL :** faire reprendre au backend les valeurs `POSTGRES_DB`, `POSTGRES_USER` et `POSTGRES_PASSWORD` lorsque leurs équivalents Spring ne sont pas définis, pour éviter une divergence avec une configuration `.env` partielle.
- **Réseau :** lier les ports publiés à `127.0.0.1` pour limiter l'environnement de démonstration au poste local; tout déploiement accessible à d'autres utilisateurs exige une configuration et des secrets propres.
- **Vérification :** valider la configuration, les builds et les parcours locaux avec un fichier d'environnement vide pour simuler un clone propre; les identifiants Gmail réels ne font pas partie du smoke test et restent propres à chaque poste.
