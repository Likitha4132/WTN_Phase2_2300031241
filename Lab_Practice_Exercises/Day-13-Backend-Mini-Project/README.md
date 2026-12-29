# Day 13 — Backend Mini Project
 Roll number 2300031241

 Independent Spring Boot applications: student-service (8081), course-service (8082), marks-service (8083).

The discovery server runs on 8761. All three clients register with Eureka. Student Service uses OpenFeign and Spring Cloud LoadBalancer to reach Course Service.

Gateway runs on 8080 and forwards /api/students, /api/courses and /api/marks to registered service names. Compare a direct request on 8081 with a gateway request on 8080.

## Configure and start
Use JDK 17 or 21. Run database/setup.sql in local MySQL. Set DB_USERNAME and DB_PASSWORD in each Command Prompt; never commit passwords. Build all modules:
```cmd
mvnw.cmd clean package
```
Run each module in a separate terminal from this day folder, in this order:

```cmd
java -jar eureka-server\target\discovery-server-1.0.0.jar
```

```cmd
java -jar course-service\target\course-service-1.0.0.jar
```

```cmd
java -jar marks-service\target\marks-service-1.0.0.jar
```

```cmd
java -jar student-service\target\student-service-1.0.0.jar
```

```cmd
java -jar api-gateway\target\api-gateway-1.0.0.jar
```

For a disposable H2 demo, set SPRING_PROFILES_ACTIVE=demo for database-backed services. Demo mode does not verify MySQL. Use a fresh local DB or different sample emails on repeated runs. Do not run multiple lab days simultaneously because ports are reused.

Open http://localhost:8761 and wait for all three applications to appear as UP before testing Feign or Gateway.

## Circuit breaker exercise
Create a student and call GET /api/students/{id}/courses. Stop Course Service and call three times; inspect GET /api/students/course-breaker on Student Service. The 3-call, 50% threshold opens the circuit, fallback returns an empty courses list with fallback:true. Wait 5 seconds to observe HALF_OPEN, restart Course Service and call again once Eureka sees it as UP, then verify CLOSED.

## Kafka exercise
Before starting services, start Kafka with docker compose up -d kafka (or your own local broker). If using containerized MySQL as well, start mysql and set its matching DB_PASSWORD. Execute create-topic.cmd. Register a student and inspect Student Service producer logs, Marks Service consumer logs and GET /api/marks/events; allow time for asynchronous delivery. The event is recorded with student ID as a primary key so duplicate delivery is idempotent. KAFKA_ENABLED=false permits a CRUD-only demo, which must not be described as Kafka verification.

Swagger: http://localhost:8081/swagger-ui/index.html; tests: mvnw.cmd test. See genai-evaluation.md and architecture.md.

## API testing
Import requests.postman_collection.json and run in order. It stores generated IDs. View expected statuses in the collection. Capture genuine outputs locally where external service infrastructure is required.
