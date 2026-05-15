# Projet Étudiants — Plateforme Kubernetes-native

Ce projet est une plateforme microservices complète, construite pour être exécutée en local avec Docker Compose et déployée en production sur Kubernetes via Helm. La Partie 6 du projet remplace les mécanismes Spring Cloud (Eureka, Feign, API Gateway) par les primitives Kubernetes natives : Services, DNS interne et Ingress.

## Structure du projet

- `api-spring-boot/` : Service étudiant Spring Boot (port 8081)
- `grading-service/` : Service de notation Spring Boot (port 8082)
- `frontend/` : Application Next.js avec TypeScript (port 3000 en local)
- `auth-service/` : Microservice d'authentification Express + MongoDB + JWT (port 3001)
- `notification-service/` : Service de notification Kafka (port 8083)
- `docker-compose.yml` : Orchestration locale Docker Compose
- `k8s/` : Manifests Kubernetes bruts par service
- `helm/projet-etudiants/` : Chart Helm packagisant l’ensemble de la plateforme
- `observability/` : Configuration Prometheus et Logstash

## Architecture Kubernetes-native

- `etudiant-service`, `grading-service`, `notification-service`, `auth-service`, `frontend` communiquent via les DNS internes Kubernetes.
- `grading-service` n’utilise plus Feign/Eureka ; il appelle `etudiant-service` par URL statique `http://etudiant-service:8081`.
- `api-gateway` et `eureka-server` ne sont plus nécessaires et ont été retirés du dépôt.
- L’Ingress Kubernetes expose l’application externement et route le trafic vers les services internes.
- Kafka, MongoDB, PostgreSQL et Redis restent gérés comme ressources d’infrastructure.

## Stack technique

| Composant | Technologie |
|---|---|
| Micro service étudiant | Spring Boot 4, PostgreSQL, Redis |
| Micro service notes | Spring Boot 4, PostgreSQL |
| Micro service notifications | Spring Boot 4, Apache Kafka |
| Micro service auth | Node.js, Express, MongoDB, JWT |
| Frontend | Next.js, Tailwind CSS |
| Orchestration locale | Docker Compose |
| Orchestration production | Kubernetes (K3S / EKS), Helm |
| Observabilité | Prometheus, Grafana, ELK Stack |

## Lancement rapide

### Prérequis

- Docker Desktop ≥ 24
- Java 17+ / Maven 3.9+
- Node.js 18+
- kubectl
- Helm 3

### Développement local avec Docker Compose

```bash
git clone https://github.com/<username>/projet-etudiants.git
cd projet-etudiants
docker compose up --build
```

### Accès locaux

- **Frontend** : `http://localhost:3000`
- **Étudiant Service** : `http://localhost:8081`
- **Grading Service** : `http://localhost:8082`
- **Notification Service** : `http://localhost:8083`
- **Auth Service** : `http://localhost:3001`

> Le frontend utilise `NEXT_PUBLIC_API_BASE_URL` pour appeler directement l’API du service étudiant en local.

### Vérification de l’API

```bash
curl http://localhost:8081/api/etudiants
```

## Kubernetes avec Helm

Le chart Helm se trouve dans `helm/projet-etudiants/`.

### Préparer le cluster

```bash
kubectl apply -f k8s/secrets/
kubectl apply -f k8s/postgres/
kubectl apply -f k8s/mongodb/
kubectl apply -f k8s/redis/
kubectl apply -f k8s/kafka/
```

### Déployer les services applicatifs

```bash
kubectl apply -f k8s/etudiant-service/
kubectl apply -f k8s/grading-service/
kubectl apply -f k8s/notification-service/
kubectl apply -f k8s/auth-service/
kubectl apply -f k8s/frontend/
```

### Configurer l’Ingress

```bash
kubectl apply -f k8s/ingress.yaml
```

### Déployer avec Helm

```bash
helm upgrade --install projet-etudiants ./helm/projet-etudiants/
```

### Vérifier le déploiement

```bash
kubectl get pods,services,ingress
```

## Architecture AWS recommandée

Pour une mise en production AWS, la plateforme peut être déployée de manière managée avec :

- Amazon EKS pour le cluster Kubernetes
- Amazon RDS PostgreSQL pour la base de données
- Amazon ElastiCache Redis pour le cache
- Amazon DocumentDB pour MongoDB
- Amazon MSK pour Kafka
- Amazon ECR pour les images Docker
- AWS ACM + ALB via AWS Load Balancer Controller pour l’Ingress
- AWS Secrets Manager pour les secrets (via External Secrets Operator)

### Exemple de commande EKS

```bash
aws eks update-kubeconfig --name projet-etudiants-cluster --region eu-west-1
helm upgrade --install projet-etudiants ./helm/projet-etudiants/ \
  --values ./helm/projet-etudiants/values-prod.yaml \
  --set images.etudiantService.repository=<account-id>.dkr.ecr.eu-west-1.amazonaws.com/etudiant-service \
  --set postgres.host=<rds-endpoint>.rds.amazonaws.com
```

## Observabilité

- Prometheus scrape les endpoints `/actuator/prometheus` des services Spring Boot
- Logstash centralise les logs JSON vers Elasticsearch
- Grafana visualise les métriques via Prometheus

## Tests

### Tests Java

```bash
cd api-spring-boot && mvn verify
cd grading-service && mvn verify
```

### Tests frontend

```bash
cd frontend && npx cypress run
```

## Structure du dépôt

```
/projet-etudiants/
├── api-spring-boot/
├── grading-service/
├── notification-service/
├── auth-service/
├── frontend/
├── mobile-app/
├── helm/
│   └── projet-etudiants/
├── k8s/
│   ├── secrets/
│   ├── postgres/
│   ├── mongodb/
│   ├── redis/
│   ├── kafka/
 │   ├── etudiant-service/
 │   ├── grading-service/
 │   ├── notification-service/
 │   ├── auth-service/
 │   ├── frontend/
 │   └── ingress.yaml
├── observability/
├── docker-compose.yml
└── README.md
```

## Auteur

Nom : Wahid Hamdi
Formation : M1 DevOps

---

## Notes

- `api-gateway/` et `eureka-server/` ont été retirés pour aligner l’architecture sur Kubernetes-native.
- La configuration `clients.etudiant-service.url` est utilisée par `grading-service` pour résoudre `etudiant-service` via DNS Kubernetes.
- En local, Docker Compose reproduit l’architecture interne en utilisant les noms de services Docker.
