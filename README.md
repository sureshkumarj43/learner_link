# Hotel Management System — Spring Boot REST API

A layered (Controller → Service → Repository) REST backend for managing hotel
rooms, guests, bookings, and billing.

## Stack
- Java 17
- Spring Boot 3.2 (Web, Data JPA, Validation)
- H2 (in-memory, default) / MySQL (production profile)
- Maven
- JUnit 5 + Mockito + AssertJ

## Features
- **Rooms** — CRUD, filter by status.
- **Guests** — CRUD with unique-email enforcement.
- **Bookings** — booking engine that enforces date-overlap and room-availability
  rules (a room can't be double-booked for overlapping dates, and can't be
  booked while under maintenance); status transitions (`CONFIRMED` →
  `CHECKED_IN` → `CHECKED_OUT` / `CANCELLED`) automatically free up the room.
- **Invoices** — auto-generated from stay duration × nightly rate whenever a
  booking is created or updated; status tracked (`UNPAID` / `PAID` / `CANCELLED`).
- **Global exception handling** — every error (not-found, conflict, validation)
  returns a structured JSON `ErrorResponse` instead of a stack trace.
- **Bean Validation** on all incoming request DTOs.

## Running it

```bash
mvn spring-boot:run
```

The app boots on an in-memory H2 database by default — no setup required.
Browse `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:hoteldb`) to
inspect the schema.

To run against MySQL instead:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

(edit `src/main/resources/application-mysql.properties` with your DB
credentials first, and make sure a MySQL server is running locally).

## Running tests

```bash
mvn test
```

## API overview

| Resource | Endpoints |
|---|---|
| Rooms | `POST /api/rooms`, `GET /api/rooms`, `GET /api/rooms?status=`, `GET /api/rooms/{id}`, `PUT /api/rooms/{id}`, `DELETE /api/rooms/{id}` |
| Guests | `POST /api/guests`, `GET /api/guests`, `GET /api/guests/{id}`, `PUT /api/guests/{id}`, `DELETE /api/guests/{id}` |
| Bookings | `POST /api/bookings`, `GET /api/bookings`, `GET /api/bookings?guestId=`/`?roomId=`, `GET /api/bookings/{id}`, `PUT /api/bookings/{id}`, `PATCH /api/bookings/{id}/status`, `DELETE /api/bookings/{id}` |
| Invoices | `GET /api/invoices`, `GET /api/invoices/{id}`, `GET /api/invoices/booking/{bookingId}`, `PATCH /api/invoices/{id}/status` |

### Example: create a booking

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
        "roomId": 1,
        "guestId": 1,
        "checkInDate": "2026-09-10",
        "checkOutDate": "2026-09-13",
        "numberOfGuests": 2
      }'
```

This creates the booking, marks the room `OCCUPIED`, and auto-generates an
invoice for 3 nights × the room's nightly rate.
