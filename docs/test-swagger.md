# Démonstration simple de l'API avec Swagger

## Préparation

1. Depuis la racine du dépôt, lancer les services avec `docker compose up --build -d`.
2. Confirmer que PostgreSQL et le backend sont sains avec `docker compose ps`.
3. Ouvrir Swagger UI : <http://localhost:5000/swagger>.
4. Utiliser le compte local de démonstration. Ses identifiants sont dans le fichier ignoré `docs/comptes-demo.local.md`; ne pas les copier dans un document, une capture ou une présentation.

Une base vide est initialisée avec un groupe et des données de démonstration. Si les services sont déjà lancés, ne pas les reconstruire pendant les cinq minutes de présentation.

## Parcours à montrer

### 1. Explorer le contrat

- Développer les sections **Authentification** et **Groupes**.
- Montrer un endpoint, sa description, ses paramètres, les schémas de requête et les réponses HTTP annoncées.
- Ouvrir <http://localhost:5000/v3/api-docs> pour montrer le document OpenAPI JSON brut.

### 2. Se connecter

1. Développer `POST /api/auth/connexion`, cliquer sur **Try it out**, puis remplacer les valeurs d'exemple par celles du compte local :

   ```json
   {
     "email": "courriel-du-compte-local",
     "motDePasse": "mot-de-passe-du-compte-local"
   }
   ```

2. Cliquer sur **Execute**. Une connexion réussie retourne HTTP `200` et un objet contenant `jeton`, `type`, `expireDans` et `utilisateur`.
3. Utiliser le bouton **Authorize** et coller le jeton retourné dans le champ Bearer. Ne pas afficher ce jeton dans une capture ou le conserver dans une note.

### 3. Appeler une route protégée

1. Développer `GET /api/groupes`, cliquer sur **Try it out**, puis **Execute**. Avec le jeton valide, la réponse attendue est HTTP `200` et contient les groupes accessibles au compte.
2. Relever l'identifiant d'un groupe de la réponse.
3. Développer `GET /api/groupes/{id}/soldes`, remplacer `id` par cet identifiant et exécuter. La réponse attendue est HTTP `200` avec les soldes du groupe.
4. Expliquer qu'une route protégée sans jeton valide retourne HTTP `401`; cette vérification est facultative pendant une courte présentation.

## À retenir

- `/api/auth/connexion` est public; les routes financières demandent une authentification Bearer.
- Swagger ajoute le schéma `Bearer` à la requête après autorisation.
- `GET /actuator/health` permet de vérifier séparément la santé du backend.
- Arrêter les conteneurs avec `docker compose down` si nécessaire; ne pas ajouter `--volumes`, qui supprimerait le volume de données.
