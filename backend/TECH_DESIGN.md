# Technical Design

How the Java 21 + Spring Boot 4 backend is structured and why.

For quickstart, API request/response examples, assumptions, and future improvements, see [`README.md`](README.md).

---

## Project description

This backend powers the supplied aircraft-turn performance dashboard. It loads turn events and airport SLA definitions from files, reconstructs complete turns in memory, calculates performance metrics, and serves them over REST.

A **turn** is stand time from arrival to departure. The headline measure is total turn minutes versus the airport SLA; operations (unload, clean, load, departure prep) explain where time was spent.

Product-facing API descriptions and examples: [`README.md`](README.md#high-level-api).

---

## Design principles

| Principle | Practice |
|-----------|----------|
| **SRP** | One reason to change per class. Controllers map HTTP only; services hold logic; parsers only parse. |
| **DRY** | Shared calculation lives in one place (`TurnCalculator`, `PerformanceAggregator`). No copied KPI math. |
| **Interfaces where useful** | Prefer a concrete class for a single implementation; introduce an interface when there are multiple implementations or a clear test seam. |
| **Depend on abstractions at boundaries** | Controllers → services → repositories/parsers — not file formats or HTTP types inside domain logic. |
| **Domain = models only** | `domain/` holds POJOs / records / enums. No Spring beans or orchestration. |
| **Meaningful names** | Name by role (`TurnQueryService`, `DateRangeValidator`). |
| **Small surface area** | Max 4 method parameters; max 4 injected dependencies on services. |
| **Fail clearly** | Typed exceptions mapped once in `GlobalExceptionHandler`. |
| **Thin controllers** | Bind params, call a service, return DTOs. |

---

## Design decisions

| Decision | Why |
|----------|-----|
| **Java 21 + Spring Boot 4** | Greenfield; current LTS + latest Boot |
| **In-memory repos, load at startup** | Fixed dataset; reconstruct once, keep request path simple |
| **Shared `PerformanceAggregator`** | Same KPIs for list and detail endpoints |
| **Inclusive `LocalDate` on arrival date** | Matches the API contract |

---

## Architecture

```text
React frontend
      │ HTTP JSON
      ▼
api/  (AirportController, DTOs, GlobalExceptionHandler)
      ▼
service/  (query, aggregate, reconstruct, calculate, map to DTOs)
      ▼
repository/  (in-memory, loaded from files at startup)
      ▲
domain/  (POJOs only)    parser/  (markdown + JSON)
```

Data is loaded once at startup into in-memory repositories.

---

## Package layout

```text
com.easyjet.turnperformance
├── api/          controller, DTOs, errors, exception handler
├── service/      business logic + mappers
├── domain/       models only
├── repository/   in-memory data access
├── parser/       file → domain
├── validation/   date-range rules
└── config/       CORS, data paths, OpenAPI
```

---

## Request flows

### `GET /api/airports/slas`

```mermaid
sequenceDiagram
    participant Client
    participant Controller as AirportController
    participant SlaService
    participant SlaRepo as AirportSlaRepository
    participant Mapper as AirportSlaMapper

    Client->>Controller: GET /api/airports/slas
    Controller->>SlaService: getAllAirportSlas()
    SlaService->>SlaRepo: getAllAirportSlas()
    SlaRepo-->>SlaService: List AirportSla
    SlaService->>Mapper: toResponseList(slas)
    Mapper-->>SlaService: List AirportSlaResponse
    SlaService-->>Controller: responses
    Controller-->>Client: 200 JSON
```

### `GET /api/airports/performance`

```mermaid
sequenceDiagram
    participant Client
    participant Controller as AirportController
    participant Query as TurnQueryService
    participant Validator as DateRangeValidator
    participant TurnRepo as TurnRepository
    participant Aggregator as PerformanceAggregator
    participant Mapper as PerformanceMapper

    Client->>Controller: GET /performance?from&to
    Controller->>Query: getAirportListPerformance(from, to)
    Query->>Validator: validateInclusiveRange(from, to)
    Validator-->>Query: ok
    Query->>TurnRepo: findByArrivalDateBetween(from, to)
    TurnRepo-->>Query: List Turn
    Query->>Aggregator: summarizeByAirport(turns)
    Aggregator-->>Query: List AirportPerformanceSummary
    Query->>Mapper: toAirportListPerformanceResponse(...)
    Mapper-->>Query: AirportListPerformanceResponse
    Query-->>Controller: response
    Controller-->>Client: 200 JSON
```

### `GET /api/airports/{airportCode}/performance`

```mermaid
sequenceDiagram
    participant Client
    participant Controller as AirportController
    participant Query as TurnQueryService
    participant Validator as DateRangeValidator
    participant TurnRepo as TurnRepository
    participant Aggregator as PerformanceAggregator
    participant Mapper as PerformanceMapper

    Client->>Controller: GET /{code}/performance?from&to
    Controller->>Query: getAirportDetailPerformance(code, from, to)
    Query->>Validator: validateInclusiveRange(from, to)
    Validator-->>Query: ok
    Query->>TurnRepo: isKnownAirport(code)
    alt unknown airport
        TurnRepo-->>Query: false
        Query-->>Controller: UnknownAirportException
        Controller-->>Client: 404
    else known airport
        TurnRepo-->>Query: true
        Query->>TurnRepo: findByAirportCodeAndArrivalDateBetween(...)
        TurnRepo-->>Query: List Turn
        Query->>Aggregator: summarizeAirport(code, turns)
        Aggregator-->>Query: AirportPerformanceSummary
        Query->>Mapper: toAirportDetailPerformanceResponse(...)
        Mapper-->>Query: AirportDetailPerformanceResponse
        Query-->>Controller: response
        Controller-->>Client: 200 JSON
    end
```

---

## Domain flow

```text
Startup
  load SLAs + events → reconstruct complete turns → cache

Performance request
  validate date range → query turns → aggregate KPIs → map to DTOs
```

Reconstruction rules and edge cases (complete turns only, overnight assumption, etc.): [`README.md` Assumptions](README.md#assumptions).

---

## Testing

| Layer | Focus |
|-------|--------|
| Unit | Calculator, reconstructor, aggregator, mapper, validator, query service |
| API | MockMvc — status codes and DTO shape |
| Integration | Full stack with fixture files |

Put calculation assertions in unit tests, not only in controllers.
