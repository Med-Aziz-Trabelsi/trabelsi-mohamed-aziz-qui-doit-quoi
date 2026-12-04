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

## En cours

- Aucune phase en cours.

## Prochaine etape

- Faire valider la phase 9 avant d'ouvrir la phase suivante.

## Points a suivre

- Le tableau GitHub Project est configuré; les phases 1 à 4 sont suivies par des Issues dédiées.
- La phase 5 est suivie par l'Issue #9 et la PR #10; sa validation Docker a réussi depuis un clone propre.
- Les fondations de la phase 6 sont utilisées par les fonctionnalités CRUD ajoutées en phase 7.
- La phase 7 est incluse dans les changements cumulés sur `feature/fondations-angular`; elle ne dispose pas d'une Issue ou d'une PR dédiée.
- La phase 8 est terminée localement; sa couverture atteint 32 tests répartis dans 12 fichiers.
- L'administrateur initial est provisionné par `APP_ADMIN_EMAIL` et `APP_ADMIN_PASSWORD`; l'inscription publique ne permet pas de choisir un rôle. Le jeton Angular reste en mémoire.
- `npm audit` signale des vulnérabilités dans l'outillage de développement Angular; `npm audit --omit=dev` ne signale aucune vulnérabilité de production. Une mise à jour forcée rétrograderait Angular vers une version majeure incompatible; elle n'a donc pas été appliquée.
- Phase 9 — authentification JWT implémentée localement : inscription et connexion, mots de passe hachés avec BCrypt, jetons stateless, rôles ADMIN/UTILISATEUR, isolation des groupes et interface Angular protégée.
- Les groupes historiques sans propriétaire sont attribués à l'administrateur initial; les nouveaux groupes appartiennent au compte authentifié. Swagger, OpenAPI et la santé restent accessibles sans jeton.
- Vérifications phase 9 réussies : `.\mvnw.cmd clean test` depuis `backend/` (18 tests), `npm test` depuis `frontend/` (37 tests), `npm run build` depuis `frontend/`, `docker compose --env-file .env.example config --quiet` et `git diff --check`.
- Smoke test Docker isolé réussi : authentification ADMIN, accès public santé/Swagger, inscription, création groupe/membre/dépense et isolation 401/404 entre comptes. Les conteneurs et le volume de vérification ont été supprimés sans toucher à l'environnement Docker existant.
- Les phases 6 à 9 restent à fusionner dans `main`; aucune Pull Request n'a été créée.
