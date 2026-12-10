# Food Truck Orders

Application de commande pour un food truck (projet de formation CDA) : les clients commandent depuis l'application, les cuisiniers voient et traitent les commandes.

## Fonctionnalités

### Client
- Inscription et connexion
- Consultation du menu du jour (les plats épuisés sont signalés et ne peuvent pas être ajoutés)
- Choix des quantités avec les boutons « + » et « − »
- Validation de la commande, avec une étape de paiement simulé
- Envoi de la commande à l'API
- Suivi de la commande par statut (En attente, En préparation, Prête, Livrée) mis à jour en direct (WebSocket), avec un temps de livraison estimé (factice)
- Validation de la livraison : quand la commande est prête, le bouton « Valider la livraison » passe la commande à Livrée (route dédiée `PATCH /api/commandes/{id}/livraison`, seule action de statut ouverte au client)
- Historique des commandes (disponible côté API)

### Cuisinier
- Tableau de bord des commandes en cours (numéro et contenu de chaque commande), avec les nouvelles commandes et les changements de statut en direct (WebSocket)
- Passage d'une commande au statut suivant : `EN_ATTENTE` → `EN_PREPARATION` → `PRETE` → `LIVREE`
- Gestion des plats et de leur disponibilité (disponible côté API)

### Général
- Temps réel par WebSocket (STOMP, endpoint `/ws`) : la cuisine s'abonne à `/topic/cuisine`, un client à `/topic/commandes/{id}` (uniquement pour ses propres commandes). Si la connexion tombe, le front se reconnecte seul (toutes les 5 secondes) et relit les données pour rattraper les messages manqués
- Authentification par jeton JWT, conservé dans le `localStorage`
- Routes protégées par rôle (`CLIENT`, `COOK`, `ADMIN`) et redirection selon le rôle après connexion
- Déconnexion automatique si l'API répond 401 (jeton expiré ou invalide)
- Limite des tentatives de connexion : 5 essais ratés par nom d'utilisateur, puis blocage d'1 minute (réponse 429 de l'API, formulaire désactivé côté front)
- Administration : un administrateur crée les comptes cuisiniers
- Documentation de l'API avec Swagger et collection Postman

## Limites connues

### Limite des tentatives de connexion
- Le blocage est appliqué par **nom d'utilisateur**, pas par adresse IP : l'IP n'est pas bloquée, et une même IP peut essayer d'autres comptes sans être limitée.
- Le formulaire de connexion est désactivé côté front pendant le blocage, mais un **rafraîchissement de la page le réactive**, et le cuisinier ou le client peut renvoyer une tentative. C'est l'API qui fait respecter la limite : elle répond toujours 429 tant que la minute n'est pas écoulée, même avec le bon mot de passe.
- Le compteur est conservé en mémoire : il est remis à zéro au redémarrage de l'API et n'est pas partagé entre plusieurs instances.

## Prévu
- Refonte de l'interface (UI)
- Refonte du tableau de bord cusinier pour le rendre plus détaillé et interactif
- Notification sound lors d'un changement d'état de la commande/récéption commande

## Stack technique

| Couche | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA (Hibernate), Spring Validation, Spring Security, WebSocket (STOMP), Lombok |
| Authentification | JWT (jjwt 0.12.6), expiration 60 minutes |
| Base de données | MySQL (`mysql-connector-j`), schéma géré par Hibernate (`ddl-auto=update`) ; H2 disponible pour le développement |
| Documentation API | springdoc-openapi 3.2.1 (Swagger UI), collection Postman |
| Frontend | React 19, React Router 7, Vite 8, ESLint |
| Outils | Maven (wrapper fourni), npm, JUnit / Spring Test |

## Prérequis

- JDK 17
- Node.js `^20.19.0` ou `>=22.12.0` (exigé par Vite 8) et npm
- MySQL (une base vide et un utilisateur ayant les droits dessus)
- Git

Maven n'est pas à installer : le wrapper `mvnw` est inclus.

## Installation et lancement

### 1. Récupérer le projet
```bash
git clone https://github.com/LordSpeculoos/food-truck-orders
cd food-truck-eater
```

### 2. Créer la base de données
```sql
CREATE DATABASE foodtruckeater CHARACTER SET utf8mb4;
```

### 3. Définir les variables d'environnement

| Variable | Obligatoire | Description |
|---|---|---|
| `DB_URL` | oui | URL JDBC, par exemple `jdbc:mysql://localhost:3306/food_truck` |
| `DB_USERNAME` | oui | Utilisateur MySQL |
| `DB_PASSWORD` | oui | Mot de passe MySQL |
| `JWT_SECRET` | oui | Secret de signature des jetons, 32 caractères minimum |
| `ADMIN_USERNAME` | non | Nom du premier administrateur, créé au démarrage s'il n'existe pas |
| `ADMIN_PASSWORD` | non | Mot de passe de ce compte |

PowerShell :
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/food_truck"
$env:DB_USERNAME = "<utilisateur>"
$env:DB_PASSWORD = "<mot-de-passe>"
$env:JWT_SECRET = "<au-moins-32-caracteres-aleatoires>"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "<mot-de-passe-admin>"
```
Ne commitez jamais ces valeurs.

### 4. Lancer l'API (http://localhost:8080)
```bash
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

### 5. Lancer le front (http://localhost:5173)
```bash
cd frontend
cp .env.example .env.local    # facultatif : VITE_API_URL vaut http://localhost:8080 par défaut
npm install
npm run dev
```

### 6. Premiers pas
1. Connectez-vous avec le compte administrateur défini à l'étape 3.
2. Créez un compte cuisinier (`POST /api/admin/cuisiniers`, via Swagger ou Postman).
3. Créez des plats (`POST /api/plats`) avec le compte cuisinier ou administrateur.
4. Inscrivez un client (`POST /api/users/register`), connectez-vous et passez une commande.

## Tests et qualité

```bash
./mvnw test                   # tests du backend
cd frontend
npm run lint                  # ESLint
npm run build                 # build de production
```

## Documentation de l'API

- Swagger UI : http://localhost:8080/swagger-ui.html
- Collection Postman : dossier [postman/](postman/)

## Rôles

| Rôle | Droits |
|---|---|
| `CLIENT` | Voir le menu, commander pour lui-même, suivre ses commandes. Rôle attribué à toute inscription publique. |
| `COOK` | Tout ce que fait un client, plus la file de la cuisine, le changement de statut des commandes et la gestion des plats. |
| `ADMIN` | Droits du cuisinier, plus la création et la liste des comptes cuisiniers. |

## Structure du projet

```
food-truck-eater/
├── src/main/java/com/specu/food_truck_eater/   # API Spring Boot
│   ├── config/         # sécurité, CORS, WebSocket
│   ├── controller/     # endpoints REST
│   ├── service/        # logique métier
│   ├── model/          # entités JPA
│   ├── repository/     # accès aux données
│   ├── security/       # JWT et filtres
│   └── dto/            # objets d'échange
├── frontend/src/       # application React
│   ├── api/            # appels à l'API
│   ├── context/        # contexte d'authentification
│   ├── components/     # composants réutilisables
│   └── pages/          # pages (connexion, menu, paiement, suivi, cuisine)
└── postman/            # collection Postman
```

## Dépannage

- **Le backend ne démarre pas** : vérifiez que les variables `DB_*` et `JWT_SECRET` sont définies dans le terminal qui lance Maven, et que `JWT_SECRET` fait au moins 32 caractères.
- **Erreur CORS dans le navigateur** : seule l'origine `http://localhost:5173` est autorisée. Lancez le front sur ce port.
- **Redirection vers la page de connexion** : le jeton dure 60 minutes, reconnectez-vous.

## Contribution

Travaillez sur une branche dédiée (par exemple `feature/...`) et ouvrez une pull request vers `main`.
