# Cozy Shop

<div align="center">

**Une boutique en ligne de créations, avec catalogue public et espace vendeur.**

</div>

## Aperçu

Cozy Shop est une application web de boutique en ligne composée d'un front Angular et d'un back-end en microservices Spring Boot : une passerelle API (Spring Cloud Gateway), un service utilisateurs, un service produits et un service médias. Les visiteurs parcourent le catalogue sans compte ; les vendeurs inscrits publient leurs produits et leurs images.
C'est un projet d'études en groupe développé dans le cadre de la formation à Zone01, visant à découvrir l'architecture en microservices, l'authentification par JWT et la communication entre services avec Kafka.

## Fonctionnalités

- **Catalogue public** : la page d'accueil liste les produits avec image, aperçu de la description, prix et vendeur, sans connexion.
- **Page produit** : détail d'un produit, galerie d'images avec navigation précédent/suivant, stock restant, prix unitaire et lien vers le profil du vendeur. Le vendeur d'un produit peut le modifier depuis cette page.
- **Inscription** : création de compte en tant que Client ou Vendeur (le type de compte n'est pas modifiable ensuite).
- **Connexion** : authentification par email et mot de passe, session portée par un jeton JWT (durée de 60 minutes par défaut).
- **Limitation des tentatives de connexion** : la passerelle limite le nombre de requêtes sur `/auth/login` par adresse IP (5 par minute dans la configuration fournie).
- **Profil public** : nom et type de compte (Client ou Vendeur) ; pour un vendeur, avatar et liste de ses produits en vente.
- **Gestion de son compte** : modification du nom et de l'email, suppression du compte.
- **Avatar (vendeurs)** : envoi et suppression d'un avatar (JPG, PNG ou GIF, 2 Mo maximum).
- **Gestion des produits (vendeurs)** : création, modification et suppression de produits, et envoi/suppression d'images de produit (5 images maximum par produit).
- **Nettoyage automatique** : la suppression d'un compte supprime ses produits, et la suppression d'un produit supprime ses images (événements Kafka `user.deleted` et `product.deleted`).

## Technologies utilisées

[![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular_21-DD0031?style=for-the-badge&logo=angular&logoColor=white)](https://angular.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)

## Utilisation

### Prérequis

- **JDK** 17 ou plus. Téléchargement : [adoptium.net](https://adoptium.net/).
- **Node.js** et npm, dans une version compatible avec Angular 21. Téléchargement : [nodejs.org](https://nodejs.org/).
- **Docker** et Docker Compose, qui lancent MongoDB et Kafka. Téléchargement : [docker.com](https://www.docker.com/).

Maven n'est pas à installer : chaque service fournit son propre wrapper (`mvnw`).

### Installation

1.  **Cloner le repo**

    ```bash
    git clone https://github.com/JadeJLC/Cozy-Shop.git
    cd Cozy-Shop
    ```

2.  **Créer le fichier `.env`**

    À la racine du projet, copiez le modèle fourni :

    ```bash
    cp .env.example .env
    ```

    Puis remplacez le secret JWT par une valeur de 32 caractères minimum. Il est partagé par les quatre services :

    ```env
    JWT_SECRET=change-me-32-characters-minimum
    JWT_EXPIRATION_MINUTES=60
    ```

    `JWT_EXPIRATION_MINUTES` est la durée de validité du jeton de connexion, en minutes. Les autres paramètres (adresse de MongoDB, dossiers d'envoi des images, URL des services) ont des valeurs par défaut dans les fichiers `application.properties` de chaque service.

3.  **Démarrer MongoDB et Kafka**

    ```bash
    docker compose up -d
    ```

4.  **Lancer les quatre services Spring Boot**

    Dans un terminal par service, depuis le dossier du service (`api-gateway`, `user-service`, `product-service`, `media-service`) :

    ```bash
    ./mvnw spring-boot:run
    ```

    (`mvnw.cmd spring-boot:run` sous Windows.)

5.  **Lancer le front Angular**

    Depuis le dossier `front-end` :

    ```bash
    npm install
    npm start
    ```

    `npm start` ne lance que le front, pas le back-end.

6.  **Accéder à l'application**

    Ouvrez votre navigateur et accédez à :

    ```
    http://localhost:4200
    ```

| Composant                  | Port  |
| -------------------------- | ----- |
| Front Angular              | 4200  |
| Passerelle (`api-gateway`) | 8080  |
| `user-service`             | 8081  |
| `product-service`          | 8082  |
| `media-service`            | 8083  |
| MongoDB                    | 27017 |
| Kafka                      | 9092  |

Le front appelle la passerelle sur `http://localhost:8080`, et celle-ci n'autorise les requêtes cross-origin que depuis `http://localhost:4200`.

### **Utilisation du site**

- **Visiteur** : parcourir le catalogue et consulter les pages produit et les profils publics.
- **Client** : s'inscrire ou se connecter, puis gérer son profil via « Voir mon profil ».
- **Vendeur** : s'inscrire avec le rôle vendeur (bouton « Créez un compte vendeur » de l'accueil ou menu déroulant du formulaire d'inscription), ajouter un avatar depuis son profil, puis gérer ses produits via « Gérer mes produits ».

### **Routes de l'API**

Toutes les requêtes passent par la passerelle, qui les redirige selon le chemin : `/auth/**` et `/users/**` vers le service utilisateurs, `/products/**` vers le service produits, `/media/**` vers le service médias. Les routes protégées demandent un en-tête `Authorization: Bearer <token>`.

| Méthode | Route                     | Accès                | Description                                      |
| ------- | ------------------------- | -------------------- | ------------------------------------------------ |
| POST    | `/auth/register`          | Public               | Inscription                                      |
| POST    | `/auth/login`             | Public               | Connexion, renvoie un jeton JWT                  |
| GET     | `/users/me`               | Connecté             | Données complètes de son compte                  |
| PUT     | `/users/me`               | Connecté             | Modifier nom et email                            |
| DELETE  | `/users/me`               | Connecté             | Supprimer son compte                             |
| POST    | `/users/me/avatar`        | Vendeur              | Envoyer un avatar (`file`, multipart)            |
| DELETE  | `/users/me/avatar`        | Vendeur              | Supprimer son avatar                             |
| GET     | `/users/public?ids=a,b,c` | Public               | Infos publiques de 1 à 50 utilisateurs           |
| GET     | `/users/{id}/avatar`      | Public               | Image d'avatar                                   |
| GET     | `/products`               | Public               | Liste des produits (filtre optionnel `?userId=`) |
| GET     | `/products/{id}`          | Public               | Détail d'un produit                              |
| POST    | `/products`               | Vendeur              | Créer un produit                                 |
| PUT     | `/products/{id}`          | Vendeur propriétaire | Modifier un produit                              |
| DELETE  | `/products/{id}`          | Vendeur propriétaire | Supprimer un produit                             |
| GET     | `/media/product/{id}`     | Public               | Images d'un produit                              |
| GET     | `/media/{id}/file`        | Public               | Fichier image                                    |
| POST    | `/media/product/{id}`     | Vendeur propriétaire | Ajouter une image (`file`, multipart)            |
| DELETE  | `/media/{id}`             | Vendeur propriétaire | Supprimer une image                              |

## Structure du projet

```
project-root/
├── api-gateway/       # Passerelle API (port 8080) : routage, CORS, limitation de débit, lecture du JWT
├── user-service/      # Utilisateurs, authentification et avatars (port 8081)
├── product-service/   # Produits (port 8082)
├── media-service/     # Images des produits (port 8083)
├── front-end/         # Application Angular
│   └── src/app/
│       ├── account/   # Profil et gestion des produits du vendeur
│       ├── auth/      # Connexion, inscription, intercepteur JWT
│       ├── products/  # Accueil, page produit, carrousel d'images, édition de produit
│       └── services/  # Appels à l'API
├── docker-compose.yml # MongoDB et Kafka
├── .env.example       # Modèle du fichier .env
├── controls.md        # Liste de contrôles du projet
└── README.md          # Ce fichier
```

Chaque service Spring Boot suit la même organisation dans `src/main/java` : `controller`, `dto`, `exception`, `model`, `repository`, `security` et `service` (la passerelle ne contient que `security`).

## Development

### Architecture

- **Passerelle** : une passerelle (Spring Cloud Gateway Server MVC) applique CORS, limitation de débit et lecture du JWT devant trois services : utilisateurs, produits, médias.
- **Authentification** : le service utilisateurs génère le JWT à la connexion ; chaque service revérifie le jeton avec le secret partagé `JWT_SECRET`. Les types de compte sont nommés `CLIENT` et `SELLER` côté back-end (affichés Client et Vendeur sur le site) et transmis comme autorités Spring. Le jeton est conservé dans le `localStorage` du navigateur et le front le décode uniquement pour l'affichage : les droits sont décidés par le serveur.
- **Stockage** : MongoDB pour les utilisateurs, produits et métadonnées de médias (une base par service) ; les fichiers images et avatars sont écrits sur disque (dossiers `uploads`) avec un nom de fichier UUID. Le format est vérifié à l'envoi (JPEG, PNG ou GIF).
- **Communication entre services** : événements Kafka pour les suppressions en cascade, appel HTTP du service médias vers le service produits pour vérifier le propriétaire d'un produit.
- **Front** : composants Angular standalone, signaux et formulaires réactifs.

### Tests

Les tests unitaires ne sont pas encore branchés : ils sont en cours d'écriture par l'autre membre de l'équipe. Vitest est configuré côté front (`npm test`) et les dépendances de test Spring Boot sont présentes.

## Apprentissages clés

Ce projet permet de développer des compétences dans :

- La conception d'une architecture en microservices avec Spring Boot et Spring Cloud Gateway
- L'authentification stateless par JWT et la gestion des rôles avec Spring Security
- La communication asynchrone entre services avec Kafka
- La limitation de débit (Bucket4j) et la validation des fichiers envoyés
- Le développement d'un front Angular (signaux, formulaires réactifs, gardes de routes, intercepteurs)
- La conteneurisation des dépendances (MongoDB, Kafka) avec Docker Compose

## Autres informations

- Ce projet est un projet de groupe développé dans le cadre de ma formation à Zone01.
- L'achat de produits n'existe pas encore : le bouton « Acheter le produit » de la page produit n'a pas d'action et il n'y a pas de panier.
- Les fichiers `.env` et les dossiers `uploads` ne sont pas versionnés.

## Améliorations futures

- [ ] Achat de produits et panier
- [ ] Rendre configurables par environnement l'adresse de l'API côté front, les origines CORS, l'adresse de Kafka et l'URL du service produits côté médias (aujourd'hui écrites en dur)
- [x] Brancher les tests unitaires et d'intégration

<div align="center">

Par [JadeJLC](https://github.com/JadeJLC) et [Nathan Paccoud](https://github.com/NathPacc)

</div>
