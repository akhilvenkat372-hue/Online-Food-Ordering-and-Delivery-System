# Online Food Ordering & Delivery System

> **Wipro Individual Capstone Project** — End-to-end e-commerce / food ordering platform built as Spring Boot microservices with a React frontend, Apache Kafka event streaming, and JWT-based security.

| | |
|---|---|
| **Student** | Akhil Venkat |
| **Roll No.** | `__REPLACE WITH YOUR ROLL NUMBER__` |
| **Repository** | [github.com/akhilvenkat372-hue/Online-Food-Ordering-and-Delivery-System](https://github.com/akhilvenkat372-hue/Online-Food-Ordering-and-Delivery-System) |

---

## Architecture Overview

```
Browser (React SPA)
        │
   API Gateway (Spring Cloud Gateway)   ← JWT validation, routing
        │
        ├─► AuthService       :8081
        ├─► UserService       :8082
        ├─► ProductService    :8083
        ├─► CartService       :8084
        ├─► OrderService      :8085
        ├─► PaymentService    :8086
        ├─► InventoryService  :8087
        ├─► DeliveryService   :8088
        └─► NotificationService :8089

   Service Discovery (Eureka)    :8761
   Apache Kafka                   :9092
   MySQL                          :3306
```

### Kafka Event Flow

```
OrderService  ──order-created──►  DeliveryService   (auto-create delivery record)
                ──order-created──►  NotificationService
PaymentService  ──payment-processed──►  NotificationService
DeliveryService ──delivery-status──►  NotificationService
OrderService  ──inventory-reservation──►  InventoryService
OrderService  ──inventory-released──►    InventoryService
```

---

## Functional Modules

| # | Module | Service | Key Endpoints |
|---|--------|---------|---------------|
| 1 | Customer Registration & Login | `auth-service` | `POST /auth/register`, `POST /auth/login` |
| 2 | Product & Category Management | `product-service` | `POST /products`, `GET /products`, `POST /categories` |
| 3 | Product Search & Filtering | `product-service` | `GET /products?categoryId=&name=&minPrice=&maxPrice=` |
| 4 | Shopping Cart Management | `cart-service` | `POST /carts/{userId}`, `PATCH /carts/{userId}/{productId}` |
| 5 | Wishlist Management | `cart-service` | `POST /wishlists/{userId}`, `GET /wishlists/{userId}` |
| 6 | Order Placement | `order-service` | `POST /orders`, `GET /orders/user/{userId}` |
| 7 | Payment Processing | `payment-service` | `POST /payments`, `POST /payments/order/{id}/refund` |
| 8 | Inventory Management | `inventory-service` | `POST /inventory`, `POST /inventory/product/{id}/reserve` |
| 9 | Order Tracking & Reviews | `order-service` + `delivery-service` | `PATCH /orders/{id}/status`, `PATCH /deliveries/{orderNumber}/stage`, `POST /orders/{id}/review` |

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java | 17+ | JDK, not JRE |
| Maven | 3.8+ | Build tool |
| MySQL | 8.0 | Database |
| Apache Kafka | 3.x | KRaft mode preferred (no Zookeeper) |
| Node.js | 18+ | Frontend build |
| Docker + Docker Compose | latest | For infrastructure (optional) |

---

## Getting Started

### 1. Start infrastructure

```bash
# Option A: Docker (recommended)
docker compose up -d

# Option B: Local MySQL + Kafka
# Make sure MySQL is running on localhost:3306 with user root / password root
# Make sure Kafka is running on localhost:9092 (KRaft single-node)
```

### 2. Build and start backend services

```bash
# From the project root
./start-services.sh

# Or manually:
mvn clean install -DskipTests

# Start in this order (each in a separate terminal or background):
cd service-discovery   && mvn spring-boot:run &   # :8761
cd api-gateway         && mvn spring-boot:run &   # :8080
cd auth-service        && mvn spring-boot:run &   # :8081
cd user-service        && mvn spring-boot:run &   # :8082
cd product-service     && mvn spring-boot:run &   # :8083
cd cart-service        && mvn spring-boot:run &   # :8084
cd order-service       && mvn spring-boot:run &   # :8085
cd payment-service     && mvn spring-boot:run &   # :8086
cd inventory-service   && mvn spring-boot:run &   # :8087
cd delivery-service    && mvn spring-boot:run &   # :8088
cd notification-service&& mvn spring-boot:run &   # :8089
```

### 3. Seed initial data (optional but recommended)

After all services are up:

```sql
mysql -u root -p
source seed-data/seed.sql;
```

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
# → http://localhost:5173
```

The Vite dev server proxies all API calls to the gateway at `:8080`.

---

## Testing

### Unit tests (JUnit + Mockito)

```bash
# Run all tests
mvn test

# Run tests for a specific service
cd order-service && mvn test
```

| Service | Test Class | Tests |
|---------|-----------|-------|
| auth-service | `AuthServiceTest` | register, duplicate email, login success/failure |
| product-service | `ProductServiceTest` | create, unknown category, findById, update |
| order-service | `OrderServiceTest` | place order, empty items, update status, add review |
| cart-service | `CartServiceTest` | add, increment, update qty, clear, total |
| payment-service | `PaymentServiceTest` | card success/failure, COD, refund |
| delivery-service | `DeliveryServiceTest` | assign, update stage, mark completed |

### API tests via Swagger UI

Each service exposes Swagger at:

```
http://localhost:8081/swagger-ui.html   (auth)
http://localhost:8083/swagger-ui.html   (product)
http://localhost:8085/swagger-ui.html   (order)
...
```

### Case Study Walkthrough

To demonstrate the full customer journey:

```bash
# 1. Register a customer
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"venka@example.com","password":"secret123","name":"Venka"}'
# → capture the "token" and "userId" from the response

# 2. Add 3 products to cart
TOKEN="<your-jwt>"
UID=1

for PROD_ID in 1 3 7; do
  curl -X POST http://localhost:8080/carts/$UID \
    -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
    -d "{\"productId\":$PROD_ID,\"quantity\":2,\"productName\":\"Product $PROD_ID\",\"price\":99.00}"
done

# 3. Place an order
curl -X POST http://localhost:8080/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"userId\":$UID,\"address\":\"123 Main St\",\"city\":\"Mumbai\",\"items\":[
    {\"productId\":1,\"productName\":\"Classic Cheeseburger\",\"unitPrice\":199.00,\"quantity\":1},
    {\"productId\":3,\"productName\":\"Paneer Tikka Masala\",\"unitPrice\":249.00,\"quantity\":1},
    {\"productId\":7,\"productName\":\"Classic Fries\",\"unitPrice\":89.00,\"quantity\":2}
  ]}"
# → captures the order id and orderNumber

# 4. Process payment (COD)
ORDER_ID=<order-id>
curl -X POST http://localhost:8080/payments \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"orderId\":$ORDER_ID,\"userId\":$UID,\"amount\":626.00,\"method\":\"CASH_ON_DELIVERY\"}"

# 5. Track delivery (admin/partner actions)
ORDER_NUM=<order-number>
curl -X PATCH "http://localhost:8080/deliveries/$ORDER_NUM/stage?stage=IN_TRANSIT" \
  -H "Authorization: Bearer $TOKEN"
curl -X PATCH "http://localhost:8080/deliveries/$ORDER_NUM/stage?stage=OUT_FOR_DELIVERY" \
  -H "Authorization: Bearer $TOKEN"
curl -X PATCH "http://localhost:8080/deliveries/$ORDER_NUM/complete" \
  -H "Authorization: Bearer $TOKEN"

# 6. Add a review
curl -X POST "http://localhost:8080/orders/$ORDER_ID/review" \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"productId\":1,\"rating\":5,\"comment\":\"Amazing burger!\",\"userId\":$UID}"
```

---

## Project Structure

```
food-ordering-system/
├── pom.xml                          # Parent POM (Spring Boot 3.2.4, Java 17)
├── docker-compose.yml               # MySQL + Kafka infrastructure
├── start-services.sh                # One-liner to start all services
├── seed-data/
│   └── seed.sql                    # Categories, products, stock records
│
├── common/                         # Shared library
│   ├── exception/                  #   GlobalExceptionHandler, ApiError, etc.
│   ├── security/                   #   JwtUtil, JwtAuthFilter
│   └── kafka/                      #   KafkaTopics, KafkaConfig, KafkaEventPublisher
│
├── service-discovery/              # Eureka Server (:8761)
├── api-gateway/                    # Spring Cloud Gateway + JWT filter (:8080)
│
├── auth-service/                   # :8081 — register, login, JWT issuance
├── user-service/                   # :8082 — user profiles, RBAC
├── product-service/                # :8083 — products, categories, search
├── cart-service/                   # :8084 — shopping cart, wishlist
├── order-service/                  # :8085 — orders, reviews, Kafka producer
├── payment-service/                # :8086 — payments, refunds, Kafka producer
├── inventory-service/              # :8087 — stock, reservation, Kafka consumer
├── delivery-service/               # :8088 — delivery tracking, Kafka consumer
├── notification-service/           # :8089 — user notifications, Kafka consumer
│
└── frontend/                       # React + TypeScript + Vite SPA
    ├── src/
    │   ├── api.ts                  # Axios client (all service endpoints)
    │   ├── store.ts                # Zustand global state (auth, cart, orders)
    │   ├── App.tsx                 # Router + protected routes
    │   ├── components/
    │   │   └── Navbar.tsx
    │   └── pages/
    │       ├── LoginPage.tsx
    │       ├── RegisterPage.tsx
    │       ├── ProductsPage.tsx    # Browse, search, filter, add to cart
    │       ├── CartPage.tsx        # View/edit cart
    │       ├── CheckoutPage.tsx    # Address + payment form
    │       ├── OrdersPage.tsx      # Order history
    │       ├── OrderDetailPage.tsx # Status timeline, delivery, reviews
    │       └── AdminDashboard.tsx  # Admin panel (deliveries, products, stock)
    ├── package.json
    ├── vite.config.ts              # Dev proxy → gateway :8080
    └── tsconfig.json
```

---

## Key Technologies

| Layer | Technology |
|-------|-----------|
| Frontend | React 18, TypeScript, Vite, Zustand, Axios, React Router v6 |
| Backend | Spring Boot 3.2, Spring Cloud (Gateway, Eureka, Netflix) |
| Security | Spring Security, JWT (jjwt 0.12), RBAC (CUSTOMER / ADMIN) |
| Database | MySQL 8, Spring Data JPA / Hibernate |
| Messaging | Apache Kafka (KRaft), Spring Kafka |
| API Docs | Springdoc OpenAPI (Swagger UI per service) |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Build | Maven multi-module |
| Infra | Docker Compose (MySQL + Kafka) |

---

## Environment Variables / Configuration

All services use `application.yml` with sensible defaults for local development.
To use different credentials, override via environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://myhost:3306/auth_db
export SPRING_DATASOURCE_USERNAME=myuser
export SPRING_DATASOURCE_PASSWORD=mypassword
export SPRING_KAFKA_BOOTSTRAP_SERVERS=mykafka:9092
export JWT_SECRET=my-production-secret-key-at-least-32-chars
```

---

## License

Individual Capstone Project — Wipro (2025–26 academic cycle).
Built as part of the Software Engineering Programme.
#   O n l i n e - F o o d - O r d e r i n g - a n d - D e l i v e r y - S y s t e m  
 