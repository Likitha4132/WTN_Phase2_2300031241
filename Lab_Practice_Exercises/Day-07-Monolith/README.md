# Day 07 — Monolith
 Roll number: 2300031241

 A single deployment with Student, Course, Marks and Department modules.

 ## Start
 Java 17 or 21 and Maven are required. Open Command Prompt in this folder.

Run database/setup.sql in MySQL Workbench first. Set environment variables (do not commit your password):
 ```cmd
 set "DB_USERNAME=root"
 set "DB_PASSWORD=YOUR_MYSQL_PASSWORD"
 mvnw.cmd spring-boot:run
 ```
 For a disposable local demo without MySQL:
 ```cmd
 mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
 ```
 The demo profile uses H2. For MySQL evidence, run SELECT * FROM students in Workbench after creating records.

## Test
Import requests.postman_collection.json; run the requests in order against http://localhost:8080. The create requests store IDs for later requests. First run uses fresh sample emails; clear the lab DB or change emails before rerunning. Expected status assertions are included. Follow screenshots/README.md.

## Unit + integration tests
```cmd
mvnw.cmd test
```

## API documentation
Open http://localhost:8080/swagger-ui.html and use Try it out to execute GET, POST, PUT and DELETE.

Read architecture.md for the module dependency diagram and comparison.
