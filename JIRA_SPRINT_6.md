# Sprint 6 — Kubernetes-native et packaging Helm

## Objectifs
- Migrer l’architecture microservices hors de Spring Cloud/Eureka et API Gateway.
- Passer à un routage direct via services Kubernetes et Ingress.
- Créer des manifests Kubernetes pour les services et l’infrastructure de support.
- Ajouter un chart Helm pour un déploiement reproductible.
- Mettre à jour la documentation pour l’architecture native Kubernetes.

## User Stories

- En tant que développeur, je souhaite que `grading-service` appelle directement `etudiant-service` via DNS Kubernetes, sans passer par Eureka.
- En tant que DevOps, je souhaite un chart Helm réutilisable pour déployer l’application complète (PostgreSQL, Redis, Kafka, services, frontend, ingress).
- En tant que product owner, je veux que le frontend Next.js consulte l’API direct via `/api/etudiants` et non via une gateway Spring Cloud.
- En tant qu’opérateur, je veux des manifests pour les composants d’infrastructure essentiels : PostgreSQL, Redis, MongoDB, Kafka, Zookeeper.

## Critères d’acceptation

- `api-gateway/` et `eureka-server/` sont supprimés du dépôt.
- `grading-service/` ne contient plus `spring-cloud-starter-openfeign` ni `eureka-client`.
- `frontend/` utilise `NEXT_PUBLIC_API_BASE_URL` pour pointer vers le service direct.
- Un chart Helm est disponible dans `helm/projet-etudiants/`.
- Les manifests Kubernetes exposent les services via un Ingress central.

## Notes techniques

- Utiliser un service Kubernetes `etudiant-service` pour `grading-service`.
- Déployer Kafka + Zookeeper en mode cluster simple.
- Garder les secrets de production dans Kubernetes via `Secret`.
- Prévoir un domaine local de développement `projet-etudiants.local` pour l’Ingress.

## Livraison

- `version-6` branch.
- `JIRA_SPRINT_6.md` ajouté.
- `k8s/` et `helm/projet-etudiants/` créés.
- `README.md` mis à jour.
