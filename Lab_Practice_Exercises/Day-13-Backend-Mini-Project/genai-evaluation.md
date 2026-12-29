# GenAI and backend evaluation
 ## Sample generated REST test cases
 | Scenario | Expected |
 |---|---|
 | POST valid student | 201 |
 | GET unknown ID | 404 |
 | POST marks outside 0–100 | 400 |
 | GET student after deletion | 404 |
 | Stop course service and repeat calls | Circuit breaker fallback |
 | Register student with Kafka available | Marks consumer records registration event |
 ## Exception troubleshooting
 A connection refusal usually indicates a stopped MySQL/Kafka/service process, wrong host or port, or a firewall. Check service logs, configuration and health. A duplicate email conflict should return a controlled 409 in the exception lab; do not retry invalid data unchanged.
 ## SQL examples
 See database/verification.sql. Run after creating records, compare returned rows against API output.
 ## Code review
 The lab service classes use constructor injection and separated repositories. Improvements for production include DTO-based validation, unique business keys, schema migrations, transactional outbox for Kafka, retry policy, centralized logging, JWT authentication, and integration tests with real containers.

