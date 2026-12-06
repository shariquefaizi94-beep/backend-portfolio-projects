# Contributing

Thanks for your interest! This repository holds six independent Java 21 / Spring Boot projects under one parent Maven build.

## Set up

Prerequisites: Java 21+, Maven 3.8+ (or the included `./mvnw`), and Docker for the full stacks.

```bash
git clone https://github.com/shariquefaizi94-beep/backend-portfolio-projects.git
cd backend-portfolio-projects
make build        # compile all modules, skip tests
make test         # run all tests
```

Each project has its own `docker-compose.yml` (in the project folder or its `docker/` folder) for Kafka, PostgreSQL, Redis, Elasticsearch or the observability stack it needs.

## Good first contributions

- **Tests** for an uncovered edge case: duplicate events, out-of-order messages, a service restart mid-saga
- **Failure handling**, for example publishing compensation events in the order platform so payment refunds and inventory releases actually run
- **Docs**: a sequence diagram, a runbook or a clearer setup step for one project
- **Observability**: a new Grafana panel, alert rule or SLO

## Ground rules

- Every Kafka consumer must be idempotent.
- Publish events from the order service through the transactional outbox, never directly.
- Every behaviour change needs a test; `make test` must pass.
- Keep each project runnable on its own.

## Pull requests

1. Fork the repository and create a branch (`fix/order-compensation-events`).
2. Make the change with tests.
3. Open a pull request describing the problem, the change and how you tested it.

For larger changes, open an [issue](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/issues) first so we can agree on the approach.
