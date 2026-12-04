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
