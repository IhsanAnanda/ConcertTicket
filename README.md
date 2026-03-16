# 🎫 Concert Ticket Booking System

A microservices-based concert ticket booking platform built with **Spring Boot**, **Apache Kafka**, **MySQL**, and orchestrated on **Kubernetes**. The system uses an event-driven architecture where services communicate asynchronously through Kafka topics using the **Request-Reply** pattern.

> **Status:** Phase 1 — Currently supports 2 active endpoints for retrieving concert data.

---

## 📋 Project Summary

This project implements a scalable concert ticket booking system split into two microservices:

| Service | Port | Role |
|---------|------|------|
| **Gateway** | `8090` | Public-facing REST API. Receives HTTP requests and delegates to backend services via Kafka. |
| **Concerts** | `8091` | Internal service. Listens on Kafka topics, queries the MySQL database, and replies with results. |

### Current Endpoints (Gateway)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/concert` | Retrieve all concerts (requires JSON body with optional filters) |
| `GET` | `/api/v1/concert/{id}` | Retrieve a single concert by ID |
| `POST` | `/api/v1/concert` | Insert a new concert *(stub — not yet implemented)* |

---

## 🛠 Tech Stack

| Category | Technology | Version |
|----------|-----------|---------|
| **Language** | Java | 17 |
| **Framework** | Spring Boot | 2.7.9 |
| **Build Tool** | Maven | 3.9.6 |
| **Messaging** | Apache Kafka (Confluent) | 7.5.0 |
| **Coordination** | Apache ZooKeeper (Confluent) | 7.0.1 |
| **Database** | MySQL | 8.0+ |

| **ORM** | Hibernate / Spring Data JPA | Managed by Spring Boot |
| **Containerization** | Docker (Multi-stage builds) | Latest |
| **Orchestration** | Kubernetes (Docker Desktop) | Latest |
| **Monitoring** | Kafdrop (Kafka UI) | Latest |
| **Libraries** | Lombok, Jackson, Gson, Commons | Various |

---

## 🗄 Database Architecture

The system uses a **single MySQL database** (`ticketDB`) shared by both services. The schema is designed for high-concurrency ticket booking with optimistic locking, idempotency, and an immutable financial ledger.

### Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : places
    USERS ||--o{ TRANSACTIONS : initiates
    CONCERTS ||--o{ TICKET_CATEGORIES : has
    CONCERTS ||--o{ BOOKINGS : includes
    TICKET_CATEGORIES ||--o{ BOOKING_TICKETS : contains
    BOOKINGS ||--o{ BOOKING_TICKETS : consists_of
    BOOKINGS ||--o{ TRANSACTIONS : paid_via

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar role
        datetime created_at
        datetime updated_at
    }

    CONCERTS {
        bigint id PK
        varchar name
        varchar artist
        varchar venue
        datetime start_time
        datetime end_time
        int total_capacity
        varchar status
        decimal base_price
        datetime created_at
        datetime updated_at
    }

    TICKET_CATEGORIES {
        bigint id PK
        bigint concert_id FK
        varchar name
        decimal price_multiplier
        int total_quantity
        int available_quantity
        int version
    }

    BOOKINGS {
        bigint id PK
        bigint user_id FK
        bigint concert_id FK
        decimal total_amount
        varchar status
        datetime expires_at
        varchar idempotency_key UK
    }

    BOOKING_TICKETS {
        bigint id PK
        bigint booking_id FK
        bigint ticket_category_id FK
        decimal price_at_booking
    }

    TRANSACTIONS {
        bigint id PK
        bigint booking_id FK
        bigint user_id FK
        decimal amount
        varchar payment_method
        varchar status
        varchar transaction_type
        varchar reference_id
    }
```

### Tables Overview

| Table | Purpose |
|-------|---------|
| `users` | User accounts with roles (`USER`, `ADMIN`) |
| `concerts` | Concert details (name, artist, venue, capacity, pricing, status) |
| `ticket_categories` | Ticket tiers per concert (VIP, Standard, etc.) with **optimistic locking** (`version` column) |
| `bookings` | Orders with status tracking, 5-minute reservation lock (`expires_at`), and **idempotency keys** |
| `booking_tickets` | Links bookings to ticket categories, locks in `price_at_booking` for historical accuracy |
| `transactions` | **Immutable financial ledger** — append-only records for payments and refunds |

### Dynamic Pricing Formula

Ticket prices adjust based on demand using a linear interpolation formula:

```
demand_multiplier = 2.5 - (available_tickets / total_tickets × 2.4)
```

- 100% available → multiplier = **0.1** (discount)
- 50% available → multiplier = **1.3** (moderate surge)
- 0% available → multiplier = **2.5** (maximum surge)

---

## 📨 How Kafka Works

The system uses Kafka's **Request-Reply** pattern for synchronous-style communication between microservices.

### Communication Flow

```
┌──────────┐    HTTP Request     ┌──────────┐
│  Client  │ ──────────────────► │ Gateway  │
│          │ ◄────────────────── │ (8090)   │
└──────────┘    HTTP Response    └────┬─────┘
                                     │
                    Kafka Request     │     Kafka Reply
                    Topic             │     Topic
                                     ▼
                              ┌──────────────┐
                              │    Kafka      │
                              │   Broker      │
                              │  (9092)       │
                              └──────┬───────┘
                                     │
                    Kafka Request     │     Kafka Reply
                    Topic             │     Topic
                                     ▼
                              ┌──────────────┐
                              │  Concerts    │
                              │  Service     │
                              │  (8091)      │
                              └──────────────┘
                                     │
                                     ▼
                              ┌──────────────┐
                              │   MySQL      │
                              │  (ticketDB)  │
                              └──────────────┘
```

### Kafka Topics

| Topic | Direction | Purpose |
|-------|-----------|---------|
| `get-concert-request` | Gateway → Concerts | Request to fetch all concerts |
| `get-concert-response` | Concerts → Gateway | Reply with concert list |
| `get-concert-id-request` | Gateway → Concerts | Request to fetch a concert by ID |
| `get-concert-id-response` | Concerts → Gateway | Reply with single concert |
| `insert-concert-request` | Gateway → Concerts | Request to insert a concert *(planned)* |
| `insert-concert-response` | Concerts → Gateway | Reply with insert result *(planned)* |

### How It Works Step-by-Step

1. **Client** sends `GET /api/v1/concert/{id}` to the **Gateway**
2. **Gateway** creates a `ProducerRecord` and sends it to the `get-concert-id-request` Kafka topic using `ReplyingKafkaTemplate`
3. **Concerts** service has a `@KafkaListener` listening on `get-concert-id-request`
4. **Concerts** queries the MySQL database via Spring Data JPA
5. **Concerts** uses `@SendTo` to automatically reply on the `get-concert-id-response` topic
6. **Gateway** receives the reply via the `RequestReplyFuture` (with a 5-minute timeout)
7. **Gateway** returns the result as an HTTP JSON response to the client

---

## ☸️ Kubernetes Architecture

All services are deployed to a Kubernetes namespace called `concert-ticket` on Docker Desktop.

### Deployments & Services

| Component | K8s Deployment | K8s Service | Type | Port |
|-----------|---------------|-------------|------|------|
| **Gateway** | `gateway` | `gateway` | LoadBalancer | 8090 |
| **Concerts** | `concert` | `concert` | ClusterIP | 8091 |
| **Kafka** | `kafka` | `kafka` | ClusterIP | 9092 |
| **ZooKeeper** | `zookeeper` | `zookeeper` | ClusterIP | 2181 |
| **Kafdrop** | `kafdrop` | `kafdrop` | LoadBalancer | 9000 |

### Environment Variable Overrides

Since `application.properties` defaults to `localhost`, Kubernetes deployments override critical properties via environment variables:

| Variable | Value | Purpose |
|----------|-------|---------|
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `kafka:9092` | Kafka broker address in cluster |
| `KAFKA_BOOTSTRAPADDRESS` | `kafka:9092` | Custom property for Kafka configs |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://host.docker.internal:3306/ticketDB` | MySQL on host machine |

### Docker Images

Both services use **multi-stage Docker builds** (`maven:3.9.6-eclipse-temurin-17-alpine` for build, `eclipse-temurin:17-jre-alpine` for runtime):

- `concert-ticket-gateway:latest` — built from `gateway/`
- `concert-ticket-concerts:latest` — built from `concerts/`

---

## 🚀 Prerequisites

Before running this project, ensure you have the following installed:

| Tool | Purpose |
|------|---------|
| **Docker Desktop** | Container runtime with Kubernetes enabled |
| **Kubernetes** | Enabled via Docker Desktop settings |
| **kubectl** | Kubernetes CLI for managing the cluster |
| **MySQL 8.0+** | Database server (local or containerized) |
| **Java 17** | Required JDK for building the services |
| **Maven 3.9+** | Build tool (or use the included `mvnw` wrapper) |

---

## 🏃 How to Run

### 1. Set Up the Database

Option A — Run MySQL via Docker Compose:
```bash
cd db
docker-compose up -d
```

Option B — Use a local MySQL server and import the schema:
```bash
mysql -u root -p < db/schema.sql
```

### 2. Create the Kubernetes Namespace

```bash
kubectl create namespace concert-ticket
```

### 3. Deploy Kafka Infrastructure

```bash
kubectl apply -f concert-kafka-deploytment.yaml
```

Wait for ZooKeeper and Kafka to be ready:
```bash
kubectl get pods -n concert-ticket -w
```

### 4. Build Docker Images

```bash
# Build Gateway image
docker build -t concert-ticket-gateway:latest ./gateway

# Build Concerts image
docker build -t concert-ticket-concerts:latest ./concerts
```

### 5. Deploy Microservices

```bash
# Deploy Gateway
kubectl apply -f gateway/deployment.yaml

# Deploy Concerts
kubectl apply -f concerts/deployment.yaml
```

### 6. Verify Everything Is Running

```bash
kubectl get all -n concert-ticket
```

All pods should be in `Running` state.

### 7. Test the Endpoints

```bash
# Get all concerts
curl -X GET http://localhost:8090/api/v1/concert \
  -H "Content-Type: application/json" \
  -d '{}'

# Get concert by ID
curl -X GET http://localhost:8090/api/v1/concert/1
```

### 8. Monitor Kafka (Optional)

Access Kafdrop at [http://localhost:9000](http://localhost:9000) to view topics, consumer groups, and messages.

---

## 📁 Project Structure

```
├── concert-kafka-deploytment.yaml   # K8s manifests for Kafka, ZooKeeper, Kafdrop
├── db/
│   ├── docker-compose.yml           # MySQL container setup
│   └── schema.sql                   # Database schema + seed data
├── gateway/                         # API Gateway microservice
│   ├── Dockerfile
│   ├── deployment.yaml              # K8s deployment manifest
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── controller/              # REST endpoints
│       ├── config/                  # KafkaAdmin configuration
│       ├── producer/                # ReplyingKafkaTemplate producers
│       ├── topic/                   # Kafka topic definitions
│       └── dto/                     # Request/Response DTOs
├── concerts/                        # Concert data microservice
│   ├── Dockerfile
│   ├── deployment.yaml              # K8s deployment manifest
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── controller/              # (Minimal — direct REST not primary)
│       ├── consumer/                # Kafka consumer factories
│       ├── listener/                # @KafkaListener handlers
│       ├── entity/                  # JPA entities
│       ├── repositories/            # Spring Data JPA repositories
│       ├── service/                 # Business logic
│       └── dto/                     # Request/Response DTOs
├── erd.png                          # Database ERD image
└── implementation_plan.md           # Detailed DB design document
```
