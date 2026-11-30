# Candidate backend (Java + Spring Boot)

Java 21 + Spring Boot 4 backend for the aircraft turn performance API.

| | |
|--|--|
| **Repo (solution branch)** | https://github.com/AKalvichandran/ej-interview-aircraft-turn-performance-dashboard/tree/feat/turn-performance-backend |
| Design doc | [`TECH_DESIGN.md`](TECH_DESIGN.md) |
| API contract | [`../docs/api-contract.md`](../docs/api-contract.md) |

---

## Quickstart

**Prerequisites:** JDK 21+, Maven 3.9+

From the `backend/` directory (so default `../data/...` paths resolve):

```bash
cd backend
mvn spring-boot:run
```

| | URL |
|--|-----|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

### Tests

```bash
cd backend
mvn test
```

Architecture, design principles, and request-flow diagrams: [`TECH_DESIGN.md`](TECH_DESIGN.md).

---

## Assumptions

| Assumption | Rationale |
|------------|-----------|
| **A turn completes on the same local calendar date as its arrival** | The event contract says `flightNumber` identifies a turn within a local calendar date. Events are grouped by `flightNumber + airportCode + event local date`. |
| **Overnight turns (arrival day 1, departure day 2) are skipped** | Those milestones fall in different groups, so the turn looks incomplete and is not calculated. The supplied dataset has no overnight arrival→departure pairs. |
| **Only complete turns are included** | A turn needs completed `aircraftArrival` **and** completed `aircraftDeparture`. Incomplete turns are omitted. |
| **Incomplete operations are omitted** | An operation is included only when both `STARTED` and `COMPLETED` exist for that event type. |
| **Turn date = arrival local date** | Date-range filters and `dailyPerformance` use the arrival date, per the API contract. |
| **Airport identity comes from the SLA set** | Unknown airport codes on the detail API return `404`. Events for airports with no SLA are not reconstructed into turns. |
| **Source files are immutable and local** | Data is read once at startup into memory; no database and no live event stream for this exercise. |
| **Timestamps are airport-local** | Values are treated as local date-times with no timezone conversion. |
| **No API security** | AuthN/AuthZ, HTTPS enforcement, and rate limiting are out of scope for this take-home; the API is open on localhost for the supplied dashboard. |

---

## What I’d improve with more time

- Support overnight turns by grouping on arrival date (not each event’s own date)
- Persist turns / real event stream instead of file + memory
- Secure the API (authentication/authorization, HTTPS, rate limiting / CORS lockdown beyond local demo origins)
- Repository interfaces when a second implementation appears
- Pagination on detail `turns[]`
- CI (build + test)
- Metrics around reconstruction and queries
- Generalise date type-mismatch errors if more typed params are added

---

## High-level API

These APIs feed the aircraft turn performance dashboard. A **turn** is the time an aircraft spends on stand — from arrival to departure. Leaders use this to compare airports, check SLA compliance, and investigate slow turns.

Base path: `/api/airports`  
Date filters (`from` / `to`) are inclusive calendar dates based on when the aircraft **arrived**.

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/airports/slas` | Returns each airport’s target turn time (SLA) |
| `GET` | `/api/airports/performance?from=&to=` | Network performance summary for all airports in a date range |
| `GET` | `/api/airports/{airportCode}/performance?from=&to=` | One airport’s summary plus turn and operation detail |

### Field details

| Field | Details |
|-------|---------|
| `targetTurnMinutes` / `slaTargetMinutes` | Agreed maximum minutes for a turn at that airport (the SLA) |
| `turnCount` | Number of complete turns measured |
| `averageTurnMinutes` | Average turn length in the period |
| `turnsMeetingSla` | Turns that finished within the SLA |
| `turnsMissingSla` | Turns that took longer than the SLA |
| `slaCompliancePercentage` | Percentage of turns that met the SLA (0–100) |
| `dailyPerformance` | Same metrics broken down by day |
| `metSla` | Whether that single turn met its airport SLA |
| `operations` | Steps inside the turn (unload, clean, load, departure prep) and duration of each |

Error body shape (all non-2xx responses):

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "...",
  "path": "/api/airports/performance"
}
```

---

### `GET /api/airports/slas`

**Description:** Returns the SLA target for every airport — the maximum minutes a turn should take. The dashboard uses this to label targets and compare actual performance against the agreement.

**Request**

```http
GET /api/airports/slas
```

```bash
curl http://localhost:8080/api/airports/slas
```

**Responses**

`200 OK` — all configured SLAs:

```json
[
  { "airportCode": "LGW", "targetTurnMinutes": 40 },
  { "airportCode": "LTN", "targetTurnMinutes": 35 }
]
```

---

### `GET /api/airports/performance?from=&to=`

**Description:** Network overview for a date range. Shows each airport that had turns: how many turns, average duration, and how often they met the SLA — including a day-by-day breakdown. Used for the main comparison table and summary cards.

**Request**

| Param | Required | Format | Notes |
|-------|----------|--------|-------|
| `from` | yes | `YYYY-MM-DD` | Inclusive start (arrival date) |
| `to` | yes | `YYYY-MM-DD` | Inclusive end (arrival date) |

```http
GET /api/airports/performance?from=2026-08-03&to=2026-08-09
```

```bash
curl "http://localhost:8080/api/airports/performance?from=2026-08-03&to=2026-08-09"
```

**Responses**

`200 OK` — airports with turns in range:

```json
{
  "from": "2026-08-03",
  "to": "2026-08-09",
  "airports": [
    {
      "airportCode": "LGW",
      "turnCount": 28,
      "averageTurnMinutes": 35.4,
      "turnsMeetingSla": 24,
      "turnsMissingSla": 4,
      "slaCompliancePercentage": 85.7,
      "dailyPerformance": [
        {
          "date": "2026-08-03",
          "turnCount": 4,
          "averageTurnMinutes": 36.5,
          "slaCompliancePercentage": 75.0
        }
      ]
    }
  ]
}
```

`200 OK` — valid range with no turns:

```json
{
  "from": "2026-01-01",
  "to": "2026-01-02",
  "airports": []
}
```

`400 Bad Request` — missing query param:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Required request parameter 'from' for method parameter type LocalDate is not present",
  "path": "/api/airports/performance"
}
```

`400 Bad Request` — invalid date format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Query parameter 'from' must be a date in YYYY-MM-DD format",
  "path": "/api/airports/performance"
}
```

`400 Bad Request` — `from` after `to`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "'from' must be on or before 'to'",
  "path": "/api/airports/performance"
}
```

---

### `GET /api/airports/{airportCode}/performance?from=&to=`

**Description:** Drill-down for one airport. Same summary metrics as the network view, plus every turn in the period and the operations inside each turn. Used when someone selects an airport to see why a turn was fast or slow.

**Request**

| Param | In | Required | Format | Notes |
|-------|----|----------|--------|-------|
| `airportCode` | path | yes | IATA code | Case-insensitive (e.g. `LGW`) |
| `from` | query | yes | `YYYY-MM-DD` | Inclusive start (arrival date) |
| `to` | query | yes | `YYYY-MM-DD` | Inclusive end (arrival date) |

```http
GET /api/airports/LGW/performance?from=2026-08-03&to=2026-08-09
```

```bash
curl "http://localhost:8080/api/airports/LGW/performance?from=2026-08-03&to=2026-08-09"
```

**Responses**

`200 OK` — summary plus turns/operations:

```json
{
  "airportCode": "LGW",
  "from": "2026-08-03",
  "to": "2026-08-09",
  "turnCount": 28,
  "averageTurnMinutes": 35.4,
  "turnsMeetingSla": 24,
  "turnsMissingSla": 4,
  "slaCompliancePercentage": 85.7,
  "dailyPerformance": [
    {
      "date": "2026-08-03",
      "turnCount": 4,
      "averageTurnMinutes": 36.5,
      "slaCompliancePercentage": 75.0
    }
  ],
  "turns": [
    {
      "flightNumber": "EZY8101",
      "arrivalDateTime": "2026-08-03T06:02:00",
      "departureDateTime": "2026-08-03T06:36:00",
      "totalTurnMinutes": 34,
      "slaTargetMinutes": 40,
      "metSla": true,
      "operations": [
        {
          "eventType": "aircraftUnloading",
          "startedAt": "2026-08-03T06:04:00",
          "completedAt": "2026-08-03T06:10:00",
          "durationMinutes": 6
        },
        {
          "eventType": "aircraftCleaning",
          "startedAt": "2026-08-03T06:11:00",
          "completedAt": "2026-08-03T06:15:00",
          "durationMinutes": 4
        },
        {
          "eventType": "aircraftLoading",
          "startedAt": "2026-08-03T06:16:00",
          "completedAt": "2026-08-03T06:26:00",
          "durationMinutes": 10
        },
        {
          "eventType": "departurePreparation",
          "startedAt": "2026-08-03T06:27:00",
          "completedAt": "2026-08-03T06:31:00",
          "durationMinutes": 4
        }
      ]
    }
  ]
}
```

`200 OK` — known airport, no turns in range:

```json
{
  "airportCode": "LGW",
  "from": "2026-01-01",
  "to": "2026-01-02",
  "turnCount": 0,
  "averageTurnMinutes": 0.0,
  "turnsMeetingSla": 0,
  "turnsMissingSla": 0,
  "slaCompliancePercentage": 0.0,
  "dailyPerformance": [],
  "turns": []
}
```

`400 Bad Request` — missing query param:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Required request parameter 'from' for method parameter type LocalDate is not present",
  "path": "/api/airports/LGW/performance"
}
```

`400 Bad Request` — invalid date format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Query parameter 'from' must be a date in YYYY-MM-DD format",
  "path": "/api/airports/LGW/performance"
}
```

`400 Bad Request` — `from` after `to`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "'from' must be on or before 'to'",
  "path": "/api/airports/LGW/performance"
}
```

`404 Not Found` — unknown airport:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Unknown airport code: XXX",
  "path": "/api/airports/XXX/performance"
}
```

---

CORS allows the Vite frontend origin (`http://localhost:5173`).
