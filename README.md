# API de gestion des stagiaires

## 1. Présentation du projet

Ce projet consiste à développer une API REST de gestion des stagiaires avec Spring Boot.

L'API permet de gérer les stagiaires, les formations, les évaluations et les utilisateurs. Elle intègre également un système d'authentification basé sur JWT et une gestion des rôles afin de sécuriser les différentes opérations.

Le projet est organisé autour d'une architecture REST et utilise PostgreSQL pour la persistance des données.

## 2. Fonctionnalités principales

- **Gestion des stagiaires :** création, consultation, recherche, modification, désactivation et suppression.
- **Gestion des formations :** création, consultation, modification et suppression.
- **Gestion des évaluations :** enregistrement, consultation, modification et suppression.
- **Gestion des utilisateurs :** création, consultation, modification et suppression des comptes.
- **Calcul des moyennes :** calcul et actualisation automatique de la moyenne des stagiaires à partir de leurs évaluations.
- **Recherche :** recherche des stagiaires par nom, prénom ou adresse email.
- **Pagination et tri :** affichage paginé des stagiaires.
- **Validation des données :** contrôle des données reçues par l'API.
- **Gestion centralisée des erreurs :** réponses structurées au format ProblemDetail.
- **Authentification JWT :** sécurisation des accès à l'API.
- **Gestion des rôles :** distinction entre les administrateurs et les formateurs.
- **Documentation interactive :** présentation des endpoints avec Swagger UI.
- **Tests automatisés :** vérification du fonctionnement de l'application avec JUnit et Mockito.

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
| JWT | Authentification et gestion des jetons |
| Maven | Gestion des dépendances et compilation |
| Springdoc OpenAPI | Documentation de l'API |
| JUnit et Mockito | Tests automatisés |
| Bruno | Tests manuels des endpoints REST |

## 4. Prérequis

Avant de démarrer le projet, il faut disposer de :

- Java Development Kit (JDK) 25.
- PostgreSQL.
- Maven.
- Git.
- Un terminal ou un environnement de développement compatible Java.
- Bruno ou un outil équivalent pour tester les endpoints.

## 5. Structure des environnements

Le projet utilise plusieurs environnements :

| Profil | Base de données | Description |
|---|---|---|
| local | `stagiaires_local` | Développement local |
| dev | `stagiaires_dev` | Environnement de développement |
| prod | Configurée par `DB_URL` | Environnement de production |
| test | H2 en mémoire | Exécution des tests |

Le profil `local` est activé par défaut.

Les configurations sont définies dans les fichiers :

- `application.properties`
- `application-local.properties`
- `application-dev.properties`
- `application-prod.properties`

## 6. Configuration

### 6.1. Bases de données

Créer les bases de données PostgreSQL correspondant aux environnements :

- `stagiaires_local`
- `stagiaires_dev`
- `stagiaires_prod`

Configurer les paramètres de connexion PostgreSQL pour chaque environnement.

### 6.2. Variables d'environnement

Le projet utilise notamment les variables suivantes :

| Variable | Description |
|---|---|
| `DB_URL` | URL JDBC de la base de données de production |
| `DB_USERNAME` | Nom d'utilisateur PostgreSQL |
| `DB_PASSWORD` | Mot de passe PostgreSQL |
| `ADMIN_USERNAME` | Nom d'utilisateur du compte administrateur initial |
| `ADMIN_PASSWORD` | Mot de passe initial du compte administrateur |
| `JWT_SECRET` | Clé secrète Base64 utilisée pour signer les JWT |

La variable `JWT_SECRET` doit contenir une clé Base64 suffisamment longue, correspondant à au moins 32 octets après décodage.

Les fichiers `.env.local`, `.env.dev` et `.env.prod` peuvent être utilisés pour conserver les variables propres à chaque environnement, conformément à la configuration du projet.

**Important :** ces fichiers ne doivent jamais être ajoutés au dépôt Git. Ne jamais publier de mot de passe ou de clé secrète.

### 6.3. Lancement avec un profil

Après avoir chargé les variables d'environnement correspondant au profil souhaité, lancer l'application avec :

```bash
mvn spring-boot:run
```

Pour sélectionner explicitement un profil :

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Remplacer `local` par `dev` ou `prod` selon l'environnement souhaité.

## 7. Lancement de l'application

### 7.1. Cloner le dépôt

```bash
git clone https://github.com/abouO1/stagiaires.git
```

### 7.2. Accéder au projet

```bash
cd stagiaires
```

### 7.3. Compiler le projet

```bash
mvn clean package
```

### 7.4. Démarrer l'application

```bash
mvn spring-boot:run
```

Par défaut, l'application utilise le profil `local`.

L'API est accessible à l'adresse :

`http://localhost:8080`

## 8. Documentation de l'API

La documentation interactive est générée avec Springdoc OpenAPI.

Lorsque la documentation est activée, elle est accessible aux adresses suivantes :

- **Swagger UI :** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON :** http://localhost:8080/v3/api-docs

La documentation est désactivée en production.

Les endpoints sont regroupés en cinq catégories :

1. Gestion des stagiaires.
2. Gestion des formations.
3. Gestion des évaluations.
4. Gestion des utilisateurs.
5. Authentification.

Chaque opération dispose d'un résumé et d'une description permettant de comprendre son rôle et son utilisation.

## 9. Principaux endpoints

Toutes les routes présentées ci-dessous sont préfixées par `http://localhost:8080`.

### 9.1. Authentification

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/connexion` | Authentifier un utilisateur et obtenir un JWT |

Exemple de corps JSON :

```json
{
  "username": "votre_identifiant",
  "password": "votre_mot_de_passe"
}
```

Après une authentification réussie, l'API retourne un jeton JWT.

### 9.2. Gestion des stagiaires

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/stagiaires` | Lister les stagiaires avec pagination, recherche et filtrage |
| GET | `/api/stagiaires/{id}` | Consulter un stagiaire |
| POST | `/api/stagiaires` | Créer un stagiaire |
| PUT | `/api/stagiaires/{id}` | Modifier un stagiaire |
| PATCH | `/api/stagiaires/{id}/desactiver` | Désactiver un stagiaire |
| DELETE | `/api/stagiaires/{id}` | Supprimer un stagiaire |
| GET | `/api/stagiaires/{id}/moyenne` | Calculer et consulter la moyenne d'un stagiaire |

**Paramètres de recherche et de pagination :**

| Paramètre | Description | Valeur par défaut |
|---|---|---|
| `recherche` | Recherche par nom, prénom ou email | Aucune |
| `actif` | Filtre selon l'état du stagiaire | `true` |
| `page` | Numéro de la page | `0` |
| `size` | Nombre d'éléments par page | `20` |
| `sort` | Critère et sens du tri | Selon la configuration |

Exemple :

```http
GET /api/stagiaires?recherche=OUATTARA&actif=true&page=0&size=10
```

Exemple de réponse pour le calcul de la moyenne :

```json
{
  "nom": "KOUADIO",
  "prenom": "Paul",
  "email": "paul.kouadio@example.com",
  "moyenne": 15.0
}
```

### 9.3. Gestion des formations

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/formations` | Créer une formation |
| GET | `/api/formations` | Lister toutes les formations |
| GET | `/api/formations/{id}` | Consulter une formation |
| PUT | `/api/formations/{id}` | Modifier une formation |
| PATCH | `/api/formations/{id}` | Modifier partiellement une formation |
| DELETE | `/api/formations/{id}` | Supprimer une formation |
| GET | `/api/formations/{id}/stagiaires` | Lister les stagiaires inscrits à une formation |

La liste des stagiaires d'une formation est paginée.

**Règle de gestion :** la suppression d'une formation est refusée lorsqu'elle possède encore des stagiaires associés.

### 9.4. Gestion des évaluations

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/evaluations` | Enregistrer une évaluation |
| GET | `/api/evaluations` | Lister toutes les évaluations |
| GET | `/api/evaluations/{id}` | Consulter une évaluation |
| PUT | `/api/evaluations/{id}` | Modifier une évaluation |
| PATCH | `/api/evaluations/{id}` | Modifier partiellement une évaluation |
| DELETE | `/api/evaluations/{id}` | Supprimer une évaluation |

Exemple de corps JSON pour créer une évaluation :

```json
{
  "matiere": "Développement Java",
  "note": 16.5,
  "stagiaireId": 1
}
```

**Contraintes de validation :**

- `matiere` est obligatoire.
- `note` est obligatoire et doit être comprise entre 0 et 20.
- `stagiaireId` est obligatoire et doit correspondre à un stagiaire existant.

La moyenne du stagiaire concerné est actualisée après la création, la modification ou la suppression d'une évaluation.

### 9.5. Gestion des utilisateurs

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/api/utilisateurs` | Créer un utilisateur |
| GET | `/api/utilisateurs` | Lister tous les utilisateurs |
| GET | `/api/utilisateurs/{id}` | Consulter un utilisateur |
| PUT | `/api/utilisateurs/{id}` | Modifier un utilisateur |
| PATCH | `/api/utilisateurs/{id}` | Modifier partiellement un utilisateur |
| DELETE | `/api/utilisateurs/{id}` | Supprimer un utilisateur |

Deux rôles sont disponibles :

- `ADMIN` : administrateur disposant des autorisations d'écriture.
- `FORMATEUR` : utilisateur disposant des autorisations de consultation.

**Règle de sécurité :** la suppression ou la rétrogradation du dernier administrateur est refusée afin de garantir la présence d'au moins un compte administrateur.

Les mots de passe sont stockés sous forme hachée et ne sont pas exposés dans les réponses de l'API.

## 10. Sécurité et autorisations

L'API utilise Spring Security et l'authentification JWT.

Après connexion, le client doit transmettre le jeton dans l'en-tête HTTP de chaque requête protégée :

```http
Authorization: Bearer <token>
```

Les autorisations sont organisées comme suit :

| Opération | ADMIN | FORMATEUR |
|---|---|---|
| GET | Autorisé | Autorisé |
| POST | Autorisé | Interdit |
| PUT | Autorisé | Interdit |
| PATCH | Autorisé | Interdit |
| DELETE | Autorisé | Interdit |

Les requêtes nécessitent une authentification, à l'exception de la route de connexion et des routes de documentation lorsque celle-ci est activée.

## 11. Tests automatisés

Les tests sont exécutés avec Maven.

Exécuter les tests :

```bash
mvn test
```

Nettoyer le projet et exécuter l'ensemble des tests :

```bash
mvn clean test
```

Pour effectuer une vérification complète du projet :

```bash
mvn -Dhttps.protocols=TLSv1.2 clean verify
```

Les tests couvrent notamment :

- Les services métier.
- Les repositories.
- Les contrôleurs REST.
- La validation des données.
- Les cas d'erreur.
- Les autorisations et la sécurité.
- Le fonctionnement intégré de l'application.
- La gestion des exceptions.

**Dernière exécution validée :**

- 38 tests exécutés.
- 0 échec.
- 0 erreur.
- BUILD SUCCESS.

Les tests automatisés sont complétés par des tests manuels des endpoints avec Bruno.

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
| 409 | Conflit, notamment en cas de ressource déjà existante ou de règle métier non respectée |
| 500 | Erreur interne inattendue du serveur |

En cas d'erreur 500, l'API retourne un message générique afin de ne pas exposer les détails techniques internes au client.

Les réponses d'erreur contiennent notamment le statut HTTP, le titre, le détail, l'URI de la requête et un horodatage. Certaines erreurs de validation fournissent également la liste des champs concernés et leurs messages respectifs.

## 13. Dépôt du projet

Dépôt GitHub :

https://github.com/abouO1/stagiaires
