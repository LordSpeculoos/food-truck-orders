# Food Truck Orders

Application de commande pour un food truck (projet de formation CDA) : les clients commandent depuis l'application, les cuisiniers voient et traitent les commandes en direct.

<p align="center">
  <img src="docs/images/menu-client.png" width="30%" alt="Menu du jour côté client">
  <img src="docs/images/suivi-commande.png" width="30%" alt="Suivi de commande">
  <img src="docs/images/dashboard-cuisinier.png" width="30%" alt="Tableau de bord du cuisinier">
</p>

## Installation

**Prérequis** : JDK 17, Node.js `^20.19.0` ou `>=22.12.0`. 

### 1. Récupérer le projet
```bash
git clone https://github.com/LordSpeculoos/food-truck-orders
cd food-truck-orders
```

### 2. Lancer l'API (http://localhost:8080)
```bash
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

### 3. Lancer le front (http://localhost:5173)
```bash
cd frontend
npm install
npm run dev                   # facultatif : Pour tester sur mobile : npm run dev -- --host 
```

### 4. Premiers pas
1. Ouvrez votre navigateur sur http://localhost:5173/
2. Connectez-vous avec le compte `client_test` et le mot de passe `motdepasse123`
3. Connectez-vous sur une autre instance navigateur avec le compte `cuisinier_test` et le même mot de passe (navigation privée recomandé)
4. Passez une commande sur l'instance `client_test`
5. Traitez la commande sur l'instance `cuisinier_test`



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
| Base de données | H2 en mémoire pour le développement (par défaut) ; MySQL possible. Schéma créé par Flyway (db/migration), Hibernate le valide seulement (ddl-auto=validate) |
| Frontend | React 19, React Router 7, Vite 8, ESLint |
| Documentation et tests | springdoc-openapi (Swagger), Postman, JUnit / Spring Test |

## Database

 **Base H2** : créée automatiquement au lancement de l'API et vidée à son arrêt. Au démarrage, des comptes et des plats de test sont créés : `admin`, `cuisinier_test` et `client_test`. Les trois comptes partagent le même mot de passe  `motdepasse123` (À changer ou supprimer avant tout usage hors développement). 

> **MySQL (facultatif)** : pour utiliser MySQL à la place de H2, il faut une base vide, décommenter les lignes MySQL dans `application.properties` et commenter celles de H2. Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` sont alors nécessaires (par exemple `jdbc:mysql://localhost:3306/food_truck`). Pensez à déclarer vos variables d'environnement.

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

- Les comptes testes NE DOIVENT PAS être mis en production. La migration flyway doit être refactor le cas échéant. 
- Le jeton JWT dans le `localStorage` est lisible par un script injecté (faille XSS).
- La limite de connexion est appliquée par nom d'utilisateur, pas par IP. Le compteur est en mémoire : remis à zéro au redémarrage et non partagé entre instances. Un rafraîchissement de la page réactive le formulaire, mais l'API répond 429 jusqu'à la fin du blocage.

## Dépannage

- **Le backend ne démarre pas** : hors H2, vérifiez que `DB_*` et `JWT_SECRET` (32 caractères minimum) sont définis dans le terminal qui lance Maven.
- **Erreur CORS** : seule l'origine `http://localhost:5173` est autorisée, plus `http://<IP>:5173` pour chaque IP listée dans la variable `CORS_IPS_AUTORISEES` (ex. `set CORS_IPS_AUTORISEES=192.168.1.20` avant `mvnw spring-boot:run`).
- **Test depuis un téléphone** : le front (`npm run dev -- --host`) s'ouvre sur `http://<IP-du-PC>:5173`, mais `VITE_API_URL` pointe par défaut sur `localhost`, qui est le téléphone lui-même. Mettez `VITE_API_URL=http://<IP-du-PC>:8080` dans `frontend/.env.local`, redémarrez le front, et ouvrez le port 8080 et 5173 dans le pare-feu Windows.
- **Redirection vers la connexion** : le jeton a expiré, reconnectez-vous.
