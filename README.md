# Food Truck Orders

Application de commande pour un food truck (projet de formation CDA) : les clients commandent depuis l'application, les cuisiniers voient et traitent les commandes en direct.

## Installation

**Prérequis** : JDK 17, Node.js `^20.19.0` ou `>=22.12.0`, MySQL, Git. Maven n'est pas à installer (le wrapper `mvnw` est inclus).

### 1. Récupérer le projet
```bash
git clone https://github.com/LordSpeculoos/food-truck-orders
cd food-truck-orders
```

### 2. Créer la base de données
```sql
CREATE DATABASE food_truck CHARACTER SET utf8mb4;
```

### 3. Définir les variables d'environnement

| Variable | Obligatoire | Description |
|---|---|---|
| `DB_URL` | oui | URL JDBC, par exemple `jdbc:mysql://localhost:3306/food_truck` |
| `DB_USERNAME` | oui | Utilisateur MySQL |
| `DB_PASSWORD` | oui | Mot de passe MySQL |
| `JWT_SECRET` | oui | Secret de signature des jetons (32 caractères minimum) |
| `ADMIN_USERNAME` | non | Premier administrateur, créé au démarrage s'il n'existe pas |
| `ADMIN_PASSWORD` | non | Mot de passe de ce compte |

PowerShell (ne commitez jamais ces valeurs) :
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/food_truck"
$env:DB_USERNAME = "<utilisateur>"
$env:DB_PASSWORD = "<mot-de-passe>"
$env:JWT_SECRET = "<au-moins-32-caracteres-aleatoires>"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "<mot-de-passe-admin>"
```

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

## Rôles et fonctionnalités

| Rôle | Fonctionnalités |
|---|---|
| `CLIENT` (attribué à toute inscription publique) | Inscription et connexion<br>Menu du jour (plats épuisés signalés et non commandables)<br>Choix des quantités, paiement simulé, envoi de la commande<br>Suivi en direct : En attente, En préparation, Prête, Livrée (temps de livraison estimé factice)<br>Validation de la livraison quand la commande est prête (`PATCH /api/commandes/{id}/livraison`)<br>Historique des commandes (côté API) |
| `COOK` | Tout ce que fait un client, plus :<br>Tableau de bord en direct des commandes en cours<br>Passage au statut suivant : `EN_ATTENTE` → `EN_PREPARATION` → `PRETE` → `LIVREE`<br>Gestion des plats et de leur disponibilité (côté API) |
| `ADMIN` | Droits du cuisinier, plus la création et la liste des comptes cuisiniers |

**Sécurité et temps réel**
- Authentification par jeton JWT (60 minutes) conservé dans le `localStorage`. Déconnexion automatique sur réponse 401.
- WebSocket STOMP (`/ws`) : la cuisine s'abonne à `/topic/cuisine`, un client à `/topic/commandes/{id}` (ses commandes uniquement). En cas de coupure, le front se reconnecte toutes les 5 secondes et relit les données.
- Limite de connexion : 5 essais ratés par nom d'utilisateur, puis blocage d'une minute (réponse 429).

## Stack technique

| Couche | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 4.2.0, Spring Data JPA, Spring Security, WebSocket (STOMP), Lombok |
| Authentification | JWT (jjwt 0.12.6) |
| Base de données | MySQL (schéma géré par Hibernate, `ddl-auto=update`) ; H2 pour le développement |
| Frontend | React 19, React Router 7, Vite 8, ESLint |
| Documentation et tests | springdoc-openapi (Swagger), Postman, JUnit / Spring Test |

## Documentation et tests

- Swagger UI : http://localhost:8080/swagger-ui.html
- Collection Postman : [postman/](postman/)
- Tests : `./mvnw test` (backend), `npm run lint` et `npm run build` (dans `frontend/`)

## Structure du projet

```
food-truck-orders/
├── src/main/java/com/specu/food_truck_eater/   # API : config, controller, service, model, repository, security, dto
├── frontend/src/                               # React : api, context, components, pages
└── postman/                                    # collection Postman
```

## Limites connues

- Le jeton JWT dans le `localStorage` est lisible par un script injecté (faille XSS).
- La limite de connexion est appliquée par nom d'utilisateur, pas par IP. Le compteur est en mémoire : remis à zéro au redémarrage et non partagé entre instances. Un rafraîchissement de la page réactive le formulaire, mais l'API répond 429 jusqu'à la fin du blocage.

## Dépannage

- **Le backend ne démarre pas** : vérifiez que `DB_*` et `JWT_SECRET` (32 caractères minimum) sont définis dans le terminal qui lance Maven.
- **Erreur CORS** : seule l'origine `http://localhost:5173` est autorisée.
- **Redirection vers la connexion** : le jeton a expiré, reconnectez-vous.
