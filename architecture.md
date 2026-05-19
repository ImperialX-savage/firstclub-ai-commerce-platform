# Architecture

## System Overview

`firstclub-ai-commerce-platform` follows a microservices architecture with a dedicated API gateway, independently deployable domain services, event-driven messaging, and a React operations dashboard.

## Service Responsibilities

| Service | Responsibility |
| --- | --- |
| `api-gateway` | Single external entry point, routing, request security, rate limiting, and WebSocket edge concerns. |
| `auth-service` | Identity, JWT issuing, refresh tokens, user sessions, and authorization foundations. |
| `product-service` | Product catalog, categories, pricing metadata, and search-facing product data. |
| `inventory-service` | Store/dark-store stock, availability, reservations, replenishment hooks, and live inventory events. |
| `order-service` | Cart-to-order flow, order lifecycle, payment integration boundary, fulfillment orchestration. |
| `recommendation-service` | AI-native personalization, similar products, substitutions, and ranking interfaces. |
| `ai-analytics-service` | Demand forecasting, operational intelligence, cohort analytics, and model insight APIs. |
| `notification-service` | Email, SMS, push, WhatsApp, and WebSocket notification orchestration. |
| `frontend-dashboard` | Internal dashboard for operations, catalog, inventory, order visibility, and analytics. |

## Communication

- Synchronous: REST through `api-gateway`
- Asynchronous: Kafka topics for order, inventory, notification, analytics, and recommendation events
- Real-time: WebSockets for dashboard updates and operational monitoring

## Data Stores

- PostgreSQL: primary relational persistence per service schema
- Redis: caching, token/session support, rate limits, ephemeral state
- Kafka: durable event stream between services

## Security

- JWT-based authentication
- Gateway-level validation for external requests
- Service-to-service security to be added in implementation phase
- Environment-based secrets through templates under `configs/env/`

## Deployment

- Docker Compose for local development
- Kubernetes manifests are represented as deployment placeholders under `deployment/kubernetes/`
- Monitoring starts with Prometheus, Grafana, and Loki configuration placeholders
