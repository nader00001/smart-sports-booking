# Smart Sports Booking — smart sports field & gym booking

![CI](https://github.com/nader00001/smart-sports-booking/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1-6DB33F)
![Angular](https://img.shields.io/badge/Angular-19-DD0031)
![ESP32](https://img.shields.io/badge/IoT-ESP32-000000)

Booking platform for sports fields and gyms, connected to **IoT sensors** that report in real time how many people are on site and the soil moisture of each field. Users see whether a space is full before booking; administrators manage spaces and bookings.

## ✨ Features

- **Booking** of fields and gyms with **overlap detection** (a slot is refused if it overlaps an existing one; back-to-back slots are allowed).
- **Live occupancy**: an ESP32 with PIR sensors counts entries/exits and pushes the values to the API; the UI shows when a space is full.
- **Soil moisture monitoring** of outdoor fields.
- **Roles**: `USER` (books and cancels their own reservations) and `ADMIN` (manages fields, gyms and all bookings).
- **Security**: JWT (HS256) stateless authentication, BCrypt password hashing, role-based rules, sensor endpoint protected by a device key (constant-time comparison), secrets only from environment variables, password hashes never serialized.
- **Consistent errors**: a global `@RestControllerAdvice` returns `{ status, message, errors }` for 400 / 401 / 403 / 404 / 409 / 500.
- **API documentation** with Swagger UI.
- **PDF confirmation** of a booking on the front end (jsPDF).

## 🏗️ Architecture

```mermaid
flowchart LR
    ESP[ESP32 + PIR & soil sensors] -- X-Device-Key --> API
    UI[Angular 19 SPA] -- JWT --> API[Spring Boot 3 REST API]
    API --> Sec[Spring Security<br/>JWT filter + roles]
    API --> DB[(MySQL)]
```

```
reservationTerrain/
├── backend/    Spring Boot 3 · Spring Security · Spring Data JPA · springdoc
├── frontend/   Angular 19 (standalone components, HTTP interceptor for the JWT)
└── iot/        ESP32 sketch (Arduino) — occupancy counting & soil moisture
```

## 🔌 API

Swagger UI: **http://localhost:8080/swagger-ui.html**

| Method | Endpoint | Access |
|---|---|---|
| `POST` | `/api/signup` | public — always creates a `USER` |
| `POST` | `/auth/login` | public — returns `{ token, utilisateur }` |
| `GET` | `/api/terrains`, `/api/gymnasiums` | public |
| `POST/PUT/DELETE` | `/api/terrains/**`, `/api/gymnasiums/**` | ADMIN |
| `POST` | `/reservations/reserve/terrain`, `/reservations/reserve/gymnasium` | authenticated |
| `GET` | `/reservations/me` | authenticated |
| `DELETE` | `/reservations/terrains/{id}` | owner or ADMIN |
| `GET` | `/reservations/terrains`, `/reservations/gymnasiums` | ADMIN |
| `POST` | `/api/terrains/updateSensorData/{id}` | IoT device (`X-Device-Key`) |

## 🚀 Getting started

### With Docker

```bash
docker compose up --build        # MySQL + API on http://localhost:8080
```

A first administrator is created from `ADMIN_EMAIL` / `ADMIN_PASSWORD` (defaults in `docker-compose.yml`).

### Backend without Docker

```bash
cd backend
# see .env.example for all variables
export JWT_SECRET="a-random-string-of-at-least-32-characters" IOT_DEVICE_KEY="my-device-key" \
       DB_PASSWORD="..." ADMIN_EMAIL="admin@example.com" ADMIN_PASSWORD="ChangeMe123"
./mvnw spring-boot:run
```

### Front end

```bash
cd frontend
npm install
npm start                        # http://localhost:4200
```

### IoT device

Open `iot/occupancy-sensor.ino` in the Arduino IDE (ESP32 board), fill in the Wi-Fi credentials, the API address and `DEVICE_KEY`, then flash.

### Tests

```bash
cd backend && ./mvnw test
```

Integration tests (MockMvc + H2) cover signup, login, role-based access, overlapping bookings, cancellation rights and the sensor endpoint.
