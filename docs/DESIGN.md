# Design Notes

## Architecture
REST API accepts batch input and immediately queues valid, unique records. A background worker processes the queue.

## State lifecycle
RECEIVED -> QUEUED -> PROCESSING -> PROCESSED
Failure path: PROCESSING -> RETRY_PENDING -> PROCESSING -> FAILED
Duplicate path: DUPLICATE
Out-of-order path: PENDING_OUT_OF_ORDER

## Assumptions
- In-memory storage is acceptable for assessment.
- One worker thread simulates background processing.
- Sequence ordering is per accountId.
- Retry failure is simulated.
