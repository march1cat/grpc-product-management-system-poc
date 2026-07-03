# Microservice Product Management POC

A production-style backend proof-of-concept demonstrating a microservice architecture built with **Spring Boot**, **gRPC**, **MongoDB**, and **Kubernetes**.

This project simulates a product management platform where a BFF (Backend for Frontend) aggregates data from multiple backend services through gRPC communication. It also demonstrates service resilience using Circuit Breaker, MongoDB transactions, aggregation queries, and Kubernetes deployment.

---

# Architecture

```text
                    REST API
                       │
                       ▼
              +----------------+
              |  BFF Service   |
              +----------------+
                 │         │
           gRPC  │         │ gRPC
                 ▼         ▼
      +----------------+  +----------------+
      | ProductService |  | CommentService |
      +----------------+  +----------------+
              │                  │
              ▼                  ▼
          MongoDB            MongoDB
```

---

# Features

## Product Service

- Product CRUD
- Query active products
- Product introduction update
- MongoDB Transaction
- Product history backup
- MongoDB Optimistic Lock (@Version)

---

## Comment Service

- Add product comments
- Query comments
- Count comments
- Pagination support
- MongoDB Aggregation Pipeline

---

## BFF Service

- REST API for frontend
- Aggregate Product + Comment data
- gRPC client
- Resilience4j Circuit Breaker
- Fallback mechanism
- Response transformation

---

# Tech Stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot |
| Communication | gRPC |
| Database | MongoDB |
| Container | Docker |
| Orchestration | Kubernetes |
| Build Tool | Maven |
| Fault Tolerance | Resilience4j |
| API Style | REST + gRPC |
| Data Access | Spring Data MongoDB |

---

# Project Structure

```text
.
├── bff-service
│   ├── REST API
│   ├── gRPC Client
│   └── Circuit Breaker
│
├── product-service
│   ├── Product Management
│   ├── MongoDB Transaction
│   └── Product History
│
├── comment-service
│   ├── Comment Management
│   ├── Pagination
│   └── Aggregation Query
│
├── docker-compose.yml
└── deployments.yml
```

---

# Communication Flow

## Get Product List

```text
Client
    │
GET /api/products/all
    │
    ▼
BFF Service
    │
    ├────────────► Product Service
    │                 │
    │                 ▼
    │          Product List
    │
    └────────────► Comment Service
                      │
                      ▼
               Comment Count
    │
    ▼
Merge Result
    │
    ▼
Return REST Response
```

---

# gRPC Services

## Product Service

| Method | Description |
|---------|-------------|
| CreateProduct | Create Product |
| UpdateIntro | Update Product Introduction |
| ListProducts | List Products |
| GetProduct | Query Product |

---

## Comment Service

| Method | Description |
|---------|-------------|
| AddComments | Add Comments |
| GetComments | Query Comments |
| GetCommentsCount | Count Comments |
| GetPageComments | Pagination Query |

---

# REST APIs

## Product APIs

### Get all products

```http
GET /api/products/all
```

---

### Get product detail

```http
GET /api/products/{productId}
```

---

### Add comments

```http
POST /api/products/{productId}/comments
```

Example

```json
[
  {
    "subject":"Good",
    "content":"Excellent product."
  }
]
```

---

### Get paged comments

```http
GET /api/products/{productId}/pages?page=0&size=10
```

---

# Fault Tolerance

The BFF Service uses **Resilience4j Circuit Breaker** to protect downstream gRPC services.

Features include:

- Circuit Breaker
- Automatic fallback
- Graceful degradation
- Prevent cascading failures

Fallback examples

- Return empty product list
- Return placeholder product information

---

# MongoDB Features

## Product Service

- Transaction
- Optimistic Lock
- Product History
- Version Control

---

## Comment Service

- Aggregation Pipeline
- Pagination
- Batch Query
- Comment Count Statistics

---

# Kubernetes

Example resources included

- Deployment
- Service
- Environment Variables

Deploy

```bash
kubectl apply -f deployments.yml
```

---

# Docker

Infrastructure provided

- MongoDB
- Mongo Replica Set
- Redis
- RedisInsight

Start

```bash
docker compose up -d
```

---

# Design Highlights

This project demonstrates several backend engineering practices commonly used in enterprise systems.

- Microservice Architecture
- Backend for Frontend (BFF)
- gRPC Communication
- REST API Gateway
- Service Aggregation
- Circuit Breaker Pattern
- MongoDB Transaction
- Aggregation Pipeline
- Optimistic Lock
- Kubernetes Deployment

---

# Future Improvements

Potential enhancements include

- Dockerfile for each service
- GitHub Actions CI/CD
- OpenAPI / Swagger
- JWT Authentication
- Redis Cache
- Prometheus + Grafana
- OpenTelemetry Distributed Tracing
- Integration Tests
- Unit Tests

---

# Learning Objectives

This project was created to practice and demonstrate

- Spring Boot Microservices
- gRPC Service Communication
- MongoDB Advanced Features
- Backend Aggregation
- Fault Tolerance
- Kubernetes Deployment
- Production-oriented Backend Design

---

# Screenshots

You may add screenshots here after running the application.

Example

```text
docs/

├── architecture.png
├── api-demo.png
├── grpc-flow.png
└── kubernetes.png
```

---

# License

This project is created for learning and portfolio purposes.