# Démonstration en cinq minutes

## Préparation avant la soutenance

Depuis la racine du dépôt, créer `.env` uniquement s'il n'existe pas déjà, puis renseigner localement les variables fictives du modèle. Ne pas projeter, partager ni commiter `.env`; le mot de passe administrateur est `APP_ADMIN_PASSWORD`.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:5000/actuator/health
```

Le premier build peut prendre du temps : démarrer les services avant le chronomètre. Une fois les services sains, ouvrir :

- Application : <http://localhost:4200>
- Swagger UI : <http://localhost:5000/swagger>
- Contrat OpenAPI JSON : <http://localhost:5000/v3/api-docs>

Le compte administrateur local est préparé dans `docs/comptes-demo.local.md`, un fichier ignoré par Git. Ne pas projeter ni partager ce fichier, le mot de passe ou le jeton JWT. Un groupe d'exemple et ses dépenses sont créés si la base est vide. Utiliser ce jeu de données évite de perdre du temps à préparer le scénario. L'inscription par email dépend du SMTP; elle n'est pas nécessaire pour cette démonstration.

Pour les étapes détaillées, consulter [le guide de test Swagger](./test-swagger.md), [l'exemple de signaux dans un composant](./signaux-angular.md) et [la synthèse des compétences](./competences-techniques.md).

## Déroulé chronométré

| Temps     | Démonstration                                                                                                                                                                                                                                                                  |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 0:00–0:35 | Présenter l'objectif et l'architecture : Angular, API REST Spring Boot, PostgreSQL, orchestrés par Docker Compose.                                                                                                                                                             |
| 0:35–1:10 | Ouvrir les groupes puis le groupe d'exemple. Montrer les membres, les dépenses et les soldes.                                                                                                                                                                                  |
| 1:10–1:45 | Expliquer un partage exact : les montants sont répartis en unités mineures et la somme des soldes est nulle. Présenter brièvement le formulaire de dépense sans nécessairement enregistrer de modification.                                                                    |
| 1:45–2:30 | Ouvrir `/swagger`, parcourir les groupes d'opérations et expliquer les schémas, paramètres et réponses documentés. Indiquer que `/v3/api-docs` fournit le contrat OpenAPI JSON.                                                                                                |
| 2:30–3:10 | Dans Swagger, exécuter `POST /api/auth/connexion` avec le compte administrateur local; autoriser le jeton retourné avec **Authorize**. Ne pas projeter les identifiants ni le jeton.                                                                                           |
| 3:10–3:40 | Exécuter `GET /api/groupes`, puis `GET /api/groupes/{id}/soldes` avec l'identifiant d'un groupe retourné. Montrer la réponse JSON et les codes HTTP.                                                                                                                           |
| 3:40–4:30 | Dans VS Code, ouvrir `frontend/src/app/pages/groupes/groupes-page.ts` et son gabarit : montrer `signal`, `.set()` et `@if (chargement())`. Expliquer que les signaux gèrent l'état et qu'Angular 21 est zoneless par défaut; consulter [le guide dédié](./signaux-angular.md). |
| 4:30–5:00 | Conclure par les tests automatisés, les contrôles d'accès par JWT et le rôle de Docker Compose.                                                                                                                                                                                |

Si un appel Swagger est déjà préparé avec une session, omettre la connexion et montrer plutôt l'authentification Bearer dans **Authorize**. Ne pas créer de compte pendant la présentation si le SMTP n'a pas été vérifié.

## Tester la documentation d'API

1. Ouvrir Swagger UI et développer **Groupes** pour consulter les opérations, paramètres, corps JSON et réponses.
2. `GET /actuator/health` est public et permet de vérifier que le backend répond.
3. Pour appeler une route protégée, obtenir un JWT par `POST /api/auth/connexion`, puis le fournir dans **Authorize**. Appeler ensuite `GET /api/groupes` ou `GET /api/groupes/{id}/soldes`.
4. Ouvrir `/v3/api-docs` pour voir le document OpenAPI brut, qui décrit le contrat de l'API.

## Fin de démonstration

Arrêter les conteneurs en conservant la base :

```powershell
docker compose down
```

Ne pas ajouter `--volumes` si les données PostgreSQL doivent être gardées.
