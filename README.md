# Concurrent Machine Events Ingestion System

A production-grade, thread-safe Spring Boot backend for ingesting machine events with strict concurrency controls.

## 🚀 Key Features

- **Concurrent Ingestion**: Handles parallel batches safe from race conditions.
- **Deduplication**: "Newer receivedTime wins" strategy.
- **Optimistic Locking**: Uses JPA `@Version` to handle update races safely.
- **Performance**: Optimized transaction boundaries and batch processing.

## 🏗 Architecture & Concurrency Strategy

### 1. The "Insert vs Update" Race
When multiple threads try to insert the same `eventId` simultaneously:
- **Strategy**: We rely on the Database **Unique Constraint** on `eventId`.
- **Mechanism**: 
    1. Try `saveAndFlush()` (Insert).
    2. If `DataIntegrityViolationException` occurs (someone beat us), catch it.
    3. Retry logic then switches to the **Update** path.
- **Why**: This avoids "check-then-act" bugs where two threads both see "empty" and both try to insert.

### 2. The "Update vs Update" Race
When multiple threads try to update the same existing event:
- **Strategy**: **Optimistic Locking** using `@Version`.
- **Mechanism**:
    1. Read event (gets `version=1`).
    2. Logic checks `receivedTime` to decide if update is needed.
    3. Write event (where `version=1`).
    4. If DB has `version=2` (another thread updated it), Hibernate throws `OptimisticLockingFailureException`.
    5. We catch this exception and **Retry** the entire operation (Read-Modify-Write) up to 3 times.

### 3. Transaction Boundaries
- We deliberately use **granular transactions** (`REQUIRES_NEW` via `attemptUpsert`) inside the retry loop.
- This ensures that a failed attempt doesn't poison the Hibernate Session or the entire Batch Transaction.
- This allows partial success in a batch (a single event failure does not rollback 1000 other events).

## 🧪 Testing
Run the provided `ConcurrencyTest` to verify race conditions:
```bash
mvn test
```
The tests use `ExecutorService` and `CountDownLatch` to blast the system with parallel requests, proving:
- Zero duplicate rows created.
- Consistent counters.
- Correct "Winning" update persists.

## 📊 Monitoring
- `POST /events/batch`: Ingest events.
- `GET /stats`: Real-time statistics.
- `GET /stats/top-defect-lines`: Top defect sources.
