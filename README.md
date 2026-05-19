# firstclub-ai-commerce-platform

Production-grade starter structure for an AI-native quick commerce platform inspired by Blinkit and Zepto.

This repository is intentionally scaffold-only. It contains service boundaries, project structure, Docker skeletons, environment templates, and deployment/monitoring placeholders without business logic.

## Architecture

- Microservices backend using Java Spring Boot
- React dashboard frontend
- PostgreSQL for transactional storage
- Redis for caching, sessions, and rate limiting
- Kafka for event-driven service communication
- JWT authentication
- WebSockets for live operational updates
- Docker Compose for local infrastructure

## Services

- `api-gateway`
- `auth-service`
- `product-service`
- `inventory-service`
- `order-service`
- `recommendation-service`
- `ai-analytics-service`
- `notification-service`
- `frontend-dashboard`

## Repository Layout

```text
.
├── services/
├── frontend-dashboard/
├── configs/
├── deployment/
├── monitoring/
├── docker-compose.yml
├── pom.xml
├── architecture.md
└── .env.example
```

## Local Setup

1. Copy `.env.example` to `.env`.
2. Review service-specific templates in `configs/env/`.
3. Start infrastructure and skeleton services with Docker Compose.

```bash
docker compose up --build
```

## Status

This is a foundation scaffold. Business APIs, domain models, persistence mappings, AI pipelines, and production hardening are intentionally left for later implementation phases.
