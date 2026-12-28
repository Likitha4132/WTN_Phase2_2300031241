# BusRise — Online Bus Ticket Reservation System

**Capstone Project 14 | Roll Number: 2300031241**

BusRise is a full-stack academic application that enables passengers to search buses, select available seats, pay in a sandbox, download e-tickets, cancel bookings and view refund and booking history. An administrator manages buses, operators, routes and schedules.

## 1. Technology stack

- **Frontend:** HTML5, CSS3, vanilla JavaScript (Fetch API), responsive layout.
- **Backend:** Java 17+, Spring Boot 3.5.0, REST controllers, Maven multi-module build.
- **Database:** H2 file-backed database through Spring JDBC. Each service owns a separate database file; its records are stored in a document-style table containing an ID, collection name and JSON payload.
- **Security:** Signed HS256 session tokens, salt + PBKDF2 password hashing, passenger ownership checks, admin role checks, internal service key; services listen on loopback.
- **Deployment:** Source repository on GitHub; GitHub Actions builds and executes integration tests. The gateway serves the frontend and forwards API requests to the microservices.

No Node.js, npm, MySQL or external payment account is required.

## 2. Run locally (Windows — recommended)

1. Install a **full JDK 17 or 21** (not just a JRE). Ensure `java -version` and `javac -version` work. Maven 3.9+ is recommended; the included Maven wrapper can download Maven for you on first use.
2. Open PowerShell in the repository root, then run:

```powershell
cd Capstone_Project\Backend
powershell -ExecutionPolicy Bypass -File .\start.ps1
```

3. Wait until the terminal says **BusRise is running at http://localhost:8080**.
4. Open [http://localhost:8080](http://localhost:8080) in your browser.
5. Press Ctrl+C in the terminal to stop all applications. The database is saved under `Backend/runtime/` and is automatically reopened next time.

The first build needs internet access for Maven dependencies. Allow ports **8080–8087** and enough memory to run eight small Java processes. If the build succeeds but a service fails to start, check `Backend/runtime/logs/`.

**Linux/macOS or Git Bash:** from `Capstone_Project/Backend`, run `bash start.sh` (uses Java, Maven/Maven wrapper, curl).

**Only build:** from Backend, run `mvn clean package` (or `.\mvnw.cmd clean package` on Windows). The script supports `-SkipBuild` on PowerShell and `--skip-build` on Bash to run previously compiled jars. The gateway copies the Frontend files into its executable jar during the Maven build. Rebuild after changing HTML, CSS or JavaScript.

**IDE:** Open `Backend/pom.xml` as a Maven project in IntelliJ IDEA or Spring Tools Suite. You can run the eight `*Application.java` main classes individually. Use the same working directory for all modules, then navigate to the gateway.

## 3. Demo accounts

| Role | Email | Password |
|---|---|---|
| Passenger | passenger@busrise.test | Passenger@123 |
| Administrator | admin@busrise.test | Admin@123 |

You can also create your own passenger account. The sign-in screen has shortcuts for these two test accounts. These are **demo-only accounts**; do not use real passwords or credit card/UPI details.

## 4. Case study: Vijayawada to Hyderabad

1. Open BusRise. The home search defaults to Vijayawada → Hyderabad and tomorrow's date.
2. Search buses and compare fare, journey time, operator, bus type and remaining seats.
3. Click **Select seats**. Select a free seat (up to six per reservation).
4. Sign in or register. Fill passenger name and contact number.
5. Choose a simulated payment method (UPI, card, or net banking) and click **Confirm and pay**.
6. A confirmed booking ID / PNR appears. Download the PDF **e-ticket**.
7. Go to **My bookings** to see the confirmation, tickets and previous bookings.
8. Cancel a confirmed reservation before departure. A full simulated refund is recorded, and the seats are released. Check the update under Notifications.

Use **Test payment failure** to demonstrate that a failed payment does not permanently reserve a seat. Select a fresh date to compare other passengers' seat reservations.

## 5. Architecture

The browser only calls the gateway on port 8080. Each domain service is its own Spring Boot application and H2 database.

```mermaid
flowchart TD
    UI[Browser frontend] --> GW[GatewayService :8080]
    GW --> A[AuthService :8081]
    GW --> P[PassengerService :8082]
    GW --> B[BusService :8083]
    GW --> R[RouteService :8084]
    GW --> K[BookingService :8085]
    GW --> N[NotificationService :8087]
    R --> B
    R --> K
    K --> R
    K --> PAY[PaymentService :8086]
    K --> N
```

| Service | Responsibility |
|---|---|
| AuthService | Registration, login, password hashing, signed session tokens |
| PassengerService | Passenger profile management |
| BusService | Bus capacity, type, operator details and activation |
| RouteService | Origin/destination routes, recurring schedules, fare and route search |
| BookingService | Seat occupancy, booking state, booking history, PDF e-ticket |
| PaymentService | Simulated payment transaction and idempotent refund |
| NotificationService | In-app confirmation and cancellation notifications |
| GatewayService | Same-origin frontend, API routing; no domain database |
| Common | Shared validation, database access, service HTTP client and token verification |

### Data model

- User: ID, name, email, role, password hash
- Passenger: user ID, name, email, phone
- Bus: ID, operator, registration number, type, capacity, amenities, active status
- Route: ID, origin, destination, distance, active status
- Schedule: ID, route ID, bus ID, departure/arrival time, fare, active status
- Booking: PNR, passenger ID, trip snapshot, seat numbers, amount, payment ID and status
- Payment: ID, booking ID, method, amount, status, refund ID and amount
- Notification: event ID, passenger ID, title, message, creation time

A trip ID combines a schedule ID and journey date, so each day's seats are independent. Server-side fare calculations and synchronized seat reservation operations prevent overlapping bookings within the single BookingService instance. Payment and refund requests are idempotent by booking ID. Booking stores the trip details at time of purchase. Seats are occupied when payment is pending or confirmed, and available after a declined payment or completed refund.

Booking states: `PAYMENT_PENDING → CONFIRMED → REFUND_PENDING → CANCELLED`; declined payments become `PAYMENT_FAILED`.

## 6. REST API (via gateway)

Authenticated endpoints require `Authorization: Bearer <token>`.

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/auth/me | Authenticated |
| GET, PUT | /api/passengers/me | Authenticated |
| GET | /api/routes | Public |
| GET | /api/buses | Public |
| GET | /api/search?from=Vijayawada&to=Hyderabad&date=YYYY-MM-DD | Public |
| GET | /api/bookings/seats/{tripId} | Public |
| POST | /api/bookings | Authenticated |
| GET | /api/bookings | Authenticated |
| GET | /api/bookings/{id} | Booking owner |
| POST | /api/bookings/{id}/retry | Booking owner |
| POST | /api/bookings/{id}/cancel | Booking owner |
| GET | /api/bookings/{id}/ticket | Booking owner, confirmed tickets only |
| GET | /api/notifications | Authenticated |
| GET, POST | /api/admin/buses | Admin |
| PUT | /api/admin/buses/{id} | Admin |
| GET, POST | /api/admin/routes | Admin |
| PUT | /api/admin/routes/{id} | Admin (activate/deactivate) |
| GET, POST | /api/admin/schedules | Admin |
| PUT | /api/admin/schedules/{id} | Admin (activate/deactivate) |

Payment and refund APIs are internal, not routed through the public gateway. Service health endpoints are available at `http://localhost:<port>/health`.

## 7. Testing

With the eight applications running, from Backend execute:

```bash
python tests/smoke_test.py
```

Python 3.9+ is required only to run the automated tests. The suite covers registration, failed login, passenger profile, search, seat availability, booking, PDF signature, unauthorized access, duplicate seats, refunded cancellation, notifications, declined payments, concurrent seat booking, and administrator management. The GitHub Actions workflow builds and runs this integration suite.

## 8. GitHub repository setup

The expected repository name is **WTN_Phase2_2300031241**. If you already have your lab repository, copy this `Capstone_Project` folder and the CI workflow into it **without deleting your existing lab work**. Then run:

```powershell
git add Capstone_Project .github .gitignore README.md
git commit -m "Add Spring Boot bus ticket reservation capstone"
git push
```

For a completely new repository (requires successful GitHub CLI login):

```powershell
git init
git branch -M main
git add .
git commit -m "Add BusRise capstone project"
gh repo create WTN_Phase2_2300031241 --private --source=. --remote=origin --push
```

If the instructor requires a public repository, use `--public` instead of `--private`. Verify the repository structure in GitHub.

**Important:** pushing source code to GitHub is not live hosting for Java services. GitHub Pages is static-only. GitHub Actions runs a temporary build/test, not an always-on web server. Run the backend locally for the capstone demo or deploy all eight applications to a Java/container hosting provider.

## 9. Academic scope and limitations

- Routes and operators in the seed dataset are fictional/example services, not live transit inventory; schedules recur daily.
- All payments, refunds and notifications are simulated/in-app. The PDF is a demonstration ticket and not a real travel entitlement.
- The project uses embedded H2 and a single BookingService instance. A production distributed deployment would need relational domain tables, cross-instance locking, distributed transaction/outbox recovery, a real payment gateway, HTTPS, notification delivery, monitoring, rate limits, secure credentials, and proper vehicle/crew scheduling.
- Local demo security keys and seed passwords are included for easy testing. Set `BUS_SECRET` and `BUS_INTERNAL_KEY` to strong shared values for non-demo environments; remove or rotate demo accounts before any real deployment. The gateway and services can be configured with `BUS_AUTH_URL`, `BUS_PASSENGER_URL`, `BUS_BUS_URL`, `BUS_ROUTE_URL`, `BUS_BOOKING_URL`, `BUS_PAYMENT_URL` and `BUS_NOTIFICATION_URL`.
- If a payment request is interrupted after reservation, retry from My bookings. Confirmed reservations can be cancelled before scheduled departure. A lost notification does not invalidate a paid booking.
- For a fresh demo database, stop all services and remove `Backend/runtime/` (this deletes local booking data).
