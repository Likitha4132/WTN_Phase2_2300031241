# Student services
 ```mermaid
 flowchart LR
 Client --> Student[Student Service]
 Client --> Course[Course Service]
 Client --> Marks[Marks Service]
 Student --> SDB[(Student schema)]
 Course --> CDB[(Course schema)]
 Marks --> MDB[(Marks schema)]


 ```
 The databases are separated. Service names are registered in Eureka when enabled.

