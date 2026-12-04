# Scénario de démonstration

## Préparation

1. Depuis un clone propre, créer `.env` à partir de `.env.example` et remplacer les valeurs fictives.
2. Lancer les services :

   ```powershell
   docker compose up --build
   ```

3. Vérifier l'état des conteneurs avec `docker compose ps`.
4. Ouvrir l'application sur `http://localhost:4200` et Swagger UI sur `http://localhost:5000/swagger`.

## Démonstration fonctionnelle

1. Se connecter avec le compte administrateur configuré localement, sans afficher ni partager son mot de passe.
2. Créer un groupe de démonstration avec un nom, une description et la devise EUR.
3. Ajouter trois membres au groupe.
4. Créer une dépense de 10,00 € payée par l'un des membres et répartie entre les trois participants.
5. Montrer la dépense et le résumé des soldes; expliquer la répartition 3,34 €, 3,33 € et 3,33 €.
6. Vérifier que la somme des soldes affichés est nulle.
7. Montrer la page de connexion puis l'inscription sans saisir ni projeter de donnée personnelle réelle.

## Démonstration technique

1. Ouvrir Swagger UI et présenter les routes de groupes, membres, dépenses, soldes et authentification.
2. Montrer un pipe de formatage de montant dans `frontend/src/app/partage/pipes/montant.pipe.ts`.
3. Montrer le validateur de dépense dans `frontend/src/app/partage/validateurs/depense-validateurs.ts`.
4. Montrer un signal d'état dans un service Angular, par exemple `frontend/src/app/core/services/groupe.service.ts`.
5. Expliquer brièvement la vérification de propriété des groupes côté backend et le jeton Bearer.

## Fin de démonstration

- Mentionner les tests automatisés backend et frontend, puis la compilation Angular.
- Résumer le rôle de Docker Compose et du volume PostgreSQL.
- Arrêter les services après la démonstration avec `docker compose down`; ne pas ajouter l'option `--volumes` si les données doivent être conservées.
