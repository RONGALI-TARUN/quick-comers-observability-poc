Quick start for the scaffolded observability project

Prerequisites (local machine):
- Java 11
- Maven
- Docker & Docker Compose

Build locally (from workspace root):

```bash
mvn -f pom.xml -DskipTests clean package
```

Run the observability stack and order service with Docker Compose:

```bash
docker-compose up -d
cd order-service
mvn -DskipTests package
java -jar target/order-service-1.0.0.jar
```

Notes:
- This environment does not have `mvn` available (the build attempt failed here). Run the above commands on your local machine.
- Files added in this workspace:
  - `pom.xml` (parent)
  - `observability-core/` (core OpenTelemetry beans, filter, interceptor, metrics)
  - `order-service/` (Spring Boot app, controller, service, DTOs, Dockerfile)
  - `docker-compose.yml`, `prometheus.yml`

If you want, I can update `readme.md` to include these quick-start steps directly. Would you like that? 
