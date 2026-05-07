# Sprint 5 - Observabilité et communication asynchrone

## Objectif général
Introduire deux piliers fondamentaux des architectures micro services modernes :
- la communication asynchrone via Apache Kafka
- l'observabilité via logs centralisés, métriques Prometheus/Grafana et health checks

## User Stories

1. En tant qu'administrateur, je veux recevoir une notification automatique chaque fois qu'un étudiant est ajouté.
2. En tant qu'exploitant, je veux consulter les logs centralisés de tous les micro services depuis une interface unique.
3. En tant qu'ingénieur, je veux que les services exposent des métriques Prometheus pour surveiller le trafic et l'état des JVM.
4. En tant qu'opérateur, je veux un health check standard sur chaque service pour que Docker Compose attende la disponibilité réelle du service.
5. En tant qu'architecte, je veux découpler la création d'étudiant et l'envoi de notification via Kafka pour réduire le couplage temporel.

## Notes
- Branches Git : `version-4` -> `version-5`
- Sprint Jira : créer Sprint 5 dans le projet Jira et y pousser ces stories.
- Architecture : producteur `etudiant-service` -> topic `etudiant-created` ; producteur `grading-service` -> topic `note-created` ; consommateur `notification-service`.
