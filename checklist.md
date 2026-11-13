# Checklist du projet buy-01

## 0. Base

- [x] Repo : `user-service`, `product-service`, `media-service`, `api-gateway`, `front-end`, `docker-compose.yml`
- [x] `.gitignore` racine (secrets, `node_modules`, `target`, fichiers uploadés)
- [x] `docker-compose.yml` : MongoDB, Kafka (mode KRaft)
- [x] Ports : gateway 8080, user 8081, product 8082, media 8083
- [x] Une base Mongo par service
- [x] Config externalisée (secret JWT, URI Mongo, Kafka) via variables d'environnement, jamais en dur dans Git

## 1. user-service

- [x] Modèle `User` : id, name, email (unique), password, role (enum client/seller), avatar
- [x] DTO d'inscription (rôle accepté : client ou seller uniquement, jamais admin)
- [x] DTO de réponse sans mot de passe
- [x] Hachage BCrypt
- [x] Inscription, login (JWT avec `sub` = userId et `role`), lecture/modification/suppression du profil
- [x] Unicité de l'email, y compris lors d'une modification
- [x] Même erreur pour email inconnu et mot de passe faux
- [x] Avatar : upload réservé aux sellers
- [x] Filtre JWT et configuration de sécurité
- [x] Gestion d'erreurs globale (`@ControllerAdvice`)
- [x] Kafka : publier `user.deleted`
- [ ] Stockage dans un volume Docker

## 2. product-service

- [x] Modèle `Product` : id, name, description, price, quantity, userId
- [x] Validation : nom, prix > 0, quantité ≥ 0
- [x] Création/modification/suppression réservées aux sellers
- [x] Seul le seller propriétaire peut modifier/supprimer (pas d'exception admin) => @PreAuthorize("hasRole('SELLER')")
- [x] `userId` pris dans le JWT, jamais dans le body
- [x] Le PUT ne peut pas changer le propriétaire
- [x] Lecture : liste publique, détail public
- [x] Endpoint interne pour que media-service vérifie le propriétaire
- [x] Kafka : consommer `user.deleted`, publier `product.deleted`
- [x] Erreurs : client qui crée un produit (403), seller qui touche le produit d'un autre (403)

## 3. media-service

- [x] Modèle `Media` : id, imagePath, productId
- [x] Upload limité à 2 Mo (config Spring + vérification)
- [x] Contrôle du vrai type d'image (contenu du fichier, pas seulement l'extension ou le Content-Type)
- [x] Renommage des fichiers (UUID), protection contre le path traversal
- [ ] Stockage dans un volume Docker
- [x] Vérification du propriétaire via product-service
- [x] Endpoints : upload, lister par `productId`, servir l'image, supprimer
- [x] Messages d'erreur clairs : mauvais type, fichier trop gros
- [x] Kafka : consommer `product.deleted`

## 4. api-gateway

- [x] Routes vers les 3 services
- [x] Validation JWT
- [x] Routes publiques : login, inscription, liste/détail produits, images
- [x] CORS, rate limiting sur le login
- [ ] HTTPS : certificat (auto-signé en dev, Let's Encrypt en prod)
- [ ] Les services ne sont pas exposés directement (réseau Docker interne)

## 5. Sécurité transverse

- [x] Secret JWT partagé via variable d'environnement
- [x] Revalidation du JWT dans chaque service
- [ ] Aucun mot de passe ni donnée sensible dans les réponses ou les logs
- [ ] Validation côté serveur de toutes les entrées
- [ ] Protection contre l'injection NoSQL

## 6. Front Angular

- [ ] `ng new`, structure en modules : auth, products, seller, media
- [ ] Pages sign-in et sign-up (choix client/seller, avatar pour les sellers)
- [ ] Mise à jour du profil et de l'avatar
- [ ] Liste publique des produits (sans filtre ni recherche)
- [ ] Dashboard seller : créer/modifier/supprimer ses produits
- [ ] Vue de gestion des médias : upload, suppression, contrôle de taille/type côté client
- [ ] Intercepteur HTTP (JWT, gestion 401/403)
- [ ] Guards par rôle
- [ ] Validation de tous les formulaires, messages d'erreur visibles
- [ ] Stockage du token (attention XSS)

## 7. Tests

- [x] Rôles : client refusé, seller autorisé, seller non propriétaire refusé
- [x] Upload : fichier > 2 Mo, faux type, fausse extension, fichier valide
- [x] Authentification : inscription, login valide/invalide, token expiré/invalide
- [x] Intégrité : cascade de suppression via Kafka, cohérence produit/médias
- [ ] Tests unitaires (services) et d'intégration (contrôleurs, Testcontainers pour Mongo/Kafka)
- [ ] Tests Angular (composants, guards, intercepteur)

## 8. Finalisation

- [ ] Dockerfile par service + compose complet
- [ ] README : lancement, architecture, variables d'environnement
- [ ] Vérification point par point des instructions
- [ ] Suppression des `System.out`, des TODO et des secrets

## Ordre conseillé

1. Base et Docker Compose
2. user-service (+ tests)
3. product-service (+ tests)
4. media-service (+ tests)
5. Gateway
6. Kafka
7. Angular
8. HTTPS et finalisation
