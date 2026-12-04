# Plan de présentation — Qui Doit Quoi

> Brouillon de 12 diapositives à adapter et répéter avant la soutenance. Les informations personnelles restent sous forme de placeholders.

## 1. Titre

- Qui Doit Quoi — « Partagez vos dépenses, on fait les comptes. »
- [Nom et prénom], [Formation], [Établissement]
- Problème traité : répartir les dépenses communes sans erreur.

## 2. Contexte et besoin

- Dépenses avancées par différentes personnes dans un groupe.
- Suivi manuel difficile et risques d'erreurs d'arrondi.
- Objectif : enregistrer les dépenses et rendre les soldes lisibles.

## 3. Utilisateurs et fonctionnalités

- Créer un compte et se connecter.
- Créer un groupe, gérer ses membres et enregistrer ses dépenses.
- Consulter les soldes et déterminer qui doit recevoir ou rembourser.
- Limiter chaque compte à ses groupes.

## 4. Architecture

- Angular standalone dans le navigateur.
- API REST Spring Boot et DTO JSON.
- PostgreSQL pour la persistance.
- Nginx et Docker Compose pour servir et orchestrer l'application.
- Visuel : reprendre le diagramme d'architecture de `rapport/rapport.md`.

## 5. Modèle de données

- `Utilisateur` possède des `Groupe`.
- Un `Groupe` contient des `Membre` et des `Depense`.
- Une dépense référence un payeur et ses participants.
- Visuel : diagramme entité-association du rapport.

## 6. Parcours de démonstration

- Ouvrir l'application et se connecter.
- Créer un groupe et ajouter quelques membres.
- Enregistrer une dépense et choisir les participants.
- Afficher le résumé des soldes.

## 7. Calcul exact des soldes

- Montants métier en `BigDecimal`.
- Répartition en centimes entiers.
- Centimes restants attribués selon l'identifiant croissant des membres.
- Exemple : 10,00 € répartis en 3,34 €, 3,33 € et 3,33 €.
- La somme des soldes du groupe reste égale à 0,00 €.

## 8. Frontend Angular

- Routage paresseux et composants standalone.
- Signaux dans les services pour exposer l'état.
- Formulaires réactifs et validateurs métier.
- Montrer un pipe de montant, un validateur et un signal dans le code.

## 9. Backend et sécurité

- Contrôleurs REST, DTO validés et services métier.
- JWT stateless et mots de passe hachés avec BCrypt.
- Rôles `ADMIN` et `UTILISATEUR`.
- Vérification de propriété pour isoler les groupes.

## 10. Swagger et contrat API

- Présenter Swagger UI sur `/swagger`.
- Montrer les opérations documentées et les schémas de DTO.
- Expliquer l'utilité d'un contrat OpenAPI en français.
- Visuel : `docs/swagger.png`.

## 11. Tests et Docker

- Backend : 18 tests.
- Frontend : 37 tests et compilation de production.
- PostgreSQL, API et frontend orchestrés par Docker Compose.
- Clone propre : backend sain, frontend HTTP 200 et chemins OpenAPI accessibles avec un mapping isolé des ports hôtes.
- Vérification sur les ports par défaut à présenter après sa réalisation sur un environnement où ils sont disponibles.

## 12. Gestion du projet et conclusion

- Phases, Issues, branches et Pull Requests.
- Résultats obtenus et limites du périmètre.
- Conclusion : application testée et reproductible.
- Perspectives : extensions éventuelles à décider hors du périmètre obligatoire.
