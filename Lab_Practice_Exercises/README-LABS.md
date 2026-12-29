# Day-wise lab index and verification
Roll number: 2300031241

Every source folder contains the implementation, local setup instructions and an output-evidence location. The main database configuration is MySQL; live HTTP checks were performed with H2 demo where applicable. Compiled backend sources using a temporary JDK and available dependency jars; fresh Maven builds were blocked by dependency-download TLS errors. React/Angular dependency installation and Chromium execution were also blocked by the workspace environment. Their full framework builds and browser screenshots must therefore be completed locally. Do not present syntax checks, mocked tests or rendered transcripts as live Postman/MySQL/Eureka/Kafka/browser screenshots.

| Day | Topic | Verification status | Output PNGs included |
|---|---|---|---:|
| 01 | Spring REST | 6/6 live HTTP checks passed (in-memory service) | 6 |
| 02 | Spring Data JPA | 11/11 live HTTP checks passed (H2 demo) | 11 |
| 03 | JPA Advanced | 19/19 live HTTP checks passed (H2 demo) | 19 |
| 04 | Exception Handling | 28/28 live HTTP checks passed (H2 demo) | 28 |
| 05 | Spring Testing | 28/28 live HTTP checks passed (H2 demo); 5 JUnit tests passed | 29 |
| 06 | OpenAPI | 29/29 live HTTP checks passed (H2 demo) | 29 |
| 07 | Monolith | 31/31 live HTTP checks passed (H2 demo) | 31 |
| 08 | Microservices | 12/12 live HTTP checks passed (H2 demo, independent services) | 12 |
| 09 | Eureka Feign | 1 isolated test(s) passed; Mocked Feign client delegation; Eureka registration not run | 1 |
| 10 | API Gateway | 1 isolated test(s) passed; Gateway configuration test; live gateway/discovery routing not run | 1 |
| 11 | Resilience4J | 1 isolated test(s) passed; Real Resilience4J state transitions with simulated Course Service failure | 1 |
| 12 | Kafka | 2 isolated test(s) passed; Kafka publish/consume unit tests with mocked KafkaTemplate/repository; broker not run | 2 |
| 13 | Backend Mini Project | 2 isolated test(s) passed; StudentService Mockito unit tests; integrated infrastructure not run | 1 |
| 14 | React Setup | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 15 | React Components | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 16 | React Props State | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 17 | React Events Refs Lifecycle | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 18 | React Forms | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 19 | React HOC Render Props | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 20 | React Context Router | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 21 | React Routing NodeJS | Source syntax checked; frontend build/browser screenshots require local npm dependencies; Node HTTP + stream endpoints verified | 1 |
| 22 | React Backend Integration | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 23 | TypeScript | TypeScript type check passed (local TypeScript 6.0.3); Node program executed successfully | 1 |
| 24 | Angular CLI | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 25 | Angular Data Binding | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 26 | Angular Directives Pipes | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 27 | Angular Component Communication | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 28 | Angular Lifecycle | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 29 | Angular Services DI | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 30 | Angular Routing REST | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 31 | Angular Forms | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |
| 32 | Angular Material Evaluation | Source syntax checked; frontend build/browser screenshots require local npm dependencies | 0 |

For actual missing browser screenshots, follow _Verification_Tools/README.md. For MySQL, Eureka and Kafka demonstrations, use the relevant day README.
