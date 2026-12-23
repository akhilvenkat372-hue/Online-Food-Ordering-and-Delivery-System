#!/usr/bin/env bash
# Start all backend services in order.
# Prerequisites:
#   - MySQL running on localhost:3306 (root/root)
#   - Kafka running on localhost:9092
#   - Maven and Java 17 installed

set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

echo "==> Building all services..."
mvn -q clean install -DskipTests

echo "==> Starting service-discovery (port 8761)..."
cd "$ROOT/service-discovery"
mvn spring-boot:run &
PID_DISCOVERY=$!
cd "$ROOT"
sleep 5

echo "==> Starting api-gateway (port 8080)..."
cd "$ROOT/api-gateway"
mvn spring-boot:run &
PID_GATEWAY=$!
cd "$ROOT"

for svc in auth-service user-service product-service cart-service order-service payment-service inventory-service delivery-service notification-service; do
  echo "==> Starting $svc ..."
  cd "$ROOT/$svc"
  mvn spring-boot:run &
  cd "$ROOT"
  sleep 3
done

echo ""
echo "All services started."
echo ""
echo "API Gateway:       http://localhost:8080"
echo "Eureka Dashboard:  http://localhost:8761"
echo "Swagger UI (per service):"
echo "  auth:          http://localhost:8081/swagger-ui.html"
echo "  user:          http://localhost:8082/swagger-ui.html"
echo "  product:       http://localhost:8083/swagger-ui.html"
echo "  cart:          http://localhost:8084/swagger-ui.html"
echo "  order:         http://localhost:8085/swagger-ui.html"
echo "  payment:       http://localhost:8086/swagger-ui.html"
echo "  inventory:     http://localhost:8087/swagger-ui.html"
echo "  delivery:      http://localhost:8088/swagger-ui.html"
echo "  notification:  http://localhost:8089/swagger-ui.html"
echo ""
echo "To stop all services: kill $(jobs -p | tr '\n' ' ')"
