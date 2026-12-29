# Student services
 ```mermaid
 flowchart LR
 Client --> Gateway[API Gateway]
 Gateway --> Student[Student Service]
 Gateway --> Course[Course Service]
 Gateway --> Marks[Marks Service]
 Student --> SDB[(Student schema)]
 Course --> CDB[(Course schema)]
 Marks --> MDB[(Marks schema)]
 Eureka[Discovery Server] -. registration .- Student
 Eureka -. registration .- Course
 Eureka -. registration .- Marks
 Student -->|OpenFeign| Course

 ```
 The databases are separated. Service names are registered in Eureka when enabled.

