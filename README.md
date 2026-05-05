# Projet Étudiants

Ce projet contient une API REST Spring Boot 4 et une application mobile Flutter qui consomme l'API.

## Structure du projet

- `api-spring-boot/` : API Spring Boot 4
- `mobile-app/` : application mobile Flutter
- `docker-compose.yml` : orchestration Docker pour PostgreSQL et l'API

## Partie 1 : API REST Spring Boot

### Lancer en local avec Docker

1. Ouvrir un terminal dans le dossier racine du projet.
2. Exécuter :

```bash
docker compose up --build
```

3. Vérifier l'API dans le navigateur ou Postman :

```text
http://localhost:8085/api/etudiants
```

### Contenu de l'API

- Entité `Etudiant` : `id`, `cin`, `nom`, `dateNaissance`
- Endpoint : `GET /api/etudiants`
- Base de données : PostgreSQL
- Données initiales chargées via `src/main/resources/data.sql`

## Partie 2 : Docker

Le fichier `docker-compose.yml` démarre :

- `db` : PostgreSQL
- `api` : API Spring Boot

L'API dépend du service `db` via `depends_on`.

## Partie 3 : Application mobile Flutter

### Lancer l'application Flutter

1. Aller dans le dossier `mobile-app/` :

```bash
cd mobile-app
```

2. Installer les dépendances :

```bash
flutter pub get
```

3. Lancer l'application sur un émulateur Android :

```bash
flutter run
```

> Note : l'URL de l'API est configurée par défaut sur `http://10.0.2.2:8085/api/etudiants` pour un émulateur Android.

### Champs affichés

- CIN
- Nom
- Date de naissance

## Notes

- Si vous utilisez un appareil réel ou un émulateur iOS, adaptez l'URL de l'API dans `mobile-app/lib/main.dart`.
- Si nécessaire, redémarrez Docker Desktop et le service PostgreSQL pour libérer le port 5432.

## Partie 2 : Version 2 et enrichissements

### Branche dédiée

Le projet est maintenant sur la branche `version-2` avec les enrichissements suivants.

### Nouvelle architecture

- **Architecture en couches** : séparation claire entre `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `config`, `exception`
- **DTOs et mapper** : utilisation de MapStruct pour mapper entités ↔ DTOs
- **Logique métier** : centralisée dans les services avec injection de dépendances
- **Cache Redis** : activé pour les endpoints de lecture avec `@Cacheable`
- **Swagger/OpenAPI** : documentation interactive sur `/swagger-ui.html`
- **Gestion d'erreurs globale** : `GlobalExceptionHandler` pour JSON responses cohérentes

### Nouvelles fonctionnalités

- **Entité `Departement`** : avec relation `ManyToOne` vers `Etudiant`
- **Méthode `age()`** : calcul de l'âge basé sur `LocalDate`
- **Filtrage par année** : endpoint `/api/etudiants?annee=2023`
- **CRUD complet** : POST, PUT, DELETE pour étudiants et départements
- **Requête personnalisée** : `findByAnneePremiereInscription` avec `@Query`
- **Validation** : annotations `@Valid` sur DTOs
- **Page statique** : interface web simple sur `/` affichant la liste des étudiants

### Tests BDD

- **Cucumber** : scénarios dans `src/test/resources/features/etudiant.feature`
- **Étapes** : implémentées dans `EtudiantSteps.java`
- **Test de la méthode `age()`** : vérification du calcul d'âge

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
