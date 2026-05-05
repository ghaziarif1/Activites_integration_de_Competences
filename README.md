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

Ce projet n'est pas initialisé en tant que dépôt Git dans cet environnement. Si vous travaillez dans un dépôt Git, créez la branche dédiée avec :

```bash
git checkout -b version-2
```

### Nouvelle architecture

- Packages : `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `config`
- DTOs et mapper pour séparer les entités de la couche REST
- Logiciel métier dans les services
- Cache Redis activé pour le endpoint de lecture
- Swagger/OpenAPI disponible sur `/swagger-ui.html`

### Nouvelles fonctionnalités

- Entité `Departement` avec relation `ManyToOne` vers `Etudiant`
- Méthode `age()` calculant l'âge sur `LocalDate`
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
