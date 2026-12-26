# CineReserve – Movie Seat Reservation System

React + Spring Boot + MySQL implementation for the Full Stack practical assessment.

## Requirements
- Java 17 or newer
- Maven 3.9+
- Node.js 18+
- MySQL 8+

## 1. Database setup
Start MySQL and run `database/schema.sql` in MySQL Workbench or the MySQL command line. The backend uses `movie_reservation`.

## 2. Start backend (PowerShell)
Open a terminal in `backend` and set your own MySQL root password (do not commit it):

```powershell
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
```

Backend: `http://localhost:8080`. On startup, two demo movies are created if missing, each with 20 seats. Their showtimes are initialized to future date-times so the start-time rule can be demonstrated.

## 3. Start frontend
Open a second terminal in `frontend`:

```powershell
npm.cmd install
npm.cmd run dev
```

Frontend: `http://localhost:5173`. Keep both terminals open.

## REST API
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/movies` | List movies |
| GET | `/api/movies/{movieId}/seats` | Get seat availability |
| POST | `/api/bookings` | Reserve seats |
| GET | `/api/bookings/{bookingId}` | Get booking details |
| PUT | `/api/bookings/{bookingId}/cancel` | Cancel a confirmed booking |
| GET | `/api/users/{userId}/bookings` | History by user ID |
| GET | `/api/users/by-name/{name}/bookings` | Demo UI history by customer name |

Example booking request:
```json
{ "movieId": 1, "userName": "Sanjay", "seats": ["A1", "A2"] }
```
Send an `Idempotency-Key` header (unique UUID per logical booking request). The React UI generates and retains a key for the pending submission to prevent duplicate reservations on retry/refresh.

## Business rules and safeguards
- ₹150 per seat.
- 15% discount for bookings of 4 or more seats.
- Maximum 6 seats; invalid and duplicate seat identifiers are rejected.
- Already-booked seats are rejected.
- Seat rows are acquired with pessimistic write locks inside a transaction, so concurrent requests for the same seats cannot both succeed.
- Booking creation supports an idempotency key with a database unique constraint. Repeated requests with the same key return the original booking.
- Cancellation locks the booking row and seat rows, rejects repeat cancellation, marks the booking CANCELLED and releases seats in one transaction.
- ISO date-time showtimes are checked against the current server time.

## Postman testing suggestions
Import `postman/MovieReservation.postman_collection.json`. Test a successful booking, then attempt the same seats again (expect HTTP 409); retrieve the booking; cancel it; verify seats become AVAILABLE; cancel again (expect HTTP 409). For duplicate submission, repeat the same POST with the same `Idempotency-Key`. For concurrency, send two booking requests for the same movie/seat at the same time; only one should be confirmed.

## Important assessment notes
This is a practical-exam demo, not a production ticketing service. The name-based history route is a demo identity mechanism, not authentication. For production, add authenticated accounts, proper money types (`DECIMAL`/`BigDecimal`), rate limiting, auditing and deployment configuration. Verify the APIs and screenshots in your own environment before submission.
