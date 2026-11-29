# Microservices E-commerce

E-commerce application built on a microservices architecture with **Spring Boot 4** and **Spring Cloud**, developed as the hands-on project of the course
[**Spring Boot 4: Arquitectura de Microservicios**](https://cursos.devtalles.com/courses/spring-boot-microservicios) by DevTalles (instructor: Gabriel Chaldú).

The project walks through the full evolution of a distributed architecture: from a single isolated service to an event-driven, secure, observable system deployed on Kubernetes.

## Architecture

| Service | Responsibility | Persistence |
|---|---|---|
| `api-gateway` | Single entry point (port 9000), load-balanced routing with `lb://`, OAuth2 Resource Server and Token Relay | - |
| `discovery-server` | Service Discovery with Netflix Eureka (port 8761) | - |
| `config-server` | Centralized configuration with a Git backend (port 8888) | - |
| `product-service` | Product catalog | MongoDB 7 (Spring Data MongoDB) |
| `order-service` | Orders, event producer, Saga and Transactional Outbox | PostgreSQL 16 (Spring Data JPA) |
| `inventory-service` | Stock and business-rule validation for the Saga | MySQL 8 (Spring Data JPA) |
| `notification-service` | Event-driven email notifications | - |

Each service owns its database (*Database per Service*), across three different engines.

## Stack

- **Java 21**, **Spring Boot 4.1**, **Spring Cloud 2025.1**
- **Communication:** WebClient / HTTP Interfaces (synchronous) and **RabbitMQ** (events, Dead Letter Queues)
- **Security:** **Keycloak** + OAuth2 / JWT, Token Relay and role-based authorization
- **Resilience:** Resilience4j (Circuit Breaker, Retry), Saga, Transactional Outbox, Virtual Threads
- **Observability:** OpenTelemetry + Grafana LGTM (Loki, Tempo, Prometheus, Grafana)
- **Infrastructure:** Docker (multistage), Docker Compose and Kubernetes (Minikube)
- **Other:** MapStruct, Lombok, ProblemDetail (RFC 7807), Bean Validation

## Architecture evolution

1. **Product Service** with clean layers, DTOs mapped with MapStruct and standardized errors with ProblemDetail.
2. **Order and Inventory** communicating over synchronous HTTP, showing why `@Transactional` does not work across microservices.
3. **Config Server** with a Git backend and hot reload (`@RefreshScope`), with feature flags such as "infinite sale mode" and a "panic button".
4. **Eureka + API Gateway** with client-side load balancing and replicas on random ports.
5. **Keycloak**: the Gateway as a Resource Server, Token Relay, role conversion and data-level authorization.
6. **Resilience4j**: Circuit Breaker and Retry; an experiment with TimeLimiter exposed the limits of synchronous HTTP for consistency.
7. **RabbitMQ and Saga**: event-driven order flow with compensation, eventual consistency, Retry and Dead Letter Queues.
8. **Transactional Outbox + Message Relayer**: saving an order no longer depends on the broker being available.
9. **OpenTelemetry and Grafana LGTM**: metrics, traces and logs correlated by Trace ID.
10. **Kubernetes**: Eureka is replaced by the cluster's DNS, and the Config Server by environment variables and the `k8s` profile.

## Configuration data repository

The `config-server` does not read its configuration from this repository but from a separate one:
**[microservices-ecommerce-config-data](https://github.com/MatiasDAppella/microservices-ecommerce-config-data)**

It holds the `.yml` files for each service (`api-gateway`, `product-service`, `order-service`, `inventory-service`, `notification-service`), including the Gateway routes.

> **Note:** in a real environment this repository should be **private** and protected with a GitHub token, since it contains the configuration of the whole system. I made it public on purpose so anyone can see how it is built.
