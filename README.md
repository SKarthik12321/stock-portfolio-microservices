# Stock Portfolio Monitoring App — Microservices

A production-style Spring Boot microservices application for monitoring stock portfolios using Spring Boot and Spring Cloud architecture.

---

## Tech Stack

- Spring Boot 3.2.5
- Spring Cloud 2023.0.1
- Spring Security + JWT + OAuth2
- Spring Cloud Gateway
- Eureka Service Discovery
- Config Server
- OpenFeign
- RabbitMQ
- Redis
- MySQL
- Docker & Docker Compose
- Kubernetes (Planned)
- Jenkins CI/CD (Planned)
- AWS Deployment (Planned)
- Swagger / OpenAPI 3

---

## Architecture

- API Gateway
- Eureka Discovery Server
- Centralized Config Server
- Auth Service
- User Service
- Portfolio Service
- Price Fetcher Service
- Alert Service
- Notification Service
- Report Service

---

## Service Port Map

| Service | Port |
|---------|------|
| API Gateway | 8080 |
| Auth Service | 8081 |
| User Service | 8082 |
| Portfolio Service | 8083 |
| Price Fetcher Service | 8084 |
| Alert Service | 8085 |
| Notification Service | 8086 |
| Report Service | 8087 |
| Eureka Server | 8761 |
| Config Server | 8888 |

---

## Infrastructure

| Tool | Purpose |
|------|----------|
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| Redis | Caching & token blacklist |
| RabbitMQ | Async communication |
| MySQL | Per-service databases |
| Jenkins | CI/CD Pipeline (Upcoming) |
| Kubernetes | Container orchestration (Upcoming) |
| AWS EC2 | Deployment (Upcoming) |
| NGINX | Reverse Proxy (Upcoming) |

---

## Startup Order

1. Config Server
2. Eureka Server
3. API Gateway
4. Business Services

---

## Branch Strategy

main ← stable  
dev ← integration  
feature/* ← feature development  
bugfix/* ← bug fixes  

---

## Git Rules

- Always create feature branches from dev
- Always pull latest dev before work
- Use proper commit messages
- Push code daily
- Create PRs into dev branch

---

## Commit Format

[S Karthik] feat: some message

Types:
- feat
- fix
- docs
- refactor
- config
- test

---

## Future Enhancements

- Kubernetes Deployment
- Jenkins CI/CD
- AWS Infrastructure
- Monitoring with Prometheus & Grafana
- ELK Stack Logging
- Distributed Tracing
- Circuit Breaker
- Rate Limiting
- Blue-Green Deployment

