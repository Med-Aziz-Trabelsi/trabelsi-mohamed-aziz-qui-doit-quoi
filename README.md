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

Prérequis : Docker Desktop (ou Docker Engine) doit être démarré, avec Docker Compose v2. La construction récupère des images et dépendances; une connexion Internet et les accès aux registres Docker, Maven et npm sont donc nécessaires si ces éléments ne sont pas déjà en cache. Les ports locaux `4200`, `5000` et `8025` doivent être disponibles.

Depuis la racine du dépôt, un clone propre démarre sans créer de fichier `.env` :

```powershell
docker compose up --build
```

Compose utilise par défaut des valeurs de démonstration fictives adaptées à un usage local. Les ports de l'application, de l'API et de Mailpit sont liés à `127.0.0.1`; ils ne sont pas publiés sur le réseau local. Le compte administrateur initial utilise les valeurs fictives de `.env.example`; ne réutilisez pas ces valeurs pour un déploiement ou un serveur accessible à d'autres personnes.

Les courriels de vérification et de récupération sont capturés localement par Mailpit, accessible sur <http://localhost:8025>. Aucun compte SMTP ni secret n'est requis pour essayer ces parcours; les messages ne sont pas transmis à une boîte externe. Le volume PostgreSQL reste nommé `postgres_data` et conserve les données lors de l'arrêt des conteneurs. Les variables `POSTGRES_*` initialisent la base uniquement lors de la création du volume; modifier ces valeurs ne change pas les identifiants d'une base déjà créée. Conserver les identifiants associés à un volume existant et ne pas supprimer ce volume pour résoudre une erreur de connexion.

`.env.example` est un modèle suivi par Git, mais Compose ne le charge pas automatiquement. Sans `.env`, les valeurs fictives de Compose sont utilisées et Mailpit reste le serveur de courriel. Pour personnaliser un poste, créer `.env` depuis `.env.example` si le fichier n'existe pas, puis modifier les valeurs voulues. Compose charge automatiquement `.env`, qui est ignoré par Git et remplace les valeurs fictives. Les variables `POSTGRES_DB`, `POSTGRES_USER` et `POSTGRES_PASSWORD` sont reprises par le backend par défaut; les variables `SPRING_DATASOURCE_*` ne sont à ajouter que pour remplacer explicitement ce comportement. Ne jamais copier de secrets ou de mots de passe réels dans `.env.example`, le code, une Issue ou une Pull Request.

### SMTP Gmail facultatif

Pour envoyer les courriels vers une boîte Gmail de test plutôt que de les capturer dans Mailpit, configurer uniquement le `.env` local de chaque clone. Le dépôt fournit les paramètres SMTP non secrets ci-dessous; ils ne suffisent pas à s'authentifier. Chaque clone a besoin de son propre `MAIL_USERNAME` et mot de passe d'application. Google exige la validation en deux étapes pour créer un mot de passe d'application. Utiliser un compte de test dédié, ne pas utiliser le mot de passe normal du compte et ne jamais publier le mot de passe d'application. L'adresse `APP_EMAIL_FROM` doit correspondre à `MAIL_USERNAME`. Une adresse courriel publiée n'autorise pas l'envoi à partir du compte et peut recevoir du spam; ne publier qu'une adresse dédiée prévue à cet effet.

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

Si `.env` existe déjà, modifier uniquement ces clés sans remplacer les paramètres de la base ni ceux de l'administrateur. Après une modification de `.env`, recréer les services avec :

```powershell
docker compose up --build -d backend
docker compose ps
```

Les tests automatisés simulent l'expéditeur et ne contactent jamais Gmail. Aucun endpoint d'envoi libre n'est exposé : seuls les parcours transactionnels du compte peuvent envoyer un courriel. Sans SMTP externe valide, utilisez la boîte locale Mailpit; l'application continue de démarrer et les tests de vérification peuvent être réalisés sans compte Gmail.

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
- Boîte de réception SMTP locale : `http://localhost:8025`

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
