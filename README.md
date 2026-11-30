# API REST sécurisée avec Spring Boot

API REST JSON de gestion de produits et d'utilisateurs développée avec Spring Boot, PostgreSQL, Spring Security (JWT) et Swagger UI.

## Stack technique et versions

| Composant | Version |
|---|---|
| Java (JDK) | 21 |
| Spring Boot | 4.2.0 |
| Maven | 3.9.9 |
| Spring Web (`spring-boot-starter-webmvc`) | 4.2.0 (parent) |
| Spring Security (`spring-boot-starter-security`) | 4.2.0 (parent) |
| JPA / Hibernate (`spring-boot-starter-data-jpa`) | 4.2.0 (parent) |
| PostgreSQL | 16 (pilote JDBC géré par Spring Boot) |
| JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | 0.12.6 |
| Springdoc OpenAPI / Swagger UI | 3.0.0 |

Pour vérifier que Maven utilise bien le JDK 21 :

```bash
mvn -version
```

## Configuration de PostgreSQL

Se connecter avec un compte d'administration PostgreSQL (par exemple `postgres`), adapter le mot de passe dans [db/init.sql](db/init.sql) puis exécuter le script :

```bash
psql -U postgres -f db/init.sql
```

Ce script effectue les opérations suivantes :
- création du rôle de connexion `tp_api` sans privilèges de superutilisateur (`NOSUPERUSER NOCREATEDB NOCREATEROLE`) ;
- création de la base `tp_rest` avec `tp_api` comme propriétaire ;
- attribution des droits `USAGE` et `CREATE` sur le schéma `public` à `tp_api`.

L'application se connecte uniquement avec le rôle `tp_api`, jamais avec le compte d'administration.

## Variables d'environnement

L'application lit sa configuration depuis les variables d'environnement suivantes (aucun mot de passe ni clé JWT n'est codé en dur) :

| Variable | Exemple fictif | Rôle |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/tp_rest` | URL JDBC PostgreSQL |
| `DB_USERNAME` | `tp_api` | Identifiant de connexion |
| `DB_PASSWORD` | `<mot_de_passe_local_a_definir>` | Mot de passe du rôle `tp_api` |
| `JWT_SECRET_BASE64` | `<cle_base64_generee_localement>` | Clé secrète Base64 pour signer les JWT (HS256) |
| `JWT_TTL_SECONDS` | `900` | Durée de validité du jeton en secondes (15 minutes) |
| `SPRING_PROFILES_ACTIVE` | `tp` | Profil Spring actif |

Si `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` ou `JWT_SECRET_BASE64` est absent, ou si la clé JWT décodée fait moins de 32 octets, l'application refuse de démarrer.

### Génération de la clé JWT

La clé doit provenir d'au moins 32 octets aléatoires encodés en Base64 :

Sous PowerShell :
```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

Sous Linux / macOS :
```bash
openssl rand -base64 32
```

### Chargement des variables en local

Un modèle sans secret est fourni dans [.env.example](.env.example). Spring Boot ne lit pas automatiquement les fichiers `.env` : il faut soit exporter les variables dans le terminal avant de lancer l'application, soit les renseigner dans la configuration d'exécution de l'IDE. Les fichiers `.env` locaux sont exclus du suivi Git via `.gitignore`.

Exemple sous PowerShell :
```powershell
$env:SPRING_PROFILES_ACTIVE="tp"
$env:DB_URL="jdbc:postgresql://localhost:5432/tp_rest"
$env:DB_USERNAME="tp_api"
$env:DB_PASSWORD="<mot_de_passe_local_a_definir>"
$env:JWT_SECRET_BASE64="<cle_base64_generee_localement>"
$env:JWT_TTL_SECONDS="900"
```

## Démarrage et persistance

Lancer l'application avec le profil `tp` :

```bash
mvn spring-boot:run
```

Swagger UI est alors accessible à l'adresse : `http://localhost:8080/swagger-ui/index.html` (la documentation est désactivée hors du profil `tp`).

Dans le profil `tp`, `spring.jpa.hibernate.ddl-auto` est réglé sur `update`. Contrairement à `create` ou `create-drop` qui recréent ou suppriment le schéma à chaque démarrage, `update` conserve les tables et les données existantes entre deux redémarrages. Ce réglage reste limité au profil `tp` (hors profil `tp`, la valeur est `validate`). Il ne remplace pas un outil de migration et ne modifie pas certaines contraintes déjà existantes en base.

## Initialisation du premier administrateur et d'un utilisateur de test

### Premier compte ADMIN (profil `bootstrap`)

Le profil `bootstrap` est désactivé par défaut. Pour créer le premier administrateur sur une base vierge :

1. Définir temporairement les variables d'environnement suivantes en plus de celles du profil `tp` :
```powershell
$env:SPRING_PROFILES_ACTIVE="tp,bootstrap"
$env:BOOTSTRAP_ADMIN_NAME="Administrateur Principal"
$env:BOOTSTRAP_ADMIN_EMAIL="admin@exemple.local"
$env:BOOTSTRAP_ADMIN_PASSWORD="<mot_de_passe_admin_a_definir>"
```
2. Démarrer une seule instance de l'application. Le compte est créé uniquement s'il n'existe aucun `ADMIN` en base. Si un `ADMIN` existe déjà, aucun compte n'est modifié. Si aucun `ADMIN` n'existe mais que l'email est déjà utilisé, le démarrage s'arrête avec une erreur explicite sans modifier le compte existant.
3. Arrêter l'application, retirer `bootstrap` de `SPRING_PROFILES_ACTIVE` ainsi que les variables `BOOTSTRAP_ADMIN_*`, puis redémarrer avec `SPRING_PROFILES_ACTIVE=tp`.

### Création d'un utilisateur standard (USER)

Appeler `POST /api/auth/register` (route publique) avec un corps JSON :

```json
{
  "name": "Utilisateur Test",
  "email": "user@exemple.local",
  "password": "<mot_de_passe_user_a_definir>"
}
```

Le serveur attribue automatiquement le rôle `USER`.

## Endpoints de l'API

| Méthode | URI | Description | Accès | Statut |
|---|---|---|---|---|
| POST | `/api/auth/register` | Inscrire un compte USER | Public | 201 |
| POST | `/api/auth/login` | Authentifier et émettre un JWT | Public | 200 |
| GET | `/api/products` | Lister les produits | USER ou ADMIN | 200 |
| GET | `/api/products/{id}` | Consulter un produit | USER ou ADMIN | 200 |
| POST | `/api/products` | Créer un produit | ADMIN | 201 |
| PUT | `/api/products/{id}` | Modifier un produit | ADMIN | 200 |
| DELETE | `/api/products/{id}` | Supprimer un produit | ADMIN | 204 |
| GET | `/api/users` | Lister les utilisateurs | ADMIN | 200 |
| GET | `/api/users/{id}` | Consulter un utilisateur | ADMIN | 200 |
| POST | `/api/users` | Créer un utilisateur et son rôle | ADMIN | 201 |
| PUT | `/api/users/{id}` | Modifier un utilisateur | ADMIN | 200 |
| DELETE | `/api/users/{id}` | Supprimer un utilisateur | ADMIN | 204 |

Les erreurs sont renvoyées au format JSON avec les champs `status`, `message`, `errors` (si erreurs par champ), `timestamp` et `path`.

## Choix de sécurité

- Mots de passe : validation de la longueur (8 à 72 caractères Unicode, espaces conservés) puis hachage avec BCrypt. Aucun mot de passe ni hachage n'est retourné dans les réponses ou écrit dans les logs.
- JWT : jetons signés en HS256 contenant l'identifiant utilisateur en `sub`, la date d'émission `iat` et la date d'expiration `exp` (900 secondes par défaut).
- Contrôle en base à chaque requête : le filtre JWT recharge l'utilisateur à partir du `sub` vérifié afin d'appliquer son rôle actuel en base (`ROLE_USER` ou `ROLE_ADMIN`). Un compte supprimé reçoit un 401 et un compte rétrogradé perd immédiatement ses droits ADMIN.
- Mode stateless et CSRF : aucune session serveur, aucun formulaire de connexion ni HTTP Basic ne sont activés. Comme l'authentification passe uniquement par l'en-tête `Authorization: Bearer` sans cookie, la protection CSRF est désactivée.
- Connexion : un email inconnu et un mot de passe incorrect renvoient le même message générique en 401.
- Limites retenues pour le TP : le renouvellement (refresh token) et la révocation anticipée d'un JWT après changement de mot de passe ne sont pas implémentés ; un jeton déjà émis reste valide jusqu'à son expiration tant que le compte existe.

## Tests

Lancer la suite de tests avec Maven :

```bash
mvn test
```

Les tests utilisent le profil `test` (base H2 en mémoire et clé JWT dédiée aux tests) et couvrent l'inscription, la connexion, la gestion des jetons, les droits par rôle, le CRUD complet des produits et des utilisateurs, les validations de champs et les cas d'erreur (400, 401, 403, 404, 409).

## Scénario de vérification dans Swagger UI

1. Ouvrir `http://localhost:8080/swagger-ui/index.html` sans authentification et créer un compte via `POST /api/auth/register`.
2. Se connecter avec ce compte sur `POST /api/auth/login` et copier la valeur de `accessToken`.
3. Cliquer sur le bouton Authorize, coller le jeton seul (sans le préfixe `Bearer`), puis valider.
4. Appeler `GET /api/products` (200), puis tester `POST /api/products` et `GET /api/users` (403).
5. Retirer l'autorisation, se connecter avec le compte ADMIN, puis coller le nouveau jeton dans Authorize.
6. Tester la création, consultation, modification et suppression d'un produit puis d'un utilisateur.
7. Retirer l'autorisation et vérifier qu'un appel à `GET /api/products` renvoie 401.
