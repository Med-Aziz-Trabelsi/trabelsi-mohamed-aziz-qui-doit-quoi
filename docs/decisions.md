# Décisions techniques

## Phase 1 — Mise en place

- **Dépôt de travail :** conserver le dépôt courant comme source de vérité. Toute migration future devra être décidée explicitement et préserver l'historique Git.
- **Angular :** utiliser Angular CLI 21.2.24, compatible avec la version minimale Node.js 20.19 déclarée dans `frontend/package.json`. Les versions exactes des dépendances sont verrouillées dans `package-lock.json`.
- **Tests Angular :** conserver le moteur Vitest généré par la version du CLI choisie.
- **Backend :** utiliser Spring Boot 3.5.16, Java 21 et Maven, conformément au cahier des charges.
- **Maven :** inclure le Maven Wrapper afin que le projet ne dépende pas d'une installation Maven globale.
- **Tests backend de démarrage :** utiliser H2 uniquement pour le profil de test; PostgreSQL reste la base de données d'exécution.
- **Audit npm :** ne pas appliquer `npm audit fix --force`, car la solution proposée rétrograde Angular CLI en version 18.2.21. Les vulnérabilités restantes concernent les outils de développement; l'audit des dépendances de production est propre. Réévaluer le correctif lors d'une mise à jour compatible du CLI et de Node.js.
