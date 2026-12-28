# TP 16 — Supervision et journalisation
Spring Boot 3.2.1 · Java 17 · Actuator · Micrometer · Prometheus 2.53.5 · Grafana 11.6.0.

## 1. Compiler et lancer l'application
```bash
mvn clean package
java -jar target/tp8-monitoring-1.0.0.jar
```
Le JAR exécutable est déjà fourni dans target/ pour démarrer directement. Il a été compilé avec ECJ (Java 17) et assemblé au format Spring Boot. Maven reste la méthode de construction standard.

## 2. Actuator, logs et métriques
- http://localhost:8080/process : traitement simulé (500 ms par défaut).
- http://localhost:8080/actuator/health
- http://localhost:8080/actuator/info
- http://localhost:8080/actuator/metrics
- http://localhost:8080/actuator/metrics/custom.requests.count
- http://localhost:8080/actuator/prometheus
- http://localhost:8080/actuator/loggers

```bash
curl http://localhost:8080/process
tail -f logs/application.log
./scripts/load.sh 30
curl "http://localhost:8080/process?delayMs=2500"
curl "http://localhost:8080/process?fail=true"
```
Les erreurs HTTP 500 volontaires permettent de tester la supervision. Les logs sont horodatés, avec thread, niveau et logger; rotation à 10 Mo, historique de sept jours. Seuls les endpoints utiles sont exposés (pas env/beans). Le registre Prometheus expose le compteur custom.requests.count sous le nom custom_requests_count_total.

## 3. Démarrer les trois services avec Docker Compose
Arrêter l'application locale avant Compose pour libérer 8080. Depuis la racine :
```bash
docker compose up -d --build
docker compose ps
docker compose logs -f app
```
Le Dockerfile utilise le JAR construit à l'étape 1. Prometheus collecte `app:8080/actuator/prometheus` toutes les cinq secondes via le réseau Compose. Grafana utilise `http://prometheus:9090` comme source automatiquement provisionnée. Les données et logs sont conservés dans des volumes nommés.
- Prometheus : http://localhost:9090/targets — cible UP.
- Grafana : http://localhost:3000 — admin/admin (usage de TP; modifier via .env, cf. .env.example).
- Dans Grafana, ouvrir Dashboards → Supervision → Spring Boot — Supervision. Les huit panneaux sont provisionnés automatiquement. Générer des requêtes avec scripts/load.sh pour obtenir des courbes. On peut également importer le tableau de bord 4701 proposé dans l'énoncé, en choisissant Prometheus comme source (import externe non nécessaire).
- Tous les ports hôte sont exposés sur 127.0.0.1 seulement. Ne pas déployer cette configuration pédagogique telle quelle en production; protéger Actuator et utiliser des secrets et une authentification adaptés.

## 4. PromQL
```promql
sum(rate(http_server_requests_seconds_count{uri="/process"}[1m]))
sum(rate(http_server_requests_seconds_count{uri="/process"}[1m])) * 60
sum by (area) (jvm_memory_used_bytes)
sum(rate(http_server_requests_seconds_sum{uri="/process"}[1m])) / clamp_min(sum(rate(http_server_requests_seconds_count{uri="/process"}[1m])), 0.000001)
process_cpu_usage
custom_requests_count_total
up{job="spring-boot-app"}
```
Les panneaux affichent l'état de la cible, les traitements, la latence, l'uptime, les requêtes/min, mémoire JVM, CPU, erreurs 5xx/min.

## 5. Alertes
Prometheus charge prometheus/alerts.yml.
- ApplicationDown : cible indisponible pendant 10 secondes.
- HighLatency : latence moyenne de /process supérieure à 2 secondes pendant une minute.
Voir http://localhost:9090/alerts. Pour tester ApplicationDown en Compose, arrêter `docker compose stop app`, attendre environ 20 s puis redémarrer `docker compose start app`.
Pour déclencher HighLatency, générer plusieurs appels /process?delayMs=2500 de manière continue pendant plus de 2 minutes.

Option Grafana Alerting : créer une règle Grafana-managed avec la requête de latence ci-dessus, réduire avec Last, condition threshold « is above 2 », groupe d'évaluation 10 s et pending period 1m. Ajouter un contact point Email ou Slack et une notification policy. Une configuration SMTP ou un webhook Slack valide est nécessaire pour envoyer des notifications; aucune destination externe n'est configurée automatiquement.

## 6. Supervision sans Docker
Lancer le JAR comme à l'étape 1. Télécharger et extraire les distributions natives de Prometheus et Grafana appropriées à votre système.
Depuis la racine du projet, lancer Prometheus avec :
```bash
/path/to/prometheus --config.file=prometheus/prometheus-local.yml
```
La cible locale est localhost:8080. Démarrer Grafana via la distribution native; dans Connections → Data sources, ajouter Prometheus avec URL http://localhost:9090 (UID prometheus si possible). Importer grafana/dashboards/spring-monitoring.json et sélectionner la source Prometheus si demandée. La configuration provisionnée sous grafana/provisioning est destinée à Compose; en natif, adapter l'URL et le chemin du dashboard aux chemins locaux.

## 7. Arrêt
```bash
docker compose down
```
Ne pas ajouter -v si les données doivent être conservées.

## Validation
Le fichier tests/results.txt contient les résultats effectivement obtenus en local avec les distributions natives. Docker n'est pas installé dans l'environnement de préparation. Le JAR fourni est compilé hors Maven; le déploiement Compose et l'envoi de notifications externes ne sont pas testés. Les captures séparées proviennent de l'exécution réelle d'Actuator, Prometheus et Grafana.
<img width="708" height="353" alt="image" src="https://github.com/user-attachments/assets/6583a698-7c8f-4022-bf87-40928c6521cd" />
