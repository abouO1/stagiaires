# API de gestion des stagiaires

## 1. Présentation du projet

Ce projet consiste à développer une API REST de gestion des stagiaires avec Spring Boot.

L'API permet de gérer les stagiaires, les formations et les évaluations, tout en assurant la sécurisation des opérations grâce à une authentification JWT et à une gestion des rôles.

## 2. Fonctionnalités principales

- Gestion des stagiaires : création, consultation, modification, désactivation et suppression.
- Gestion des formations.
- Gestion des évaluations des stagiaires.
- Calcul automatique de la moyenne des stagiaires.
- Recherche et pagination des stagiaires.
- Validation des données reçues.
- Gestion centralisée des erreurs.
- Authentification par JWT.
- Gestion des rôles et des autorisations.
- Documentation interactive de l'API avec Swagger.

## 3. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage de programmation |
| Spring Boot 4.1.2 | Framework principal |
| Spring Web MVC | Développement de l'API REST |
| Spring Data JPA | Accès aux données |
| Hibernate | Mapping objet-relationnel |
| PostgreSQL | Base de données principale |
| H2 | Base de données de test |
| Spring Security | Sécurisation de l'API |
| JWT | Authentification |
| Maven | Gestion des dépendances et compilation |
| Springdoc OpenAPI | Documentation de l'API |
| JUnit et Mockito | Tests automatisés |

## 4. Prérequis

Avant de démarrer le projet, il faut disposer de :

- Java Development Kit (JDK) 25.
- PostgreSQL.
- Git.
- Un terminal ou un environnement de développement compatible Java.
- Bruno ou un outil équivalent pour tester les endpoints.

## 5. Structure des environnements

Le projet utilise trois environnements :

| Profil | Base de données | Description |
|---|---|---|
| local | stagiaires_local | Développement local |
| dev | stagiaires_dev | Environnement de développement |
| prod | Configurée par DB_URL | Environnement de production |
| test | H2 en mémoire | Exécution des tests |

Le profil `local` est activé par défaut.

Les configurations sont définies dans les fichiers `application.properties`, `application-local.properties`, `application-dev.properties` et `application-prod.properties`.

## 6. Configuration

### 6.1. Bases de données

Créer les bases de données PostgreSQL correspondant aux environnements :

- `stagiaires_local`
- `stagiaires_dev`
- `stagiaires_prod`

Configurer les variables d'environnement nécessaires à la connexion à la base de données.

### 6.2. Variables d'environnement

Le projet utilise notamment les variables suivantes :

| Variable | Description |
|---|---|
| DB_URL | URL JDBC de la base de données de production |
| DB_USERNAME | Nom d'utilisateur PostgreSQL |
| DB_PASSWORD | Mot de passe PostgreSQL |
| ADMIN_USERNAME | Nom d'utilisateur du compte administrateur initial |
| ADMIN_PASSWORD | Mot de passe initial du compte administrateur |
| JWT_SECRET | Clé secrète Base64 utilisée pour signer les JWT |

La variable `JWT_SECRET` doit contenir une clé Base64 suffisamment longue (au moins 32 octets après décodage).

Les fichiers `.env.local`, `.env.dev` et `.env.prod` peuvent être utilisés pour conserver les variables propres à chaque environnement.

**Important :** ces fichiers ne doivent jamais être ajoutés au dépôt Git. Ne jamais publier de mot de passe ou de clé secrète.

### 6.3. Lancement avec un profil

Après avoir chargé les variables d'environnement correspondant au profil souhaité, lancer l'application avec :

```bash
./mvnw spring-boot:run
```

Pour sélectionner explicitement un profil :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Remplacer `local` par `dev` ou `prod` selon l'environnement souhaité.

## 7. Lancement de l'application

Cloner le dépôt :

```bash
git clone https://github.com/abouO1/stagiaires.git
```

Accéder au projet :

```bash
cd stagiaires
```

Compiler le projet :

```bash
./mvnw clean package
```

Démarrer l'application :

```bash
./mvnw spring-boot:run
```

Par défaut, l'application utilise le profil `local`.

## 8. Documentation de l'API

Lorsque la documentation est activée, elle est accessible aux adresses suivantes :

- Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON : `http://localhost:8080/v3/api-docs`

La documentation est désactivée en production.

## 9. Principaux endpoints

### 9.1. Authentification

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/connexion` | Authentification et obtention d'un JWT |

Exemple de corps JSON pour la connexion :

```json
{
  "username": "votre_identifiant",
  "password": "votre_mot_de_passe"
}
```

### 9.2. Stagiaires

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/stagiaires` | Liste paginée des stagiaires |
| GET | `/api/stagiaires/{id}` | Consulter un stagiaire |
| POST | `/api/stagiaires` | Créer un stagiaire |
| PUT | `/api/stagiaires/{id}` | Modifier un stagiaire |
| PATCH | `/api/stagiaires/{id}/desactiver` | Désactiver un stagiaire |
| DELETE | `/api/stagiaires/{id}` | Supprimer un stagiaire |
| GET | `/api/stagiaires/{id}/moyenne` | Consulter sa moyenne |

La liste des stagiaires accepte les paramètres suivants :

| Paramètre | Description | Valeur par défaut |
|---|---|---|
| `recherche` | Recherche par nom | Aucune |
| `actif` | Filtre selon l'état du stagiaire | `true` |
| `page` | Numéro de la page | `0` |
| `size` | Nombre d'éléments par page | `20` |
| `sort` | Critère de tri | Aucun |

Exemple :

```http
GET /api/stagiaires?recherche=OUATTARA&actif=true&page=0&size=10
```

### 9.3. Formations

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/formations` | Lister les formations |
| GET | `/api/formations/{id}/stagiaires` | Lister les stagiaires d'une formation |

### 9.4. Évaluations

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/evaluations` | Enregistrer une évaluation |

Exemple de corps JSON pour créer une évaluation :

```json
{
  "matiere": "Développement Java",
  "note": 16.5,
  "stagiaireId": 1
}
```

Contraintes de validation :

- `matiere` est obligatoire.
- `note` est obligatoire et doit être comprise entre 0 et 20.
- `stagiaireId` est obligatoire et doit correspondre à un stagiaire existant.

## 10. Sécurité et autorisations

L'API utilise Spring Security et l'authentification JWT.

Après connexion, le client doit transmettre le jeton dans l'en-tête HTTP :

```http
Authorization: Bearer <token>
```

Les opérations d'écriture (POST, PUT, PATCH et DELETE) sont réservées au rôle `ADMIN`.

Les autres requêtes nécessitent une authentification, à l'exception de la route de connexion et des routes de documentation lorsque celle-ci est activée.

## 11. Tests automatisés

Les tests sont exécutés avec Maven :

```bash
./mvnw test
```

Pour nettoyer le projet et exécuter l'ensemble des tests :

```bash
./mvnw clean test
```

Les tests couvrent notamment :

- Les services métier.
- Les repositories.
- Les contrôleurs REST.
- La validation des données.
- Les cas d'erreur.
- Les autorisations et la sécurité.
- Le fonctionnement intégré de l'application.
- La gestion des exceptions inattendues.

**Dernière exécution validée :**

- 31 tests exécutés.
- 0 échec.
- 0 erreur.
- 0 test ignoré.
- BUILD SUCCESS.

## 12. Gestion des erreurs HTTP

L'API utilise le format `ProblemDetail` pour structurer les réponses d'erreur.

Les erreurs sont centralisées dans `GlobalExceptionHandler`.

| Code | Signification |
|---|---|
| 200 | Requête exécutée avec succès |
| 201 | Ressource créée |
| 204 | Requête exécutée sans contenu retourné |
| 400 | Requête invalide ou erreur de validation |
| 401 | Authentification requise ou invalide |
| 403 | Accès interdit |
| 404 | Ressource introuvable |
| 409 | Conflit, notamment en cas d'adresse e-mail déjà utilisée |
| 500 | Erreur interne inattendue du serveur |

En cas d'erreur 500, l'API retourne un message générique afin de ne pas exposer les détails techniques internes au client.

Les réponses d'erreur contiennent notamment le statut HTTP, le titre, le détail, l'URI de la requête et un horodatage.

## 13. Dépôt du projet

Dépôt GitHub :

[https://github.com/abouO1/stagiaires](https://github.com/abouO1/stagiaires)