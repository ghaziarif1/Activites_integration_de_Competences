# Projet Étudiants - Architecture Microservices

Ce projet contient une architecture microservices complète avec Spring Boot, Eureka, API Gateway, Next.js frontend et application mobile Flutter.

## Structure du projet

- `api-spring-boot/` : Service étudiant Spring Boot (port 8081)
- `grading-service/` : Service de notation Spring Boot (port 8082)
- `api-gateway/` : API Gateway Spring Cloud (port 8080)
- `eureka-server/` : Service Discovery Eureka (port 8761)
- `frontend/` : Application Next.js 14 avec TypeScript (port 3000)
- `auth-service/` : Microservice d'authentification Express + MongoDB + JWT (port 3001)
- `mobile-app/` : Application mobile Flutter
- `docker-compose.yml` : Orchestration Docker complète
- `k8s/` : Manifests Kubernetes

## Architecture Microservices (Partie 3)

### Services

- **Eureka Server** : Découverte automatique des services
- **API Gateway** : Point d'entrée unique avec routage intelligent
- **Étudiant Service** : Gestion des étudiants et départements
- **Grading Service** : Gestion des notes avec communication inter-services
- **Frontend** : Interface utilisateur moderne
- **Base de données** : PostgreSQL + Redis pour le cache

### Lancement avec Docker Compose

```bash
docker compose up --build
```

### Accès aux services

- **API Gateway** : `http://localhost:8080`
- **Eureka Dashboard** : `http://localhost:8761`
- **Frontend** : `http://localhost:3000`
- **Étudiant Service** : `http://localhost:8081`
- **Grading Service** : `http://localhost:8082`

## Partie 1 : API REST Spring Boot Monolithique

### Fonctionnalités

- Entité `Etudiant` : `id`, `cin`, `nom`, `dateNaissance`
- CRUD complet avec validation
- Base de données H2 en mémoire
- Cache Redis
- Tests unitaires et d'intégration
- Documentation Swagger/OpenAPI

## Partie 2 : Migration vers Microservices

### Changements architecturaux

- Séparation en services indépendants
- Communication REST entre services
- Base de données PostgreSQL persistante
- Configuration par profils Spring
- Tests maintenus et adaptés

## Partie 3 : Architecture Complète

### Nouvelles fonctionnalités

- **Service Discovery** : Eureka pour enregistrement automatique
- **API Gateway** : Routage centralisé et load balancing
- **Frontend moderne** : Next.js 14 avec TypeScript et Tailwind CSS
- **Communication inter-services** : REST API entre microservices
- **Infrastructure complète** : PostgreSQL, Redis, Docker, Kubernetes

### Endpoints principaux

- `GET /etudiants` : Liste des étudiants
- `GET /departements` : Liste des départements
- `POST /etudiants` : Créer un étudiant
- `PUT /etudiants/{id}` : Mettre à jour un étudiant
- `DELETE /etudiants/{id}` : Supprimer un étudiant

## Application Mobile Flutter

### Configuration

1. Installer les dépendances :
```bash
cd mobile-app
flutter pub get
```

2. Lancer sur émulateur :
```bash
flutter run
```

### URL de l'API

- **Émulateur Android** : `http://10.0.2.2:8080`
- **Appareil réel** : Adresse IP de la machine + `:8080`

## Déploiement Kubernetes

```bash
kubectl apply -f k8s/
```

## Technologies utilisées

- **Backend** : Spring Boot 3, Spring Cloud, JPA/Hibernate
- **Frontend** : Next.js 14, TypeScript, Tailwind CSS
- **Mobile** : Flutter, Dart
- **Base de données** : PostgreSQL, Redis
- **Orchestration** : Docker, Docker Compose, Kubernetes
- **Service Discovery** : Eureka
- **API Gateway** : Spring Cloud Gateway
- **Validation** : annotations `@Valid` sur DTOs
- **Page statique** : interface web simple sur `/` affichant la liste des étudiants

### Tests BDD

- **Cucumber** : scénarios dans `src/test/resources/features/etudiant.feature`
- **Étapes** : implémentées dans `EtudiantSteps.java`
- **Test de la méthode `age()`** : vérification du calcul d'âge

## Intégration continue & traçabilité

Le projet est prêt pour une intégration GitHub Actions qui exécute :

- `mvn -B -ntp verify` dans `api-spring-boot`
- génération de rapports JUnit XML
- publication de rapports de tests GitHub
- upload optionnel des résultats vers Xray via secrets GitHub

Secrets recommandés :

- `XRAY_API_BASE_URL`
- `XRAY_CLIENT_ID`
- `XRAY_CLIENT_SECRET`
- `XRAY_PROJECT_KEY`

> Pour activer Xray, configurez ces secrets dans le dépôt GitHub et adaptez le workflow `.github/workflows/test-and-report.yml` si nécessaire.
>
> Les tests d'intégration Docker sont marqués `docker` et exclus par défaut pour les environnements sans Docker.
> Pour exécuter l'intégralité de la suite sur une machine Docker-ready : `cd api-spring-boot && mvn -B -ntp -Djunit.jupiter.tags.exclude= verify`

### Docker et déploiement

- **Image multi-étapes** : optimisation avec JDK 25
- **Publication Docker Hub** : `ghaziarif1/etudiant-service:1.0`
- **Kubernetes** : manifests dans `k8s/` pour déploiement complet (PostgreSQL, Redis, API)

### Lancement avec Docker Compose (version 2)

```bash
docker compose up --build
```

Accès :
- API : `http://localhost:8085/api/etudiants`
- Swagger : `http://localhost:8085/swagger-ui.html`
- Page web : `http://localhost:8085/`

### Déploiement Kubernetes

1. Appliquer les manifests :

```bash
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/redis-deployment.yaml
kubectl apply -f k8s/etudiant-deployment.yaml
```

2. Vérifier les pods :

```bash
kubectl get pods
```

3. Accéder au service (si LoadBalancer ou port-forward).

### Application mobile Flutter

- Consomme l'API sur `http://10.0.2.2:8085/api/etudiants` (émulateur Android)
- Affiche CIN, nom, date de naissance, âge, email, année d'inscription, département

### Jira Scrum

- Backlog créé avec tâches pour chaque fonctionnalité
- Sprints planifiés pour développement incrémental
- Documentation des user stories et critères d'acceptation
- Requête personnalisée `GET /api/etudiants?annee=2022`
- CRUD complet pour `Etudiant` et `Departement`
- Gestion d'erreur globale via `@RestControllerAdvice`
- Page statique `src/main/resources/static/index.html` affichant la liste des étudiants

### Docker Hub

Image construite localement :

```bash
docker build -t ghaziarif1/etudiant-service:1.0 ./api-spring-boot
```

Pour publier sur Docker Hub :

```bash
docker push ghaziarif1/etudiant-service:1.0
```

### Kubernetes

Manifests disponibles :

- `k8s/etudiant-deployment.yaml`
- `k8s/postgres-deployment.yaml`

Déployer sur K3S ou une autre distribution Kubernetes locale, puis rediriger le traffic vers le service :

```bash
kubectl port-forward svc/etudiant-service 8085:8085
```

Ensuite, accéder à :

```text
http://localhost:8085/api/etudiants
```

## Conventions de Review

### Règles de Review Adoptées

- **Temps de réponse** : Toute Pull Request doit être relue dans les 48 heures ouvrées.
- **Approbation requise** : Au moins une review approuvée est nécessaire avant le merge.
- **Résolution des commentaires** : Tous les commentaires bloquants doivent être résolus avant le merge.
- **Tests obligatoires** : Les tests unitaires et d'intégration doivent passer avant la review.
- **Documentation** : La documentation doit être mise à jour si nécessaire.
- **Convention de commit** : Utiliser des messages de commit descriptifs (ex. "feat: add user authentication").
- **Auto-review** : En solo, effectuer une auto-review en simulant une review externe.
