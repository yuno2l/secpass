# SecPass

Password strength checker and generator (Spring Boot 3.5, Java 17) used as the
DevSecOps project application.

- UI: http://localhost:8080
- `POST /api/strength` with `{"value":"..."}`
- `GET /api/generate?length=16`
- Metrics: `/actuator/prometheus` (tag `application=secpass`)

## Pipeline (GitHub Actions, `.github/workflows/ci.yml`)

Every step is a hard gate: if one fails, the pipeline fails.

| Step | Type | Fails when |
|---|---|---|
| Gitleaks | Secret scanning | a secret is found in the git history |
| Hadolint | Dockerfile lint | any warning or error on the Dockerfile |
| Maven build + tests (JaCoCo) | Build / unit tests | compile error or failing test |
| SonarCloud | SAST | the quality gate is red |
| Docker build | Multi-stage, Alpine JRE, non-root | the build fails |
| Trivy | SCA / image scan | HIGH or CRITICAL finding not listed in `.trivyignore` |
| Container smoke test | Runtime check | health, `/` or `/api/generate` do not answer |
| OWASP ZAP baseline | DAST | any alert not listed in `.zap/rules.tsv` |
| Docker Hub push | Delivery | only on push to `main` |

Accepted risks are documented, with an expiry date, in `.trivyignore`
(two spring-webmvc CVEs fixed only in Spring Framework 7) and `.zap/rules.tsv`
(one informational ZAP note).

## Monitoring
`cd monitoring && docker compose up -d` then Prometheus on :9091 and Grafana on :3001.
Data source URL in Grafana: `http://prometheus:9090`. Dashboard export: `monitoring/jvm-dashboard.json`.
