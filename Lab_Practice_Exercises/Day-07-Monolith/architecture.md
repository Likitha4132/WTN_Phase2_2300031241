# Monolithic architecture
 ```mermaid
 flowchart LR
 UI[REST client] --> S[Student module]
 subgraph APP[One application / deployment]
 S[Student module] --> D[Department module]
 S --> C[Course module]
 M[Marks module] --> S
 M --> C
 end
 S --> DB[(Shared MySQL studentdb)]
 D --> DB
 C --> DB
 M --> DB
 ```
 | Monolith | Microservices |
 |---|---|
 | One deployment and shared DB | Independent deployments and databases |
 | In-process calls | HTTP and event-based communication |
 | Scale together | Scale each service independently |
 | Simple local debugging | Needs discovery, gateways, tracing and resilient communication |

