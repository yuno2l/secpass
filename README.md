# SecPass

Password strength checker and generator (Spring Boot 3.5, Java 17) used as the
DevSecOps project application.

- UI: http://localhost:8080
- `POST /api/strength` with `{"value":"..."}`
- `GET /api/generate?length=16`
- Metrics: `/actuator/prometheus` (tag `application=secpass`)

## Pipeline (GitHub Actions)
Gitleaks, Maven build + tests (JaCoCo), SonarCloud, Docker build and test,
Trivy scan, Docker Hub push.

## Monitoring
`cd monitoring && docker compose up -d` then Prometheus on :9091 and Grafana on :3001.
