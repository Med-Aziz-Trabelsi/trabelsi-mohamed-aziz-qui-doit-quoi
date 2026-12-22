# Suivi GitHub

## Tableau de suivi

Nom : **Suivi du projet - Qui Doit Quoi**

Colonnes requises : **Backlog**, **À faire**, **En cours**, **En revue**, **Terminé**.

Le tableau GitHub privé est configuré avec ces colonnes. Les phases 1 à 4 sont suivies par les Issues #1, #3, #5 et #7; leurs PRs (#2, #4, #6 et #8) sont fusionnées.

Chaque Issue précise une description et un état; un responsable ou une échéance ne sont ajoutés que lorsque le suivi du projet l'exige.

## Tâche locale proposée — Phase 20

Cette tâche est préparée localement pour le propriétaire du dépôt; aucune Issue distante n'est créée dans cette phase.

### Titre

`[Tâche] Phase 20 — Démarrage Docker reproductible sans secrets`

### Responsable

Non attribué.

### Description

Permettre le démarrage de l'application depuis un clone propre avec Docker Compose, sans partager les identifiants de l'administrateur réel ni les secrets SMTP/JWT. Utiliser uniquement des valeurs fictives pour le profil local, capturer les courriels avec Mailpit par défaut, permettre le choix d'un SMTP privé par `.env`, limiter l'exposition locale aux ports loopback et documenter les vérifications reproductibles.

Critères d'acceptation : un clone démarre sans `.env` réel; les tests de vérification email fonctionnent sans envoyer de courriels externes; `.env` et les données de compte ne sont pas suivis par Git; la configuration Docker et les URLs locales sont documentées et testées.

### Date limite

Aucune échéance fixée.

### État

Prête à être créée par le propriétaire; aucune Issue distante n'a été créée.

### Phase

Phase 20 — Démarrage local reproductible et configuration sans secrets.

## Issues initiales proposées

| Titre                                                | Colonne initiale |
| ---------------------------------------------------- | ---------------- |
| Cahier des charges et validation du sujet            | À faire          |
| Maquettes de l'application                           | Backlog          |
| Conception de l'architecture et du modele de donnees | Backlog          |
| Mise en place du dépôt et des squelettes             | À faire          |
| Développement de l'API backend                       | Backlog          |
| Développement de l'application frontend              | Backlog          |
| Tests frontend et backend                            | Backlog          |
| Conteneurisation et vérification Docker              | Backlog          |
| Rédaction du rapport                                 | Backlog          |
| Préparation de la présentation et de la soutenance   | Backlog          |

Créer les Issues et les cartes dans le projet GitHub associé, puis les classer dans les colonnes indiquées.
