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
