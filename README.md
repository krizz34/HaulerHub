# HaulerHub

Digital platform for heavy-vehicle operators and truck drivers to discover, reserve, and manage organized parking and waiting spaces near busy market areas.

**Version:** 0.1 (Phase 1)

## Technology stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.3, Maven |
| Persistence | Spring Data JPA / Hibernate, MySQL 8 |
| Frontend | React 18 (plain JavaScript), Create React App |
| API style | REST + DTO boundaries |

## Prerequisites

- Java 21
- Maven 3.9+
- MySQL 8.x running locally
- Node.js 18+ and npm

## MySQL database setup

1. Start MySQL locally.
2. Create the database:

```bash
mysql -u root -p < scripts/setup-db.sql
```

Or manually:

```sql
CREATE DATABASE IF NOT EXISTS haulerhub
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

3. Update credentials in `backend/src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/haulerhub?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

Hibernate creates/updates tables on startup (`ddl-auto=update`). An idempotent seeder creates one parking lot and one slot if they do not already exist.

## Backend startup

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64   # adjust for your machine
cd backend
mvn -s .mvn-settings.xml spring-boot:run
```

> Note: `backend/.mvn-settings.xml` points Maven at Maven Central. Use it if your global `~/.m2/settings.xml` mirrors an unreachable internal Nexus.

Backend listens on [http://localhost:8080](http://localhost:8080).

Health check: `GET /api/health`

### Run backend tests

```bash
cd backend
mvn -s .mvn-settings.xml test
```

Tests use an in-memory H2 database and do not require MySQL.

## Frontend startup

```bash
cd frontend
npm install
npm start
```

Frontend runs on [http://localhost:3000](http://localhost:3000). The CRA `proxy` setting forwards `/api` requests to `http://localhost:8080`.

## Main API endpoints

### System

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/health` | Health check |

### Parking

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/parking/lots` | List active parking lots |
| GET | `/api/parking/lots/{id}` | Get lot details |
| GET | `/api/parking/slots?parkingLotId=` | List active slots (optional lot filter) |
| GET | `/api/parking/slots/{id}` | Get slot details |
| POST | `/api/parking/availability` | Check slot availability and estimate charge |

### Guest booking

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/bookings` | Create booking request (`PENDING`) |
| GET | `/api/bookings/reference/{ref}` | Retrieve booking by reference number |

### Operator

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/bookings?status=` | List bookings (optional status filter) |
| POST | `/api/bookings/{id}/approve` | Approve pending booking |
| POST | `/api/bookings/{id}/reject` | Reject pending booking |
| POST | `/api/bookings/{id}/arrive` | Mark approved booking as arrived |
| POST | `/api/bookings/{id}/complete` | Mark arrived booking as completed |
| POST | `/api/bookings/{id}/cancel` | Cancel when allowed (`PENDING` or `APPROVED`) |

### Example: create booking

```json
POST /api/bookings
{
  "parkingSlotId": 1,
  "driverName": "Ramesh Kumar",
  "phoneNumber": "9876543210",
  "vehicleNumber": "DL01AB1234",
  "originLocation": "Sonipat",
  "expectedArrival": "2026-08-01T09:00:00",
  "expectedDeparture": "2026-08-01T12:00:00",
  "remarks": "Waiting for unloading slot"
}
```

### Booking status transitions

```
PENDING   → APPROVED | REJECTED | CANCELLED
APPROVED  → ARRIVED  | CANCELLED
ARRIVED   → COMPLETED
```

### Availability overlap rule

Two bookings overlap when:

`existingArrival < requestedDeparture AND existingDeparture > requestedArrival`

Only `PENDING`, `APPROVED`, and `ARRIVED` bookings block the slot. Adjacent intervals (one ends exactly when another starts) are allowed.

Estimated charge uses the lot hourly rate, rounded up to the next full hour (minimum 1 hour), via `BigDecimal`.

## Project structure

```
HaulerHub/
├── backend/                 Spring Boot modular monolith
│   └── src/main/java/com/haulerhub/
│       ├── booking/         booking domain
│       ├── parking/         parking domain
│       ├── common/          shared exceptions, responses, utils
│       └── config/          CORS, health, seed data
├── frontend/                React (JavaScript) UI
├── scripts/setup-db.sql     MySQL bootstrap
└── README.md
```

## Phase 1 limitations

- No authentication or authorization
- No real payment processing
- Temporary Guest / Operator UI switch only
- Single seeded lot/slot for local development (model supports more)
- Manual operator approval workflow only
- Local development only (no Docker / cloud)

## Future roadmap (not in Phase 1)

- JWT auth and role-based access (`DRIVER_USER`, `OPERATOR_ADMIN`, `SUPER_ADMIN`)
- User registration / login
- Payment gateway integration
- Multi-owner / multi-lot operations at scale
- Notifications, maps/GPS
- Containerization and cloud deployment
