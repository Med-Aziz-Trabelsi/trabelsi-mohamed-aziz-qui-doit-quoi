# Avancement du projet

## Terminé

- Dépôt existant conservé et branche `feature/mise-en-place` créée.
- Squelettes Angular et Spring Boot créés.
- Conventions, modèle de Pull Request et modèle d'Issue ajoutés.
- Variables d'environnement d'exemple et règles Git ignore ajoutées.
- README, instructions du depot et documents de suivi initialises.
- Vérifications réussies : `npm run build`, `npm test` et `.\mvnw.cmd test` depuis `backend/`.
- Backend de base implémenté sur `feature/backend-base` : entités, dépôts, DTO validés, services, endpoints CRUD et gestion centralisée des erreurs.
- Données de démonstration ajoutées et règles d'appartenance/cascade couvertes par des tests d'intégration.
- Vérification réussie : `.\mvnw.cmd clean test` depuis `backend/` (7 tests).
- Calcul des soldes implémenté sur `feature/calcul-soldes` avec répartition exacte en centimes et allocation stable par identifiant de membre.
- Endpoint `GET /api/groupes/{id}/soldes` ajouté avec vérification d'existence du groupe.
- Vérification réussie : `.\mvnw.cmd clean test` depuis `backend/` (11 tests).
- Phase 3 fusionnée via la PR #6 et l'Issue #5 clôturée.
- Documentation OpenAPI ajoutée pour tous les endpoints et DTO; Swagger UI est accessible sur `/swagger`.
- Vérification réussie : `.\mvnw.cmd clean test` depuis `backend/` (13 tests), dont les tests du contrat OpenAPI et de Swagger UI.
- `git diff --check` réussi.
- Phase 4 fusionnée via la PR #8; l'Issue #7 est clôturée et sa carte est dans « Terminé ».
- Phase 5 fusionnée via la PR #10; l'Issue #9 est clôturée et sa carte est dans « Terminé ».
- Images multi-étapes pour le backend Java 21 et le frontend Angular servi par Nginx; PostgreSQL, backend et frontend orchestrés par Docker Compose avec volume de données et contrôles de santé.
- Vérifications réussies : `docker compose config --quiet`; depuis un clone propre, après copie de `.env.example` vers `.env`, `docker compose up --build` démarre les services avec une base PostgreSQL neuve. PostgreSQL et le backend sont sains; l'application, Swagger, l'endpoint de santé et `GET /api/groupes` via le proxy répondent en HTTP 200.
- Phase 6 — fondations Angular implémentées localement : modèles alignés sur les DTO, services HTTP avec état par signaux, routage paresseux, layout partagé et proxy de développement `/api`.
- Vérifications réussies : `npm test` (7 tests), `npm run build`, `git diff --check` et `GET http://localhost:4300/api/groupes` via le serveur Angular de développement (HTTP 200).
- Phase 7 — fonctionnalités Angular implémentées localement : CRUD des groupes, membres et dépenses, formulaires réactifs, composants réutilisables, pipes monétaires, validation des dépenses et résumé des soldes.
- Vérifications réussies : `npm test` (19 tests dans 9 fichiers), `npm run build` sans avertissement et vérification manuelle des pages groupes, détails et formulaire de dépense avec le proxy API.
- Phase 8 — couverture Angular étendue : tests CRUD des services, états de chargement/erreur, validateurs et formulaires, événements des composants, routes paresseuses et affichage des erreurs API.
- Vérifications réussies : `npm test` (32 tests dans 12 fichiers) et `npm run build`.
- Phases 6 à 9 fusionnées dans `main` via la PR #11 le 4 décembre 2026.
- Vérifications locales avant fusion : backend (18 tests), frontend (37 tests), build Angular, configuration Docker Compose et `git diff --check`.
- Smoke test Docker isolé réussi : authentification ADMIN, accès public santé/Swagger, inscription, création groupe/membre/dépense et isolation 401/404 entre comptes.
- Vérifications Phase 10 réussies : backend (18 tests), frontend (37 tests), build Angular, configuration Compose, formatage Prettier des livrables et `git diff --check`.
- Phase 10 — Finitions achevée et fusionnée dans `main` via la PR #14 le 4 décembre 2026; l'Issue #12 est clôturée et la carte du projet est dans « Terminé ».
- Vérification finale depuis un clone propre avec `docker compose up --build -d` sur les ports 4200 et 5000 réussie : base et backend sains, frontend HTTP 200, Swagger et routes OpenAPI accessibles.

## Phases locales non fusionnées

- Phase 11 — Tranche devises terminée localement : sélecteur USD/EUR/TND et code personnalisé, précision monétaire adaptée à la devise, et refus des changements qui arrondiraient une dépense existante. Les groupes existants gardent leur devise; aucune conversion n'est effectuée.
- Vérifications réussies : frontend (43 tests), backend (22 tests), compilation Angular et `git diff --check`.
- Vérification PostgreSQL isolée réussie : Hibernate élargit le montant existant de `numeric(12,2)` à `numeric(13,3)`, conserve sa valeur et accepte une dépense TND à trois décimales.
- Phase 11 — Tranche accueil public terminée localement : la racine affiche une page de présentation et des liens d'inscription/connexion aux visiteurs; les utilisateurs authentifiés sont dirigés vers leurs groupes.
- Vérifications réussies pour cette tranche : frontend (46 tests), compilation Angular, Prettier et rendu navigateur via Docker; les routes financières restent protégées.
- Phase 12 — Profil et changement de mot de passe terminés localement : affichage du courriel et du rôle en lecture seule, changement authentifié exigeant le mot de passe actuel et confirmation du nouveau.
- La modification du courriel et la récupération de mot de passe restent reportées à la vérification email. La session courante et les autres JWT restent valides jusqu'à leur expiration.
- Vérifications réussies pour cette tranche : backend (23 tests), frontend (52 tests), compilation Angular, formatage Prettier et `git diff --check`.
- Vérification navigateur via Docker réussie : affichage du profil, navigation, rejet d'une confirmation différente et rejet d'un mot de passe actuel incorrect; le parcours de succès est couvert par les tests automatisés.
- Phase 13 — vérification email et récupération du mot de passe terminées localement : inscription en attente de confirmation, liens à usage unique et expirables, renvoi de vérification, récupération avec réponse générique et formulaire de nouveau mot de passe. Les comptes existants restent vérifiés.
- Vérifications réussies : backend (27 tests), frontend (59 tests), compilation Angular, formatage Prettier et `git diff --check`.
- Complément Gmail SMTP : guide adapté au transport transactionnel existant, hôte/port Gmail et options TLS renseignés dans le `.env` ignoré, encodage UTF-8 et délais SMTP limités. Aucun endpoint d'envoi arbitraire n'a été ajouté.
- Validation Gmail réelle réussie après correction de la configuration locale : un courriel de vérification a été reçu, son lien a été ouvert et le compte temporaire a été confirmé en base.
- Le compte de test et ses jetons ont été supprimés après confirmation; aucune adresse ni valeur secrète n'est consignée dans le dépôt.

## Phase 14 — Invitations de groupe (implémentation locale)

- Invitations par nom d'utilisateur unique et normalisé; seuls les comptes existants dont l'adresse est vérifiée sont éligibles.
- Les invitations utilisent un jeton à usage unique et expirant; l'accès au groupe est accordé après acceptation par le compte destinataire authentifié.
- Le collaborateur peut consulter le groupe et créer/modifier les dépenses; l'administration du groupe, des membres et des invitations ainsi que les suppressions restent réservées au propriétaire.
- Les participants financiers historiques sont liés au compte uniquement si la correspondance est unique; aucune fusion de dépenses n'est effectuée.
- Vérifications réussies : backend (32 tests), frontend (60 tests), build de production Angular et contrat OpenAPI.
- Validation manuelle dans Docker/navigateur réussie : le propriétaire voit l’action d’invitation, les noms d’utilisateur invalides sont bloqués côté interface et un compte inexistant retourne une erreur claire. Aucun courriel réel n'a été envoyé; le parcours positif d'envoi et d'acceptation est couvert par les tests automatisés.

## Phase 15 — Refonte visuelle (implémentation locale)

- Identité visuelle « carnet de comptes collectif » appliquée au shell, à l'accueil, aux groupes, aux dépenses, aux formulaires, à l'authentification et au profil, sans changement d'API ni ajout de dépendance.
- Styles partagés centralisés : palette, typographie, boutons, états, focus clavier et prise en compte de `prefers-reduced-motion`; les textes et contenus visibles restent en français.
- Pages de groupe adaptées aux grands et petits écrans; les actions d'administration des cartes de groupe sont masquées aux collaborateurs, conformément aux permissions déjà exposées par l'API.
- Contrastes des libellés accentués renforcés et vérifiés; suppression du débordement horizontal constaté à 320 px.
- Vérifications réussies : frontend (62 tests dans 17 fichiers), build de production Angular, contrôle Prettier et `git diff --check`.
- Frontend Docker reconstruit sans redémarrer le backend ni PostgreSQL. Vérification navigateur réussie sur l'accueil, l'inscription, les groupes, le détail, les formulaires de groupe et de dépense, ainsi que le profil; l'accueil et l'inscription ont été vérifiés à 320 px, l'accueil également à 768 et 1280 px. Aucun débordement horizontal n'a été détecté aux largeurs testées.

## Prochaine étape

- Répéter la démonstration technique de cinq minutes à partir du [scénario de démonstration](./scenario-demo.md) et de la [synthèse des compétences](./competences-techniques.md).

## Phase 16 — Préparation de la soutenance

- Scénario technique condensé en cinq minutes : lancement Docker Compose, parcours des groupes et soldes, Swagger/OpenAPI, appel authentifié avec JWT et explication des signaux Angular.
- Nouvelle synthèse des compétences techniques mobilisées, incluant frontend, backend, sécurité, tests, Docker, GitHub et usage responsable de l'assistance IA.
- Les consignes rappellent de garder les secrets dans `.env`, de ne pas projeter les identifiants ou jetons, et de préserver le volume PostgreSQL lors de l'arrêt.

## Phase 17 — Refonte UI Tailwind (implémentation locale)

- Socle Tailwind CSS 4 intégré à Angular 21 avec PostCSS, tokens de thème, styles de base et prise en compte de `prefers-reduced-motion`.
- Direction éditoriale « carnet de voyage » appliquée au shell et à toutes les pages : accueil, groupes, finances, formulaires, authentification, profil, vérification email et invitations.
- Illustrations et icônes SVG originales; aucune photo distante ni ressource externe ajoutée en l'absence de fichiers locaux fournis.
- Feuilles SCSS spécifiques aux composants retirées au profit d'utilitaires Tailwind; les parcours, API, validations et permissions existants sont conservés.
- Vérifications réussies : frontend (62 tests dans 17 fichiers), build de production Angular, build de l'image Docker frontend et `git diff --check`.
- Vérification navigateur sur le serveur Angular de développement : accueil, connexion, groupes, détail, formulaire de groupe, formulaire de dépense et profil vérifiés à 320 px; aucune largeur horizontale excédentaire détectée. Les routes et données d'API utilisées pour les vues authentifiées ont été simulées pour cette vérification visuelle.
- Découpage proposé pour de futures PR : socle Tailwind; shell et accueil; groupes et finances; formulaires et comptes; stabilisation responsive, accessibilité et documentation.
- Aucun changement poussé et aucune pull request créée; le travail demeure sur la branche locale `feature/refonte-ui-tailwind`.

## Phase 18 — Feuilles de styles de composants et logo (implémentation locale)

- Feuilles SCSS locales réintroduites pour le shell, les pages et les composants visuels; les templates utilisent des classes sémantiques plutôt que des listes de classes utilitaires.
- Tailwind CSS 4 reste intégré pour Preflight, le thème, les tokens et les styles de base; la séparation SCSS évite de dupliquer ses utilitaires compilés dans les styles encapsulés Angular.
- Logo fourni ajouté en asset local et affiché dans la marque du shell; aucune ressource distante ajoutée.
- Aucun changement de route, d'appel API, de validation, de permission ni de logique métier.
- Vérifications réussies : frontend (62 tests dans 17 fichiers), build de production Angular et `git diff --check`. Le build conserve deux avertissements de budget souple sur les styles accueil (7,96 Ko) et détail de groupe (5,37 Ko); tous restent sous le seuil d'erreur de 8 Ko.
- Vérification navigateur avec API simulée : accueil, inscription, détail de groupe, formulaire de groupe et formulaire de dépense vérifiés; aucun débordement horizontal à 320 px et image du logo chargée correctement.
- Aucun commit, push ni pull request créé.

## Phase 19 — Préparation de la démonstration technique

- Guide de démonstration Swagger ajouté avec connexion, autorisation Bearer, consultation des groupes et vérification des soldes.
- Guide des signaux ajouté à partir de la page des groupes; il distingue les signaux d'état du mode zoneless Angular 21 et des requêtes HTTP RxJS.
- Scénario de cinq minutes et synthèse des compétences reliés aux nouveaux guides; le skill Copilot full-stack a été restauré depuis la branche locale de préparation de soutenance.
- Identifiants de démonstration conservés uniquement dans `docs/comptes-demo.local.md`, ignoré par Git; aucun secret n'est ajouté aux documents suivis.
- Vérifications réussies : connexion locale, lecture authentifiée des groupes et soldes, Swagger et OpenAPI en HTTP 200, Prettier sur les guides, `git diff --check` et exclusion Git du fichier local.

## Phase 20 — Démarrage local sans secrets réels

- La configuration Compose fournit des valeurs de démonstration fictives pour démarrer depuis un clone propre sans fichier `.env` obligatoire; un `.env` local peut les remplacer.
- La documentation distingue le démarrage sans configuration (Mailpit) de la configuration Gmail facultative, qui nécessite des identifiants privés fournis séparément par chaque clone.
- Les paramètres PostgreSQL personnalisés sont repris par le backend lorsque les variables Spring correspondantes ne sont pas définies.
- Mailpit est configuré comme SMTP local de capture afin de tester la vérification d'adresse et la récupération sans compte Gmail ni secret.
- L'application, l'API et l'interface Mailpit sont liées à `127.0.0.1` uniquement; aucune donnée de compte ou clé réelle n'est publiée dans les fichiers suivis.
- Vérification depuis une configuration d'environnement vide : résolution Compose, construction des images backend et frontend, état sain de PostgreSQL/backend et réponses HTTP 200 du frontend, de la santé API et de Mailpit.
- Parcours d'inscription vérifié en HTTP 202; le message de confirmation a été capturé par Mailpit. Les conteneurs et le volume PostgreSQL isolé de test ont ensuite été supprimés; les données locales existantes n'ont pas été touchées.
- Le build frontend signale deux dépassements du budget d'avertissement SCSS déjà documentés; la construction réussit. Les tests unitaires n'ont pas été exécutés dans cette validation Docker.
- Gmail réel n'a pas été testé : chaque clone doit fournir ses propres identifiants SMTP privés dans son `.env`.

## Points a suivre

- Le tableau GitHub Project est configuré; les phases 1 à 4 sont suivies par des Issues dédiées.
- La phase 5 est suivie par l'Issue #9 et la PR #10; sa validation Docker a réussi depuis un clone propre.
- Les fondations de la phase 6 sont utilisées par les fonctionnalités CRUD ajoutées en phase 7.
- Les phases 6 à 9 ont été livrées ensemble via la PR #11; les phases 7 à 9 n'ont pas de PR dédiée.
- L'administrateur initial est provisionné par `APP_ADMIN_EMAIL` et `APP_ADMIN_PASSWORD`; l'inscription publique ne permet pas de choisir un rôle. Le jeton Angular reste en mémoire.
- `npm audit` signale des vulnérabilités dans l'outillage de développement Angular; `npm audit --omit=dev` ne signale aucune vulnérabilité de production. Une mise à jour forcée rétrograderait Angular vers une version majeure incompatible; elle n'a donc pas été appliquée.
- Phase 9 — authentification JWT implémentée et fusionnée : inscription et connexion, mots de passe hachés avec BCrypt, jetons stateless, rôles ADMIN/UTILISATEUR, isolation des groupes et interface Angular protégée.
- Les groupes historiques sans propriétaire sont attribués à l'administrateur initial; les nouveaux groupes appartiennent au compte authentifié. Swagger, OpenAPI et la santé restent accessibles sans jeton.
- Aucun contrôle CI ni avis de revue n'a été remonté par GitHub lors de la fusion de la PR #11; les vérifications ont été exécutées localement.
- Le cahier des charges de référence définit les livrables de la phase 10, notamment dans ses sections consacrées aux finitions, au README, au rapport et à la présentation.
