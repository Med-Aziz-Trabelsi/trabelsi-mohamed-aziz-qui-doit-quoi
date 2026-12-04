# Avancement du projet

## Terminé

- Dépôt existant conservé et branche `fonctionnalite/mise-en-place` créée.
- Squelettes Angular et Spring Boot créés.
- Conventions, modèle de Pull Request et modèle d'Issue ajoutés.
- Variables d'environnement d'exemple et règles Git ignore ajoutées.
- README, instructions du depot et documents de suivi initialises.
- Vérifications réussies : `npm run build`, `npm test` et `.\mvnw.cmd test` depuis `backend/`.

## En cours

- Aucun élément restant pour la phase de mise en place.

## Prochaine etape

- Commencer le backend de base après validation de la phase 1.

## Points a suivre

- Le tableau de suivi et les Issues GitHub restent à initialiser selon l'organisation retenue pour le projet.
- La vérification Docker Compose est prévue après la mise en place de la conteneurisation.
- `npm audit` signale des vulnérabilités dans l'outillage de développement Angular; `npm audit --omit=dev` ne signale aucune vulnérabilité de production. Une mise à jour forcée rétrograderait Angular vers une version majeure incompatible; elle n'a donc pas été appliquée.
