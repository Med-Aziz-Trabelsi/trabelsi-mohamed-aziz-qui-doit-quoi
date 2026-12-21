# Qui Doit Quoi

Application web de partage des dépenses entre amis ou colocataires. Créez un groupe, ajoutez les dépenses communes et consultez les soldes de chaque membre.

## Technologies

- Frontend : Angular standalone, TypeScript strict et SCSS.
- Backend : Spring Boot 3, Java 21 et Maven.
- Base de données : PostgreSQL.
- Documentation API : Swagger UI.
- Conteneurisation : Docker Compose.

## Avancement

L'application Angular propose la gestion des groupes, membres et dépenses, le calcul des soldes, la vérification des adresses courriel et la récupération des mots de passe. L'API Spring Boot expose les mêmes fonctionnalités avec isolation des groupes par compte. Swagger et l'environnement Docker Compose sont disponibles.

## Structure

```text
frontend/   Application Angular
backend/    API REST Spring Boot
docs/       Décisions, avancement et suivi GitHub
```

## Prérequis

- Node.js compatible avec Angular 21 (voir `frontend/package.json`).
- JDK 21 pour exécuter les tests backend hors Docker; le Maven Wrapper est fourni.
- Docker Engine et Docker Compose v2.

## Vérifications du socle

Depuis la racine du dépôt, installer les dépendances :

```powershell
Set-Location frontend
npm install
```

Pour lancer l'interface dans un terminal :

```powershell
Set-Location frontend
npm start
```

Pour vérifier l'interface :

```powershell
Set-Location frontend
npm test
npm run build
```

Pour exécuter les tests backend :

```powershell
Set-Location backend
.\mvnw.cmd test
```

## Lancement avec Docker Compose

Depuis la racine du dépôt, créer le fichier local d'environnement à partir du modèle :

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Les valeurs du modèle sont fictives. Modifier les identifiants dans `.env` pour l'environnement local; ce fichier est ignoré par Git.
Le backend exige `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD` (au moins 12 caractères) et `APP_JWT_SECRET` (au moins 32 octets UTF-8); `APP_JWT_EXPIRATION_SECONDS` règle la durée de validité du jeton et vaut 3600 par défaut. L'administrateur est créé si son adresse n'existe pas déjà; son mot de passe est appliqué à la création seulement. Les groupes historiques sans propriétaire sont alors attribués à cet administrateur. Modifier le secret JWT invalide les jetons déjà émis.
Si `.env` a été créé avant l'ajout de l'authentification, reporter ces nouvelles variables depuis `.env.example` sans remplacer les identifiants de base de données existants.
La vérification des nouvelles inscriptions et la récupération du mot de passe nécessitent un serveur SMTP. Pour Gmail, configurez le compte de test avec `smtp.gmail.com` sur le port `587`, authentification et STARTTLS obligatoires. L'adresse `APP_EMAIL_FROM` doit correspondre à `MAIL_USERNAME`.

Google exige la validation en deux étapes pour créer un mot de passe d'application. Créez-en un pour un compte Gmail de test et placez-le uniquement dans le fichier `.env` local; retirez les espaces affichés par Google. N'utilisez pas le mot de passe normal du compte et ne copiez jamais le mot de passe d'application dans le code, un commit ou une conversation.

Exemple de configuration à compléter localement (les marqueurs sont fictifs) :

```dotenv
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=adresse-de-test@gmail.com
MAIL_PASSWORD=mot-de-passe-application-a-remplacer
MAIL_SMTP_AUTH=true
MAIL_SMTP_STARTTLS_ENABLE=true
MAIL_SMTP_STARTTLS_REQUIRED=true
APP_EMAIL_FROM=adresse-de-test@gmail.com
APP_PUBLIC_BASE_URL=http://localhost:4200
```

Si `.env` existe déjà, ajoutez ou modifiez uniquement ces clés sans remplacer les paramètres de la base ni ceux de l'administrateur. Pour tester, inscrivez le compte Gmail de test depuis `/inscription`, ouvrez le lien de vérification reçu, puis utilisez `/mot-de-passe-oublie` pour valider l'envoi et l'utilisation du lien de réinitialisation. Ne testez pas sur le compte administrateur ni sur une adresse personnelle. Redémarrez le backend après toute modification de `.env` :

```powershell
docker compose up --build -d backend
docker compose ps
```

Les tests automatisés simulent l'expéditeur et ne contactent jamais Gmail. Aucun endpoint d'envoi libre n'est exposé : seuls les parcours transactionnels du compte peuvent envoyer un courriel. Sans SMTP valide, les demandes échouent explicitement et aucun compte non vérifié n'est conservé. Les comptes déjà présents restent vérifiés.

Sources officielles : [mots de passe d'application Google](https://support.google.com/accounts/answer/185833?hl=fr) et [paramètres SMTP Gmail](https://support.google.com/mail/answer/7104828?hl=fr).

Construire les images et démarrer PostgreSQL, le backend et le frontend :

```powershell
docker compose up --build
```

Cette commande reste attachée au terminal. Pour démarrer les services en arrière-plan :

```powershell
docker compose up --build -d
docker compose ps
```

Accès locaux :

- Application Angular : `http://localhost:4200`
- API REST : `http://localhost:5000/api/groupes` (et autres ressources sous `/api`)
- Swagger UI : `http://localhost:5000/swagger`
- Santé du backend : `http://localhost:5000/actuator/health`

L'inscription est disponible sur `http://localhost:4200/inscription` et la connexion sur `/connexion`. Une nouvelle inscription doit être confirmée par le lien envoyé par courriel avant la première connexion. La page `/mot-de-passe-oublie` demande un lien de récupération et `/verification-courriel` permet de renvoyer le lien de confirmation. Le jeton de session est conservé uniquement en mémoire dans le navigateur; un rechargement ferme la session. L'administrateur initial, configuré dans `.env`, peut gérer tous les groupes; chaque compte utilisateur ne voit que ses propres groupes. Le formulaire d'inscription ne permet pas de choisir le rôle.

Le proxy Nginx transmet les requêtes `/api` du frontend au backend. Le volume nommé `postgres_data` conserve les données PostgreSQL lorsque les conteneurs sont arrêtés ou recréés. Pour arrêter les services sans supprimer les données :

```powershell
docker compose down
```

## API disponible

- Groupes : `GET` et `POST /api/groupes`; `GET`, `PUT` et `DELETE /api/groupes/{id}`; `GET /api/groupes/{id}/soldes`.
- Membres : `GET` et `POST /api/membres`; `GET`, `PUT` et `DELETE /api/membres/{id}`. La liste accepte le filtre facultatif `groupeId`.
- Dépenses : `GET` et `POST /api/depenses`; `GET`, `PUT` et `DELETE /api/depenses/{id}`. La liste accepte le filtre facultatif `groupeId`.
- Authentification : `POST /api/auth/inscription`, `POST /api/auth/connexion`, `POST /api/auth/verification-courriel`, `POST /api/auth/renvoyer-verification`, `POST /api/auth/reinitialisation` et `PUT /api/auth/reinitialisation`; le changement authentifié utilise `PUT /api/auth/mot-de-passe`.

Les routes de groupes, membres et dépenses ainsi que le changement de mot de passe exigent un jeton Bearer JWT. Les opérations d'inscription, de connexion, de vérification et de récupération, Swagger, OpenAPI et l'endpoint de santé restent publics. Les réponses aux demandes de récupération ne révèlent pas si l'adresse correspond à un compte. Les ressources sont échangées sous forme de DTO JSON. Une dépense vérifie que son payeur et ses participants appartiennent au groupe choisi. Un membre associé à une dépense ne peut pas être supprimé ni déplacé vers un autre groupe.

Une base vide est initialisée avec un administrateur, un groupe et des données de démonstration.

Lorsque le backend est lancé directement, Swagger UI est disponible sur `http://localhost:8080/swagger` et le document OpenAPI JSON sur `http://localhost:8080/v3/api-docs`. Avec Docker Compose, le backend est accessible sur le port `5000`.

## Documentation et soutenance

Capture de l'interface Swagger UI :

![Documentation Swagger UI de l'API](docs/swagger.png)

- [Brouillon du rapport](rapport/rapport.md)
- [Plan de présentation](presentation/plan.md)
- [Scénario de démonstration](docs/scenario-demo.md)
- [Test simple de l'API avec Swagger](docs/test-swagger.md)
- [Signaux Angular dans un composant](docs/signaux-angular.md)
- [Compétences techniques mobilisées](docs/competences-techniques.md)

## Sources externes et outils

- [Documentation Angular](https://angular.dev/)
- [Référence Spring Boot](https://docs.spring.io/spring-boot/reference/)
- [Documentation Java 21](https://docs.oracle.com/en/java/javase/21/)
- [Documentation PostgreSQL 16](https://www.postgresql.org/docs/16/)
- [Documentation Docker Compose](https://docs.docker.com/compose/)
- [Documentation springdoc-openapi](https://springdoc.org/)
- [Documentation GitHub Copilot](https://docs.github.com/en/copilot)

GitHub Copilot a été utilisé comme outil d'assistance au développement. Les choix techniques et le code doivent être compris et validés avant la soutenance.
