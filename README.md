# ecom-sec-app

Application e-commerce sécurisée avec Spring Boot, Angular et Keycloak.

Dépôt : [abdoheddaya/ecom-sec-app](https://github.com/abdoheddaya/ecom-sec-app).

Ce dépôt reprend un projet existant avec autorisation. Les nouveaux commits décrivent l'import de cette version et sa documentation ; ils ne revendiquent pas la création du code d'origine. Les anciens commits et leurs auteurs sont conservés dans [la branche d'archive](https://github.com/abdoheddaya/ecom-sec-app/tree/archive/history-before-import-20261206215103). Voir [PROVENANCE.md](PROVENANCE.md).

## Prérequis et exécution

- JDK 21 recommandé ; les versions Java déclarées dans chaque pom.xml restent inchangées.
- Maven Wrapper fourni dans chaque service (pas besoin de Maven global).
- Docker Compose pour les dépendances lorsque le dépôt fournit un fichier compose.

Configurer Keycloak et ses clients/roles conformément au guide ci-dessous. Dans app-angular : `npm ci`, `npm run build`, puis `npm start`.

Exécuter chaque service dans un terminal distinct, depuis son propre dossier :

```sh
# inventory-service
cd inventory-service
# Windows : .\mvnw.cmd test
./mvnw test
./mvnw spring-boot:run
# Après arrêt du service, revenir à la racine avant de choisir un autre service.

# order-service
cd order-service
# Windows : .\mvnw.cmd test
./mvnw test
./mvnw spring-boot:run
# Après arrêt du service, revenir à la racine avant de choisir un autre service.
```

## Environnement local reproductible

`docker compose up -d` démarre Keycloak sur `http://localhost:8080` et importe
le realm `ecom-app-realm`. Le client public `app-client` et l'utilisateur
`demo-admin` / `local-demo-only` sont réservés à la démonstration locale.
Ne pas utiliser ces identifiants en production ni exposer ce conteneur publiquement.

La variable `KEYCLOAK_PORT` permet de changer le port publié. Si ce port change,
adapter aussi l'URL Keycloak du frontend et les propriétés Spring
`spring.security.oauth2.resourceserver.jwt.issuer-uri` et `jwk-set-uri`.
Le client HTTP du service commandes accepte `INVENTORY_SERVICE_URL` (par défaut
`http://localhost:8087`).

Les tests Java des commandes remplacent uniquement le client inventaire par un
jeu de produits contrôlé et vérifient la création des commandes et de leurs lignes.
Les tests Angular couvrent le rendu anonyme/administrateur et les autorisations
du garde. Exécuter `npm test -- --watch=false` et `npm run build` dans `app-angular`.

## Droits et limites

Aucune licence de projet n'est fournie dans le dépôt source inspecté. Cette adaptation est publiée sur la base de l'autorisation de reprise, modification et publication déclarée par le responsable de ce dépôt. Elle n'ajoute aucune licence ni autorisation générale de réutilisation. Les avis de tiers restent applicables.

Les captures historiques ont été retirées de cette version pour ne pas republier de données personnelles ni de secrets de démonstration. Elles restent présentes dans l'historique archivé ; tout identifiant réel qui y aurait figuré doit être révoqué ou renouvelé.

Les identifiants et mots de passe de démonstration ne conviennent pas à la production. Le changement des espaces de noms Java peut rendre incompatibles d'anciens événements Axon sérialisés : utiliser un environnement de démonstration neuf ou prévoir une migration explicite, sans effacer les données existantes.

## Documentation technique conservée

# Keycloak – Partie 1 : Installation, configuration et authentification

Ce document résume les étapes réalisées lors de la première partie : installation de Keycloak, création d'un realm, d'un client, de rôles et d'utilisateurs, test de l'authentification avec Postman, puis personnalisation (OTP, politique de mot de passe, etc.).

---


## 1. Présentation de Keycloak

- Keycloak est un outil **open source** de gestion des identités et des accès (IAM).
- Il est développé avec **Quarkus** (framework Java concurrent de Spring pour les microservices, développé par JBoss/Red Hat) et une interface d'administration en **Angular**.
- Une nouvelle version sort environ tous les 3 à 6 mois. Pour un outil de sécurité, il est important de **mettre à jour régulièrement** car chaque mise à jour corrige souvent des failles.
- Versions rencontrées : 19 (il y a deux ans), 23 (démo), 26 (version actuelle).

Fonctionnalités principales vues :

| Fonctionnalité | Description |
|---|---|
| **Realm** | Territoire à sécuriser : ensemble d'applications, utilisateurs, rôles |
| **Client** | Une application (ex. un frontend) à sécuriser |
| **Rôles / Utilisateurs** | Gestion de l'identité et des droits |
| **Thèmes** | Personnalisation de la page d'authentification |
| **User Federation** | Délégation à un annuaire existant (LDAP, Active Directory) |
| **Identity Providers** | Authentification via GitHub, Google, Facebook, Twitter… |

---

## 2. Téléchargement et démarrage

1. Télécharger Keycloak depuis le site officiel (section *Downloads*).
2. Décompresser l'archive.
3. Démarrer en mode développement :

```bash
# Linux / macOS
bin/kc.sh start-dev

# Windows
bin\kc.bat start-dev
```
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
4. Accéder à la console : <http://localhost:8080>

---

## 3. Création du compte administrateur

- **Version 23** : au premier accès à la console d'administration, on crée l'administrateur depuis l'interface (ex. `admin` / `admin`).
- **Version 26** : le nom d'utilisateur et le mot de passe de l'administrateur doivent être fournis via des **variables d'environnement avant le démarrage** (`KC_BOOTSTRAP_ADMIN_USERNAME` et `KC_BOOTSTRAP_ADMIN_PASSWORD`).

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 4. Création du Realm

Un **Realm** est le « royaume » à sécuriser : il regroupe applications, utilisateurs, rôles, etc. C'est la première chose à créer pour chaque projet (ou ensemble de projets).

- Nom du realm créé : **`bdcc`**

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 5. Création du Client

Pour chaque application (ou frontend), on crée un **client**.

- **Client ID** : `app-client`
- Paramètres par défaut conservés.
- Point d'attention : **Web Origins** — si le domaine du frontend (ex. `http://localhost:4200`) n'est pas autorisé, on rencontrera des problèmes CORS. Ce paramètre sera défini plus tard lors de la sécurisation du frontend.

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 6. Création des rôles

Deux rôles créés :

- `USER`
- `ADMIN`

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 7. Création des utilisateurs

| Utilisateur | Email | Mot de passe | Temporaire |
|---|---|---|---|
| `user1` | user1@gmail.com | `1234` | Non |
| `user2` | user2@gmail.com | `1234` | Non |

- Pour définir le mot de passe : onglet **Credentials → Set password**.
- Par défaut, le mot de passe est *temporaire* (l'utilisateur doit le changer à la première connexion). Ici, l'option est **désactivée** pour faciliter les tests avec Postman.

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 8. Affectation des rôles aux utilisateurs

Dans l'onglet **Role mapping** de chaque utilisateur :

- `user1` → rôle `USER`
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

- `user2` → rôles `USER` et `ADMIN`
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

---

## 9. Test de l'authentification avec Postman

### Récupération de l'URL du Token Endpoint

*Realm settings → OpenID Endpoint Configuration* : ce lien (`.well-known/openid-configuration`) renvoie un JSON listant tous les endpoints, dont le `token_endpoint`.

```
http://localhost:8080/realms/ecom-app-realm/.well-known/openid-configuration
```
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
### Requête `POST`

**Headers**

| Clé | Valeur |
|---|---|
| `Content-Type` | `application/x-www-form-urlencoded` |

**Body** (`x-www-form-urlencoded`)

| Clé | Valeur |
|---|---|
| `grant_type` | `password` |
| `username` | `user1` |
| `password` | `1234` |
| `client_id` | `app-test` |

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

La réponse contient :

- `access_token` : expire par défaut après **300 secondes (5 min)**
- `refresh_token` : expire par défaut après **1800 secondes (30 min)**

Ces durées sont configurables dans Keycloak.

---

## 10. Analyse des tokens JWT

En collant le token sur <https://jwt.io> on peut en voir le contenu :

- **Access token** : signé avec **RSA**. Contient la date d'expiration (`exp`), `jti`, l'audience (`aud`), `sub` (identifiant de l'utilisateur), `realm_access` (rôles), ainsi que `given_name`, `family_name`, `email`, etc.
- **Refresh token** : signé avec **HMAC**. Il ne sert qu'à renouveler les tokens : il ne contient ni rôles ni informations utilisateur, seulement l'identifiant et la date d'expiration.

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
> 💡 Cas d'usage : une application mobile envoie le formulaire (username/mot de passe), reçoit le token, le stocke, puis l'utilise pour accéder au backend.

---

## 11. Authentification avec Refresh Token

On remplace `grant_type=password` par `grant_type=refresh_token` : plus besoin de username/mot de passe.

| Clé | Valeur |
|---|---|
| `grant_type` | `refresh_token` |
| `client_id` | `app-test` |
| `refresh_token` | *(valeur du refresh token)* |

Keycloak renvoie un **nouvel access token** et un **nouveau refresh token**.

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

## 12. Authentification avec Client Credentials

Utile pour l'authentification **entre services backend**.

### Configuration dans Keycloak

*Clients → app-test → Settings → Capability config / Authentication flow* :

- Activer **Client authentication**
- Activer **Service account roles**
- Enregistrer, puis récupérer le **Client secret** dans l'onglet **Credentials**

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
### Requête Postman

| Clé | Valeur |
|---|---|
| `grant_type` | `client_credentials` |
| `client_id` | `app-test` |
| `client_secret` | *(secret copié)* |


> ⚠️ Une fois **Client authentication** activée, l'authentification par `password` nécessite aussi l'envoi du `client_secret`, sinon la requête est refusée (*non autorisé*).

*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
---

# Part 2 : Sécuriser une architecture micro-service Spring / Angular avec Keycloak

## 1. Backend Spring Boot (`inventory-service`)

### 1er test
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 2. Frontend Angular

### Navbar
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### 1er test (navbar + components)
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### Liste des produits
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 3. Keycloak

### Test avec authentification Keycloak
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### Test de l'endpoint `/auth`
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### Test du `JwtAuthConverter`
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 4. Angular + Keycloak

### Test de l'intégration
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### Login
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

### Modification des paramètres de login dans Keycloak
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
# Part 3 : order-service + communication sécurisée entre microservices

Création d'un second microservice `order-service` (port 8088), sécurisé avec OAuth2 Resource Server (JWT Keycloak). Il communique avec `inventory-service` via **OpenFeign**, en propageant le JWT de l'utilisateur grâce à un `RequestInterceptor`.

## 1. Test de la base de données (h2-console)
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 2. Endpoint `GET /api/orders`
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 3. Liste des commandes dans Angular
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 4. Ajout du bouton Details
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*

## 5. Détails d'une commande
*Capture historique omise : elle peut contenir des identifiants, des données personnelles ou des espaces de noms obsolètes. Voir le code et les exemples textuels.*
