# TicketPro — Flash Sale Ticket System

Project thực hành xây dựng hệ thống đặt vé tàu/sự kiện flash sale chịu tải cao theo kiến trúc **DDD (Domain-Driven Design)**. Bài toán chính là bán vé sự kiện/vé tàu dịp Tết — stock giới hạn, lượng truy cập đồng thời khổng lồ (High Concurrency), đảm bảo không bao giờ bán vượt vé (No Overselling) và server không bị quá tải.

---

## Architecture Diagrams

### 1. System Architecture
```mermaid
flowchart TB
    FE["ticket-pro-fe (React + Vite)"] -->|OIDC + PKCE| KC["Keycloak 26"]
    FE -->|REST API + JWT RS256| API["ticket-pro Backend (Spring Boot 3.5)"]
    API -->|Verify JWKS| KC
    API -->|JPA / Sharded Tables| DB[("MySQL 8.0")]
    API -->|Cache / Lua / Redisson Lock| REDIS[("Redis 7.2")]
    API -->|Outbox & Async Orders| KAFKA["Apache Kafka 3.7 (KRaft)"]
    API -->|Checkout & IPN| VNPAY["VNPay Gateway"]
    API -->|Metrics & Logs| OBS["Prometheus + Grafana + ELK"]
```

---

### 2. DDD Module Layers
```mermaid
flowchart TD
    START["ticket-pro-start"] --> CTRL["ticket-pro-controller"]
    CTRL --> APP["ticket-pro-application"]
    APP --> DOM["ticket-pro-domain"]
    APP --> INFRA["ticket-pro-infrastructure"]
    INFRA --> DOM
```

> `ticket-pro-domain` không phụ thuộc layer nào khác — `ticket-pro-infrastructure` implement interface của domain, tuân thủ Dependency Inversion.

---

### 3. Order Flow (MQ Path)
```mermaid
sequenceDiagram
    actor C as Client
    participant Ctrl as OrderMQController
    participant Redis as Redis
    participant DB as MySQL
    participant Job as OutboxPublisherJob
    participant Kafka as Apache Kafka
    participant Consumer as KafkaOrderConsumer

    C->>Ctrl: POST /api/v1/order/async
    Ctrl->>Redis: DECRBY stock (pre-check)
    Ctrl->>DB: INSERT order_queue + outbox_event (PENDING)
    Ctrl-->>C: 200 OK (token)
    Job->>DB: Poll outbox_event (PENDING)
    Job->>Kafka: Publish order-place-topic
    Job->>DB: UPDATE outbox_event = PUBLISHED
    Kafka-->>Consumer: Consume message
    Consumer->>DB: INSERT IGNORE idempotency_key + Deduct stock + Create order
    Consumer->>DB: UPDATE order_queue (SUCCESS / FAILED)
    C->>Ctrl: GET /api/v1/order/async/status/{token}
    Ctrl-->>C: Order status & orderNumber
```

---

## Module structure

```
ticket-pro
├── ticket-pro-start          # Spring Boot entry point, cấu hình hệ thống (application.yml)
├── ticket-pro-controller     # REST controllers, DTOs, Webhook (VNPay IPN), Security
├── ticket-pro-application    # Business Use Cases, Cron jobs, App services, Distributed Locks
├── ticket-pro-domain         # Entities, Domain services, Repository interfaces
├── ticket-pro-infrastructure # JPA, Redis, Kafka, VNPay Gateway, Redisson, OAuth2
└── ticket-pro-fe         # Frontend — React + Vite + TailwindCSS
```

---

## Tech Stack

| | |
|---|---|
| **Backend Core** | Java 25 (Virtual Threads), Spring Boot 3.5.16, Spring Security |
| **Architecture** | Domain-Driven Design (DDD), SAGA, Outbox Pattern |
| **Database** | MySQL 8 (HikariCP pool size 100) |
| **Cache & Lock** | Redis (Lettuce), Caffeine (Local L1), Redisson (Distributed Lock) |
| **Message Broker** | Kafka 3.7 (KRaft mode — không cần Zookeeper) |
| **Resilience** | Resilience4j (Circuit Breaker + Rate Limiter) |
| **3rd Party & IAM** | VNPay Gateway (Payment), Keycloak 26 (OIDC / OAuth2 SSO) |
| **Monitoring** | Prometheus, Grafana, ELK Stack |
| **Load Testing** | k6, JMeter |
| **Frontend** | ReactJS, Vite, TailwindCSS |

---

## How to run?

**Yêu cầu:** Java 25, Maven 3.8+, Docker Desktop, Node 18+

Tạo file `.env` từ mẫu trước khi chạy. `.env` chứa cấu hình local và không được commit:

```bash
cp .env.example .env
```

Thay các giá trị `change-this` và `replace-with` bằng cấu hình phù hợp.
Ứng dụng Spring Boot nạp `.env` khi chạy từ thư mục gốc; Docker Compose cũng đọc file này khi chạy các lệnh bên dưới.

### 1. Khởi động infrastructure

```bash
# Chạy từ thư mục gốc dự án (không cần --env-file .env)
docker compose -f environment/docker-compose-dev.yml up -d

# Observability (tùy chọn): Prometheus, Grafana, Exporters, ELK
docker compose -f environment/docker-compose-observability.yml up -d
```

| Service | URL / Port |
|---|---|
| MySQL | `localhost:3316` — thông tin đăng nhập trong `.env` |
| Redis | `localhost:6319` |
| Kafka | `localhost:9094` |
| Kafka UI | http://localhost:8989 |
| Keycloak | http://localhost:8180 (realm `ticket-pro`) |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 — mật khẩu admin trong `.env` |
| Kibana | http://localhost:5601 |

### 2. Build & chạy backend

```bash
mvn clean package
java -jar ticket-pro-start/target/ticket-pro-start-1.0-SNAPSHOT.jar
```

App chạy tại `http://localhost:8080/api/v1`. Check health: `curl http://localhost:8080/api/v1/actuator/health`

### 3. Frontend

```bash
cd ticket-pro-fe && npm install && npm run dev
# → http://localhost:5173
```

---

## Section SAGA | Outbox | Order Queue | Idempotency

4 pattern giải quyết các failure case của luồng đặt vé async.

### Luồng tổng quan

```
POST /order/async
    │  generate token = "TOKEN_TICKET_USER_{userId}_{ticketId}"
    │  pre-check stock Redis (DECRBY)
    │
    ▼
[DB Transaction]
    INSERT order_queue   (token, status=PENDING)
    INSERT outbox_event  (token, payload, status=PENDING)
    COMMIT
    │
    │  → trả token về cho client ngay, không chờ Kafka
    │
    ▼
[OutboxPublisherJob — cron 1s]
    SELECT outbox_event WHERE status=PENDING LIMIT 500
    → send Kafka → await broker ACK
    → UPDATE status=PUBLISHED
    │
    ▼
[KafkaOrderConsumer — concurrency=10]
    INSERT IGNORE idempotency_key(token)   ← nếu affected=0 thì skip
    UPDATE ticket_detail SET stock=stock-qty WHERE stock>=qty
    INSERT ticker_order
    UPDATE order_queue SET status=1 (hoặc 2 nếu hết vé)
    COMMIT
    │
    ▼
GET /order/async/status/{token}  → client polling để lấy kết quả
```

---

### Outbox Pattern

Vấn đề cần giải quyết: ghi DB xong, app crash trước khi gửi Kafka → message mất, đơn không được xử lý.

Cách fix: thay vì gửi Kafka trực tiếp trong request, ghi message vào bảng `outbox_event` trong cùng transaction với business data. Một cron job chạy riêng sẽ đọc và gửi Kafka sau.

```
OutboxPublisherJob (fixedDelay=1s)
├── publishRowByRow()  ← đang dùng
│     gửi từng row, nhận ACK, update PUBLISHED ngay
│     failure window nhỏ — nếu crash chỉ 1 row bị retry
│
└── publishBatch()     ← option thay thế nếu cần throughput cao
      gửi async hàng loạt, bulk UPDATE một lần
      cần consumer idempotent chặt hơn vì failure window lớn hơn
```

File: `ticket-pro-application/.../cronjob/OutboxPublisherJob.java`

```sql
outbox_event (id, aggregate_id, payload, status, created_at, published_at)
-- PENDING → PUBLISHED
```

---

### Idempotency Key

Kafka có thể retry hoặc duplicate message — consumer phải xử lý được trường hợp cùng 1 message đến 2 lần mà không tạo ra 2 đơn hàng.

Cách xử lý: mỗi message có `token` duy nhất, consumer `INSERT IGNORE` token đó vào `idempotency_key` trong cùng transaction với toàn bộ business logic:

```java
boolean isNew = idempotencyKeyRepository.tryInsert(token, expiredAt);
if (!isNew) {
    log.info("[IDEMPOTENCY] Duplicate skip token={}", token);
    return;
}
// xử lý đơn bình thường...
```

Tại sao để trong cùng transaction: nếu xử lý fail và rollback, row idempotency cũng rollback → Kafka retry sẽ insert được lại → xử lý lại đúng. Nếu không có cùng transaction thì trường hợp này sẽ bị bỏ qua nhầm.

```sql
idempotency_key (token, expired_at)
-- UNIQUE KEY (token), INSERT IGNORE để atomic check+insert
```

---

### Order Queue

Vì đặt vé async, client cần biết kết quả mà không cần hold connection.

`order_queue` lưu trạng thái theo `token`, client polling sau khi nhận token:

```
status 0 = đang xử lý
status 1 = thành công (kèm order_number)
status 2 = thất bại (kèm message lý do)
```

```
GET /order/async/status/{token}
→ { status: 1, orderNumber: "MQ-123-1718000000000" }
```

---

### SAGA — compensating transaction

Luồng MQ pre-deduct stock Redis trước khi gửi Kafka (để reject sớm khi hết vé). Nhưng nếu consumer xử lý xong thì DB không đủ stock (race condition giữa nhiều consumer), cần hoàn lại Redis:

```java
boolean stockDecreased = tickerOrderDomainService.decreaseStockLevel1(ticketId, quantity);
if (!stockDecreased) {
    stockOrderCacheService.increaseStockCache(ticketId, quantity); // hoàn Redis
    orderQueueRepository.updateStatus(token, 2, null, "Hết vé");
    return;
}
```

---

## API (Prefix `/api/v1`)

```
# Ticket
GET    /ticket/active
GET    /ticket/{ticketId}
GET    /ticket/{ticketId}/detail/{detailId}
POST   /ticket                     (ADMIN)
PUT    /ticket/{ticketId}          (ADMIN)
PUT    /ticket/{ticketId}/active   (ADMIN)
PUT    /ticket/{ticketId}/inactive (ADMIN)
DELETE /ticket/{ticketId}          (ADMIN)

# Order
POST   /order/sync                 sync, Redis Lua + DB atomic update
POST   /order/async                   async qua Kafka, dùng cho flash sale thật
GET    /order/async/status/{token}    polling trạng thái đơn async
GET    /order/list                 list đơn theo user
GET    /order/list/page            cursor-based pagination
GET    /order/{orderNumber}
PUT    /order/{orderNumber}/cancel

# Payment
POST   /payment                    tạo URL thanh toán VNPay
GET    /payment/vnpay/ipn          webhook IPN từ VNPay
```

---

## Benchmark

### k6

```bash
# chạy mặc định — MQ (/api/v1/order/async)
k6 run benchmark/k6/flash-sale.js

# so sánh với Sync
k6 run benchmark/k6/flash-sale.js -e ENDPOINT=/api/v1/order/sync

# tuỳ chỉnh
k6 run benchmark/k6/flash-sale.js \
  -e TICKET_ID=23 \
  -e STOCK=1000 \
  -e TOTAL_USERS=2000 \
  -e VUS=500
```

Output (500 VUs, 100,000 requests, stock = 2000):
```
╔══════════════════════════════════════════════════════════╗
║            FLASH SALE BENCHMARK — RESULT                 ║
╠══════════════════════════════════════════════════════════╣
║  Endpoint       : /api/v1/order/async                    ║
║  Total Requests : 100000                                 ║
║  ✅ Đặt thành công  : 2000                               ║
║  🚫 Hết vé          : 98000                              ║
║  ❌ Lỗi server      : 0                                  ║
║  Throughput (RPS)   : 2394.2                             ║
║  Latency p95 (ms)   : 497                                ║
║  Latency p99 (ms)   : 1216                               ║
║  Oversell Check     : ✅ OK (2000 ≤ 2000)                ║
╚══════════════════════════════════════════════════════════╝
```

### JMeter

```
benchmark/jmeter/POST Order CAS.jmx
benchmark/jmeter/HTTP Request level 0.jmx
```

---

## Monitoring

| | |
|---|---|
| Grafana | http://localhost:3000 |
| Prometheus | http://localhost:9090 |
| Kibana | http://localhost:5601 |
| Kafka UI | http://localhost:8989 |
| Actuator | http://localhost:8080/api/v1/actuator/health |

`http.server.requests` — track p50/p95/p99, SLO buckets 100ms/500ms/1s/2s/5s
`hikaricp.connections.acquire` — DB pool pressure
Circuit Breaker state — `/api/v1/actuator/health`, metrics — `/api/v1/actuator/prometheus`

---

## Config nhanh (`application.yml`)

```yaml
server:
  port: 8080
  servlet:
    context-path: /api/v1
  tomcat:
    accept-count: 2000
    max-connections: 10000

spring:
  threads:
    virtual:
      enabled: true   # Java 25

  datasource:
    hikari:
      maximum-pool-size: 100

  kafka:
    bootstrap-servers: localhost:9094
    consumer:
      group-id: order-consumer-group

resilience4j:
  circuitbreaker:
    instances:
      checkRandom:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 5s
  ratelimiter:
    instances:
      backendA:
        limitForPeriod: 2
        limitRefreshPeriod: 10s
```
