# Idempotent Transaction Processing Service

Spring Boot project for the FDE practical assessment.

## Features
- Batch transaction API
- Validation
- Idempotency using transactionId and requestId
- Duplicate detection
- Background processing using in-memory BlockingQueue
- Background worker thread
- Out-of-order sequence handling
- Retry mechanism
- Transaction lifecycle states
- Processing summary API
- Logging
- Unit tests
- Swagger/OpenAPI

## Run
```bash
mvn clean install
mvn spring-boot:run
```

## API
```text
POST http://localhost:8080/api/transactions/process
GET  http://localhost:8080/api/transactions/summary
Swagger: http://localhost:8080/swagger-ui/index.html
```

## Sample Request
```json
[
  {"transactionId":"TXN-2002","requestId":"REQ-2","accountId":"ACC-101","transactionType":"DEBIT","amount":50,"currency":"INR","sequenceNumber":2,"simulateFailure":false},
  {"transactionId":"TXN-2001","requestId":"REQ-1","accountId":"ACC-101","transactionType":"CREDIT","amount":100,"currency":"INR","sequenceNumber":1,"simulateFailure":false},
  {"transactionId":"TXN-2002","requestId":"REQ-2-DUP","accountId":"ACC-101","transactionType":"DEBIT","amount":50,"currency":"INR","sequenceNumber":2,"simulateFailure":false},
  {"transactionId":"TXN-2004","requestId":"REQ-4","accountId":"ACC-102","transactionType":"DEBIT","amount":-10,"currency":"INR","sequenceNumber":1,"simulateFailure":false},
  {"transactionId":"TXN-2005","requestId":"REQ-5","accountId":"ACC-103","transactionType":"CREDIT","amount":500,"currency":"INR","sequenceNumber":1,"simulateFailure":true}
]
```

## Design
Client -> Controller -> Validation -> Idempotency -> Queue -> Background Worker -> Retry -> Repository -> Summary

## Idempotency
Before accepting a transaction, the service checks transactionId and requestId. If either already exists, it returns DUPLICATE and does not enqueue/process again.

## Out-of-order handling
Per account, the service keeps last processed sequence. If expected sequence is missing, later transactions are stored as PENDING_OUT_OF_ORDER.

## Retry
Retry count is configurable using `transaction.max-retry-count`. Transient failure is simulated by `simulateFailure=true`.

## Production improvements
- Replace in-memory map with MySQL/PostgreSQL.
- Replace in-memory queue with Kafka/RabbitMQ/AWS SQS.
- Add distributed lock for multi-instance deployment.
- Add Prometheus/Grafana dashboards.
- Add JWT security and audit trail.
- Containerize using Docker and deploy on Kubernetes.

## AI Assistance
AI was used to create the initial project structure, code templates, test scenarios, documentation, and diagrams. Business rules, idempotency strategy, validation behavior, and final review should be manually verified before submission.
