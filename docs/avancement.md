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

## En cours

- Aucune phase en cours.

## Prochaine etape

- Proposer le plan de la phase suivante et obtenir sa validation avant de commencer.

## Points a suivre

- Le tableau GitHub Project est configuré; les phases 1 à 4 sont suivies par des Issues dédiées.
- La phase 5 est suivie par l'Issue #9 et la PR #10; sa validation Docker a réussi depuis un clone propre.
- `npm audit` signale des vulnérabilités dans l'outillage de développement Angular; `npm audit --omit=dev` ne signale aucune vulnérabilité de production. Une mise à jour forcée rétrograderait Angular vers une version majeure incompatible; elle n'a donc pas été appliquée.
