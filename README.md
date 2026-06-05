# BNPL System — Modular Monolith (Spring Modulith)

A **production-oriented backend system** designed using **Domain-Driven Design (DDD)** and **Spring Modulith**, focusing on **consistency, idempotency, and reliable event-driven communication**.

---

## 🚀 Core Idea

This is **not a CRUD project**.

It demonstrates how to build a **financial-grade system** that handles:

* **Concurrent money operations safely**
* **Idempotent APIs (no double payments)**
* **Reliable domain event processing**
* **Strict transactional boundaries**

---

## 🧩 Architecture

### Modular Monolith (Spring Modulith)

```text
user ──┐
order ─┼──> payment ──> wallet
       └───────────────┘
```

* Each module is **isolated**
* Communication via **domain events**
* No tight coupling between modules

---

## 🔥 Key Design Decisions

---

### ⚡ **Spring Modulith Eventing (Outbox-like Behavior)**

The system uses:

```java
@ApplicationModuleListener
```

✔ Events are published inside `@Transactional`
✔ Spring Modulith **persists events internally**
✔ Guarantees **reliable delivery after commit**

👉 This provides **Outbox-like reliability WITHOUT custom outbox table**

---

### 💳 **Idempotent Payment System**

```http
POST /api/v1/payments
Idempotency-Key: abc-123
```

✔ Prevents duplicate payments
✔ Safe retries (network failures, client retries)

Implementation:

* **Redis** → fast duplicate detection
* **Database constraint** → final safety

---

### 🔒 **Concurrency Control (Wallet Consistency)**

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
```

✔ Prevents race conditions
✔ Ensures **correct balance updates**

Why this matters:

```text
Without lock:
100 → -60 ❌

With lock:
100 → 20 ✅
```

👉 System prioritizes:

**Correctness over performance**

---

### 🧠 **Rich Domain Model (DDD)**

```java
Order.create(userId, amount);
order.markAsPaid();
```

✔ Business logic inside domain
✔ No anemic entities
✔ Strong invariants enforced

---

### 🔄 **Transactional Boundaries**

* Each use case runs inside **single transaction**
* Events are emitted **only after commit**
* Ensures **data consistency + event consistency**

---

## 🧪 Testing Strategy

* **Unit Tests** → domain behavior
* **Module Tests** → Spring Modulith (`@ApplicationModuleTest`)
* **Integration Tests** → Testcontainers (PostgreSQL)
* **Web Tests** → `@WebMvcTest`

✔ Fast
✔ Isolated
✔ Production-relevant

---

## 🐳 Infrastructure

* PostgreSQL
* Redis
* Docker Compose

---

## 📡 API (Simplified)

### Users

```
POST /api/v1/users
GET  /api/v1/users/{username}
```

### Orders

```
POST /api/v1/orders
POST /api/v1/orders/{id}/pay
```

### Payments

```
POST /api/v1/payments
GET  /api/v1/payments/{id}
```

---

## ⚖️ Trade-offs & Decisions

### Why NOT full Outbox Pattern?

* Spring Modulith already guarantees **transactional event persistence**
* Simpler design, fewer moving parts
* Can evolve to Kafka + Outbox later

---

### Why Pessimistic Locking?

* Financial domain requires **strong consistency**
* Avoids retry complexity
* Safer under high contention

---

### Why Idempotency at API Level?

* Protects against:

    * retries
    * network failures
    * duplicate requests

---

## 🚀 Future Evolution

* Kafka / RabbitMQ integration (true distributed system)
* Outbox table (for cross-service communication)
* Wallet ledger system
* Observability (tracing + metrics)

---

## 🧠 What This Project Proves

This system demonstrates:

✔ Designing **modular monoliths (not microservice overkill)**
✔ Applying **DDD properly (not just theory)**
✔ Handling **real-world problems (idempotency, concurrency)**
✔ Building **financial-grade backend systems**

---

## 👤 Author

Simon

---

## 📌 Final Note

This project focuses on:

> **Correctness, reliability, and real-world backend design**

Not just "making it work".
