<div align="center">

# 🔗 LinkedIn Microservices Backend

**A scalable, event-driven social networking backend modeled after LinkedIn—built with Spring Boot, Spring Cloud, PostgreSQL, Neo4j, Apache Kafka, and Cloudinary.**

[![Java](https://shields.io)](https://openjdk.org)
[![Spring Boot](https://shields.io)](https://spring.io)
[![Spring Cloud](https://shields.io)](https://spring.io)
[![PostgreSQL](https://shields.io)](https://postgresql.org)
[![Neo4j](https://shields.io)](https://neo4j.com)
[![Apache Kafka](https://shields.io)](https://apache.org)
[![Docker](https://shields.io)](https://docker.com)

</div>

---

## 🏗️ System Architecture

```text
                                  ┌──────────────────────┐
                                  │     Client / API     │
                                  └──────────┬───────────┘
                                             │ HTTP / Multipart
                                             ▼
┌──────────────────────┐          ┌──────────────────────┐
│  discovery-service   │◄────────►│     api-gateway      │
│   (Netflix Eureka)   │          │   (JWT Auth & Route) │
└──────────────────────┘          └──────────┬───────────┘
            ▲                                │
            │        ┌───────────────────────┼───────────────────────┐
            │        ▼                       ▼                       ▼
            │ ┌─────────────┐         ┌─────────────┐         ┌─────────────┐
            ├─│user-service │         │posts-service│────────►│  uploader   │
            │ └──────┬──────┘         └──────┬──────┘  Feign  │  -service   │
            │        │                       │                └──────┬──────┘
            │        ▼                       ├───► Apache Kafka ◄────┼──┐
            │ ┌─────────────┐                │           │           │  │
            │ │ PostgreSQL  │◄───────────────┤           ▼           ▼  │
            │ └─────────────┘                │    ┌─────────────────────────┐
            │                                │    │  notifications-service  │
            │ ┌─────────────┐                │    └─────────────────────────┘
            └─│ connections │◄───────────────┘
              │  -service   │      Feign (1st-Degree Connections)
              └──────┬──────┘
                     ▼
              ┌─────────────┐
              │    Neo4j    │
              └─────────────┘
```

---

## 🧩 Microservices Overview

| Service | Port | Data Store / External | Responsibility |
| :--- | :---: | :--- | :--- |
| **`discovery-service`** | `8761` | — | Service registry and health monitoring via Netflix Eureka |
| **`api-gateway`** | `8080` | — | Single entry point handling dynamic routing and JWT token validation |
| **`user-service`** | `9020` | PostgreSQL (`linkedin_users`) | User signup, login, BCrypt password hashing, and JWT issuance |
| **`posts-service`** | `9010` | PostgreSQL (`linkedin_posts`) | Post creation, media uploads via OpenFeign, and publishing Kafka events |
| **`connections-service`** | `9030` | Neo4j (`neo4j`) | Graph-based user relationships, connection requests, and 1st-degree network queries |
| **`notifications-service`** | `9040` | PostgreSQL (`linkedin_notifications`) | Asynchronous event consumer listening to Kafka topics to notify connections |
| **`uploader-service`** | `9050` | Cloudinary CDN | Dedicated file-upload service returning secure HTTPS media URLs |

---

## ✨ Key Features

* **Polyglot Persistence:** Combines **PostgreSQL** for relational user/post/notification records with **Neo4j** for fast graph traversals across user connections.
* **Event-Driven Notifications:** Decouples post creation and connection requests from notification delivery using **Apache Kafka** (running in Zookeeper-less KRaft mode).
* **Centralized Security & Routing:** **Spring Cloud Gateway** intercepts incoming requests, validates JWT tokens, and propagates authenticated user context downstream.
* **Cloud Media Pipeline:** Handles `multipart/form-data` post attachments seamlessly across services via **OpenFeign** and stores assets on **Cloudinary**.
* **One-Command Orchestration:** Multi-stage Docker builds and a unified `docker-compose.yaml` spin up all 7 microservices and 3 infrastructure containers out of the box.

---

## 🚀 Getting Started

### Prerequisites
* [Docker Desktop](https://docker.comproducts/docker-desktop/) (with Docker Compose v2+)
* A free [Cloudinary](https://cloudinary.com) account (for media uploads)

### 1. Clone the Repository
```bash
git clone https://github.com
cd your-repo-name
```

### 2. Configure Environment Variables
Create a `.env` file in the root directory from the provided template:
```bash
cp .env.example .env
```

Update `.env` with your credentials:
```env
DB_USER=postgres
DB_PASSWORD=your_postgres_password

NEO4J_USER=neo4j
NEO4J_PASSWORD=your_neo4j_password # Must be at least 8 characters

JWT_SECRET=your_256_bit_secret_key

CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

### 3. Build & Launch the Stack
```bash
docker compose up --build -d
```

### 4. Verify Running Services
* **Eureka Service Registry:** [http://localhost:8761](http://localhost:8761) *(wait ~30–60s for all instances to register)*
* **API Gateway Base URL:** `http://localhost:8080`
* **Neo4j Browser UI:** [http://localhost:7474](http://localhost:7474)

---

## 🛠️ Useful Docker Commands

```bash
# Check status of all containers
docker compose ps

# Follow logs for a specific service
docker compose logs -f posts-service

# Rebuild and restart a single microservice after code changes
docker compose up --build -d --no-deps posts-service

# Stop all containers (preserves database data)
docker compose down

# Stop all containers and wipe database volumes
docker compose down -v
```
