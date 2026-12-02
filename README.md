# Maid Booking Service

Java 17, Spring Boot 3, Maven. In-memory backend for home services.

## Run

Requires JDK 17+ and Maven 3.6+. From the project directory:

```sh
mvn clean test
mvn spring-boot:run
```

The server listens on port 8080. Alternatively run `mvn clean package` and `java -jar target/maid-booking-1.0.0.jar`.

## API walkthrough

Use dates in the future and within the maid's availability. All timestamps are UTC ISO-8601. Replace placeholders with IDs returned by earlier requests.

```sh
curl -X POST localhost:8080/maids -H 'Content-Type: application/json' -d '{"name":"Asha","locality":"Indiranagar","skills":["cleaning","cooking"],"gender":"female","rating":4.5,"hourlyPrice":200,"availability":[{"start":"2030-01-01T00:00:00Z","end":"2030-04-01T00:00:00Z"}]}'

curl 'localhost:8080/maids?start=2030-01-02T09:00:00Z&end=2030-01-02T10:00:00Z&locality=Indiranagar&serviceType=cleaning&minRating=4'

curl -X POST localhost:8080/bookings -H 'Content-Type: application/json' -d '{"maidId":"MAID_ID","customerId":"customer-1","service":"cleaning","type":"SCHEDULED","start":"2030-01-02T09:00:00Z","durationMinutes":60}'

curl -X POST localhost:8080/bookings/BOOKING_ID/occurrences/OCCURRENCE_ID/pay -H 'Content-Type: application/json' -d '{"method":"UPI"}'

curl localhost:8080/bookings/BOOKING_ID
curl -X POST localhost:8080/bookings/BOOKING_ID/occurrences/OCCURRENCE_ID/cancel
curl -X POST localhost:8080/bookings/BOOKING_ID/cancel
```

For INSTANT omit start. For RECURRING provide start, durationMinutes, repeatWeeks (1 to 12), and days such as `["MONDAY","WEDNESDAY"]`. Weeks are consecutive seven-day periods starting from the supplied date. Search additionally accepts maxPrice, gender and skills (comma-separated).

## Design

- Domain records are immutable. Slot uses half-open intervals [start,end), so adjacent bookings are allowed.
- Booking strategies generate slots; the service validates and reserves all occurrences atomically under a per-maid lock. The same lock coordinates discovery, payment and cancellation. Discovery is a point-in-time result; booking rechecks availability.
- Repository contracts isolate storage. Concurrent maps hold immutable snapshots. The lock is process-local, not a distributed transaction.
- Payment methods and refund policy are injected. Each occurrence has its own state, charge reference and refund. Repeated payment with the same method and repeated cancellation are idempotent in memory. The mock gateway always succeeds.
- Search filters are separate predicates; adding a new criterion requires extending the request and registering a predicate, not rewriting matching logic.

## Assumptions and limitations

Availability is supplied as explicit windows; one window must fully cover a requested slot. No recurring availability calendar or window merging. One service per booking; one maid serves one customer at a time. Recurrence uses UTC and is bounded to 12 weeks. Pricing is hourly in INR, rounded to two decimals. Unpaid reservations block inventory until cancellation or their end; no hold expiry job. Payment and cancellation are allowed before the occurrence ends, including while in progress, to support instant booking. A paid cancellation refunds 100% at least 24 hours before start, otherwise 50%; unpaid cancellation refunds zero. Series cancellation skips ended occurrences. Data is lost on restart. No customer authentication, real payment processing, or distributed consistency. For a real gateway, use durable payment idempotency and refund state, avoid external calls while holding inventory locks, and reconcile gateway failures. A production database should enforce non-overlapping reservations transactionally.

## Tests

Tests cover overlap, discovery after cancellation, payment retries, refunds, recurring cancellation, atomic recurring reservation and competing booking requests.

The framework-independent Java sources were compiled with `javac --release 17`. Maven was unavailable in the generation environment, so the full Spring Boot build and JUnit suite have not been executed there.
