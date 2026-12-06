# Backend Engineering Portfolio

[![Build](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/actions/workflows/build.yml/badge.svg)](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/shariquefaizi94-beep/backend-portfolio-projects?logo=github)](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/releases/latest)
[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Stars](https://img.shields.io/github/stars/shariquefaizi94-beep/backend-portfolio-projects?style=social)](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/stargazers)

Production-quality backend engineering portfolio demonstrating distributed systems, microservices, event-driven architecture, and cloud-native patterns. All projects are original code designed to showcase senior/staff-level backend engineering skills.

> [!TIP]
> Learning sagas, the transactional outbox or SLOs? **[Star this repo](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/stargazers)** to keep it handy, and fork it to experiment — every project runs locally with Docker Compose.

## 🏗️ Projects Overview

| # | Project | Description | Tests | Key Technologies |
|---|---------|-------------|-------|------------------|
| 1 | [Workflow Orchestration Platform](workflow-orchestration-platform/) | Distributed state machine with saga patterns | 13 | State Machines, Kafka, PostgreSQL |
| 2 | [Event-Driven Order Platform](event-driven-order-platform/) | Microservices with choreography saga | 8 | Kafka, Transactional Outbox, Redis |
| 3 | [Real-Time Streaming Analytics](realtime-streaming-analytics/) | High-throughput event processing | 68 | Kafka, Elasticsearch, Windowed Aggregation |
| 4 | [Production API Platform](production-api-platform/) | API Gateway with GraphQL & rate limiting | 69 | GraphQL/DGS, JWT, Rate Limiting, API Gateway |
| 5 | [Cloud-Native Microservices](cloud-native-microservices/) | Kubernetes-ready microservices platform | 47 | Kubernetes, Istio, OpenFeign, Kustomize |
| 6 | [Observability & Reliability Platform](observability-reliability-platform/) | Full observability stack with SLOs | 164 | Prometheus, Grafana, Jaeger, SLO Management |
| 7 | [AgentWall AI](agentwall-ai/) | Identity & delegation broker for AI agents (6-service PoC) | 0 (PoC) | SPIFFE/SPIRE, OPA, OAuth2 (RFC 8693), Kafka |

**Total: 369 tests across 6 production-quality projects, plus a 7th proof-of-concept project**

## ✨ Skills Demonstrated

### Architecture & Design
- Distributed system design patterns
- Event-driven architecture (EDA)
- CQRS and Event Sourcing
- Saga patterns (Orchestration & Choreography)
- Domain-Driven Design (DDD)
- API Gateway patterns
- Service mesh architecture
- SRE practices (SLOs, Error Budgets)

### Backend Technologies
- **Languages**: Java 21 (Records, Virtual Threads, Pattern Matching)
- **Frameworks**: Spring Boot 3.x, Spring Data, Spring Kafka, Spring Cloud OpenFeign
- **Messaging**: Apache Kafka (KRaft mode), Redis Pub/Sub
- **Databases**: PostgreSQL, Redis, Elasticsearch
- **API Design**: REST, OpenAPI 3.0, GraphQL (DGS Framework)
- **Security**: JWT Authentication, API Key Validation, Rate Limiting

### DevOps & Infrastructure
- Docker & Docker Compose
- Kubernetes manifests (Deployment, Service, HPA, PDB)
- Kustomize overlays (dev/prod environments)
- Istio VirtualService for traffic management
- GitHub Actions CI/CD
- Infrastructure as Code

### Observability & Reliability
- Prometheus metrics collection
- Grafana dashboards (pre-configured)
- Distributed tracing (Jaeger, OpenTelemetry)
- Alertmanager with alert rules
- SLO/SLI management with error budgets
- Health check orchestration
- Structured logging (JSON)

## 📁 Repository Structure

```
backend-portfolio-projects/
├── workflow-orchestration-platform/     # Project 1: State Machine Engine
│   ├── src/main/java/...
│   ├── docker/
│   └── README.md
├── event-driven-order-platform/         # Project 2: E-Commerce Microservices
│   ├── order-service/
│   ├── inventory-service/
│   ├── payment-service/
│   ├── shipping-service/
│   ├── notification-service/
│   └── common-events/
├── realtime-streaming-analytics/        # Project 3: Stream Processing
│   ├── event-producer/
│   ├── stream-processor/
│   └── analytics-api/
├── production-api-platform/             # Project 4: API Gateway & GraphQL
│   ├── src/main/java/.../gateway/       # API Gateway
│   ├── src/main/java/.../graphql/       # GraphQL Resolvers
│   ├── src/main/java/.../ratelimit/     # Rate Limiting
│   ├── src/main/java/.../security/      # JWT & API Keys
│   └── docker/
├── cloud-native-microservices/          # Project 5: K8s Platform
│   ├── src/main/java/.../product/       # Product Service
│   ├── src/main/java/.../user/          # User Service
│   ├── src/main/java/.../inventory/     # Inventory Service
│   ├── src/main/java/.../notification/  # Notification Service
│   ├── k8s/base/                        # K8s manifests
│   ├── k8s/overlays/                    # Kustomize overlays
│   └── docker/
├── observability-reliability-platform/  # Project 6: Observability Stack
│   ├── src/main/java/.../metrics/       # Metrics Collection
│   ├── src/main/java/.../tracing/       # Distributed Tracing
│   ├── src/main/java/.../alerting/      # Alert Management
│   ├── src/main/java/.../slo/           # SLO Management
│   ├── src/main/java/.../health/        # Health Checks
│   ├── docker/prometheus/               # Prometheus config
│   ├── docker/grafana/                  # Grafana dashboards
│   └── docker/alertmanager/             # Alertmanager config
├── pom.xml                              # Parent POM
└── README.md
```

## 🚀 Quick Start

Prebuilt JARs for every service are attached to the [latest release](https://github.com/shariquefaizi94-beep/backend-portfolio-projects/releases/latest), and each module is published as a Maven package under [Packages](https://github.com/shariquefaizi94-beep?tab=packages&repo_name=backend-portfolio-projects).

### Prerequisites

- Java 21+
- Maven 3.8+
- Docker & Docker Compose (optional, for full stack)

### Build All Projects

```bash
# Clone the repository
git clone https://github.com/shariquefaizi94-beep/backend-portfolio-projects.git
cd backend-portfolio-projects

# Build all modules
mvn clean install

# Run all tests
mvn test
```

### Run Individual Projects

Each project can run standalone or with Docker Compose for the full stack:

```bash
# Project 1: Workflow Orchestration
cd workflow-orchestration-platform
mvn spring-boot:run

# Project 4: Production API Platform
cd production-api-platform
mvn spring-boot:run
# Access GraphQL Playground at http://localhost:8080/graphiql

# Project 5: Cloud-Native Microservices
cd cloud-native-microservices
mvn spring-boot:run

# Project 6: Observability Platform (with full stack)
cd observability-reliability-platform
docker-compose up -d
# Access: App (8080), Prometheus (9090), Grafana (3000), Jaeger (16686)

# Project 7: AgentWall AI (full 6-service broker)
cd agentwall-ai
mvn -DskipTests clean package
docker compose up -d --build
./scripts/demo.sh
# Access: Gateway (8080), Attest (8081), Policy (8082), Issuer (8083), Ledger (8084), Admin (8085), OPA (8181)
```

## 📊 Project Details

### Project 1: Workflow Orchestration Platform

**Problem**: Complex business processes require coordinated state transitions across multiple services with failure handling.

**Solution**: A distributed workflow engine implementing:
- State machine lifecycle management
- Idempotent command processing
- Compensation/rollback via saga
- Retry with exponential backoff
- Dead letter queue handling

**Test Coverage**: 13 unit tests

---

### Project 2: Event-Driven Order Platform

**Problem**: E-commerce order processing requires coordination across inventory, payment, and shipping services.

**Solution**: Microservices architecture with:
- Choreography-based saga pattern
- Transactional outbox for reliable messaging
- Eventually consistent distributed transactions
- Automatic compensation on failures

**Modules**: 6 (5 services + common-events)  
**Test Coverage**: 8 unit tests

---

### Project 3: Real-Time Streaming Analytics

**Problem**: Process high-volume clickstream data with sub-second latency for real-time dashboards.

**Solution**: Stream processing pipeline with:
- 100K+ events/second ingestion
- Tumbling window aggregations
- Redis-based deduplication
- Elasticsearch for analytics storage

**Modules**: 3 (event-producer, stream-processor, analytics-api)  
**Test Coverage**: 68 unit tests

---

### Project 4: Production API Platform

**Problem**: Production APIs need robust gateway functionality, flexible querying, and protection against abuse.

**Solution**: Enterprise API platform with:
- **API Gateway**: Route management, request/response transformation
- **GraphQL**: Product, Order, User resolvers with DGS framework
- **Rate Limiting**: Tiered limits (Basic: 100/min, Pro: 500/min, Enterprise: 2000/min)
- **Security**: JWT authentication, API key validation
- **Caching**: In-memory caching for performance

**Test Coverage**: 69 unit tests

---

### Project 5: Cloud-Native Microservices

**Problem**: Modern applications need to be cloud-native with proper orchestration, resilience, and deployment patterns.

**Solution**: Kubernetes-ready microservices platform with:
- **Services**: Product, User, Inventory, Notification
- **Service Communication**: OpenFeign clients with resilience fallbacks
- **Kubernetes Manifests**: Deployment, Service, HPA, PDB
- **Traffic Management**: Istio VirtualService for canary deployments
- **Environment Management**: Kustomize overlays for dev/prod

**Test Coverage**: 47 unit tests

---

### Project 6: Observability & Reliability Platform

**Problem**: Production systems need comprehensive observability for debugging, performance analysis, and reliability.

**Solution**: Full observability platform with:
- **Metrics**: Custom metric definitions, data point collection, aggregations
- **Tracing**: Distributed tracing with span management and service maps
- **SLOs**: Service Level Objectives with error budget tracking
- **Alerting**: Alert rules, incident management, notifications
- **Health**: Health check orchestration with component monitoring
- **Stack**: Prometheus, Grafana (with dashboards), Jaeger, Alertmanager

**Test Coverage**: 164 unit tests

### Project 7: AgentWall AI

**Problem**: AI agents calling tools mostly run on static, over-permissioned credentials — API keys shared across every call, with no per-call scoping, short lifetime, or audit trail. Non-human identities already outnumber human ones in the average enterprise, and governance over them lags badly.

**Solution**: An open-source identity and delegation broker in front of every agent-to-tool call:
- **gateway-service**: the only component an agent talks to; orchestrates the rest
- **attest-service**: resolves the caller's SPIFFE ID from its presented SVID
- **policy-service**: embeds real Open Policy Agent; Rego policy returns the *attenuated* grant (never wider than what was requested)
- **issuer-service**: mints a short-lived, signed OAuth2 JWT "warrant" (RFC 8693) and serves its JWKS
- **ledger-service**: Kafka-consumed, hash-chained, append-only audit trail with a Postgres-backed query API
- **admin-service**: REST API for policy authoring and ledger search

**Status**: a working, honestly-scoped v1 proof-of-concept — six services that build, package and run together end-to-end via one `docker compose up`, with a scripted 90-second demo. See [`agentwall-ai/README.md`](agentwall-ai/README.md) for exactly what is and is not built yet (real SPIRE attestation, key rotation and an admin UI are the documented next steps, not silent gaps).

## 🛠️ Tech Stack Summary

| Category | Technologies |
|----------|--------------|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.2.5 |
| **GraphQL** | Netflix DGS Framework |
| **Messaging** | Apache Kafka 7.6.0 (KRaft) |
| **Databases** | PostgreSQL 16, Redis 7.2, Elasticsearch 8.13 |
| **Monitoring** | Prometheus, Grafana, Jaeger, Alertmanager |
| **Tracing** | Micrometer Tracing, OpenTelemetry |
| **Cloud Native** | Kubernetes, Istio, Kustomize |
| **Build** | Maven 3.9.x |
| **Containers** | Docker, Docker Compose |
| **CI/CD** | GitHub Actions |

## 🧪 Testing

```bash
# Run all tests across all projects
mvn test

# Run tests for specific project
mvn test -pl workflow-orchestration-platform
mvn test -pl production-api-platform
mvn test -pl cloud-native-microservices
mvn test -pl observability-reliability-platform

# Run with coverage
mvn test jacoco:report
```

## 📈 Portfolio Metrics

| Metric | Value |
|--------|-------|
| Total Source Files | 300+ |
| Total Lines of Code | 25,000+ |
| Total Unit Tests | 369 |
| Projects Completed | 6/6 ✅ |

## 🎯 Architecture Highlights

### Event-Driven Order Platform (Project 2)

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/diagrams/order-platform-dark.svg">
    <img src="assets/diagrams/order-platform-light.svg" alt="Event-driven order platform: the client creates an order in the Order Service, which saves the order and an outbox row in one database transaction; the outbox poller publishes OrderCreated to Kafka; Payment, Inventory and Shipping services each consume the previous step's event and publish their result back to Kafka; the saga consumer updates the order status and the Notification Service listens to all events" width="760">
  </picture>
</p>

The order and its outbox event are written in **one database transaction**, so an event is never lost or published for a rolled-back order. Each service consumes the previous step's event, keeps its own PostgreSQL database and publishes its result back to Kafka — a choreography saga with no central coordinator.

<sub>Diagram made with [Archify](https://github.com/tt-a1i/archify); every component is traced to the source lines that implement it in [`assets/diagrams/order-platform.archify.json`](assets/diagrams/order-platform.archify.json).</sub>

#### One order, event by event

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/diagrams/order-saga-sequence-dark.svg">
    <img src="assets/diagrams/order-saga-sequence-light.svg" alt="Sequence of a successful order: the client posts the order with an idempotency key; the Order service saves the order and an OrderCreated outbox row in one transaction and returns 201 PAYMENT_PROCESSING; the outbox poller publishes OrderCreated; Payment publishes PaymentCompleted, which the Order service and Inventory both consume; Inventory publishes InventoryReserved, consumed by the Order service and Shipping; Shipping publishes ShippingArranged and the order becomes COMPLETED" width="760">
  </picture>
</p>

Each result event has two readers: the Order service's saga consumer, which advances the order status, and the next service in the chain. The happy path is shown. A failed payment moves the order to `FAILED`.

<sub>Made with [Archify](https://github.com/tt-a1i/archify); each participant links to the code that implements it in [`assets/diagrams/order-saga-sequence.archify.json`](assets/diagrams/order-saga-sequence.archify.json).</sub>

### API Gateway Pattern (Project 4)
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Client    │────▶│ API Gateway │────▶│  Services   │
└─────────────┘     │ • Routing   │     │ • Products  │
                    │ • Auth      │     │ • Orders    │
                    │ • Rate Limit│     │ • Users     │
                    └─────────────┘     └─────────────┘
```

### Cloud-Native Architecture (Project 5)
```
┌─────────────────────────────────────────────────────┐
│                  Kubernetes Cluster                  │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐          │
│  │ Product  │  │   User   │  │Inventory │          │
│  │ Service  │◀─│ Service  │─▶│ Service  │          │
│  └──────────┘  └──────────┘  └──────────┘          │
│       │              │              │               │
│       └──────────────┼──────────────┘               │
│                      ▼                              │
│              ┌──────────────┐                       │
│              │ Notification │                       │
│              │   Service    │                       │
│              └──────────────┘                       │
└─────────────────────────────────────────────────────┘
```

### Observability Stack (Project 6)
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│ Application │────▶│ Prometheus  │────▶│   Grafana   │
│  Metrics    │     │  (Scrape)   │     │ (Dashboard) │
└─────────────┘     └─────────────┘     └─────────────┘
       │
       ▼
┌─────────────┐     ┌─────────────┐
│   Traces    │────▶│   Jaeger    │
│  (Spans)    │     │ (Tracing)   │
└─────────────┘     └─────────────┘
       │
       ▼
┌─────────────┐     ┌─────────────┐
│   Alerts    │────▶│Alertmanager │
│  (Rules)    │     │(Notifications)│
└─────────────┘     └─────────────┘
```

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👤 Author

**Sharique Faizi**
- GitHub: [@shariquefaizi94-beep](https://github.com/shariquefaizi94-beep)
- LinkedIn: [sharique-faizi](https://www.linkedin.com/in/sharique-faizi)

## 🤝 Contributing

Issues and pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md). If this portfolio helped you learn a pattern, a ⭐ is appreciated.

---

*This portfolio demonstrates production-quality backend engineering skills for senior/staff-level positions. All code is original and follows industry best practices.*
