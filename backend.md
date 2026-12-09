# FolkBridge — Backend Specification

> **Project:** FolkBridge — MVP connecting traditional folk/street performers (Tamil Nadu) with festival organizers.
> **Scope:** Location- and category-based performer recommendation only. Payments, scheduling, reviews, notifications, archive, WhatsApp, and AI recommendations are out of scope.

---

## 1. Tech Stack (fixed — do not substitute)

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Build | Maven wrapper (`./mvnw`) |
| Web | Spring Web |
| Data | Spring Data JPA (Hibernate) |
| Security | Spring Security + JWT (jjwt) |
| Validation | Bean Validation (Jakarta Validation) |
| Migrations | Flyway |
| API docs | springdoc-openapi (Swagger UI at `/swagger-ui.html`) |
| Database | MySQL 8 (dev/prod); Testcontainers MySQL for tests; H2 only for pure slice tests if needed |
| Optional | Lombok, MapStruct |

---

## 2. Repository Layout

```
folkbridge/
├── backend/
│   ├── src/main/java/com/folkbridge/
│   │   ├── config/
│   │   ├── security/
│   │   ├── auth/
│   │   ├── user/
│   │   ├── performer/
│   │   ├── artform/
│   │   ├── organizer/
│   │   ├── festival/
│   │   ├── recommendation/
│   │   └── common/
│   ├── src/main/resources/
│   │   ├── application-example.yml
│   │   ├── application-dev.yml
│   │   └── db/migration/          (Flyway SQL: V1__init_schema.sql, V2__seed_art_forms.sql, ...)
│   └── src/test/
├── backend.md
├── frontend.md
├── database.md
├── workflow.md
├── README.md
└── docker-compose.yml
```

Use **feature-based packages**, each containing: `controller`, `service`, `repository`, `dto`, `entity`.

---

## 3. Backend Conventions

- **Layers:** `Controller → Service → Repository`. Controllers contain no business logic.
- **Never expose JPA entities** in API responses; use DTOs (records preferred).
- **Validate all input** with Bean Validation; return errors via a global `@RestControllerAdvice` using one error shape:
  `{timestamp, status, error, message, path, fieldErrors[]}`.
- **Passwords:** BCrypt. JWT in `Authorization: Bearer`.
- **Roles:** `PERFORMER`, `ORGANIZER`, `ADMIN`. Use `@PreAuthorize` for role checks; a user may only edit their own profile.
- **Schema changes:** All via Flyway migrations (`V1__...sql`). Never use `ddl-auto=update`.
- **Injection:** Constructor injection only. No field `@Autowired`.
- **Recommendation weights:** live in `RecommendationProperties` (`@ConfigurationProperties`), not hardcoded.
- **Logging:** SLF4J. Never log passwords or tokens.
- **Profiles:** `dev` and `test`. Seed script producing ~60 demo performers around Trichy, Thanjavur, Madurai, Pudukkottai, Salem (profile `dev` only).
- **CORS:** restricted to the configured frontend origin.

---

## 4. API (all under `/api`, JSON)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/auth/register` | public | email, password, role (`PERFORMER`\|`ORGANIZER`) |
| POST | `/auth/login` | public | returns JWT + role |
| GET | `/art-forms` | public | list all |
| POST/PUT | `/art-forms` | ADMIN | create/update |
| GET/PUT | `/performers/me` | PERFORMER | own profile |
| GET | `/performers/{id}` | public | public profile (no phone unless ORGANIZER) |
| GET/PUT | `/organizers/me` | ORGANIZER | own profile |
| POST | `/festivals` | ORGANIZER | create festival |
| GET | `/festivals`, `/festivals/{id}` | public | list/detail |
| PUT/DELETE | `/festivals/{id}` | ORGANIZER (owner) | update/delete |
| GET | `/recommendations/performers` | ORGANIZER | find performers by art form + distance |
| GET | `/recommendations/festivals` | PERFORMER | find upcoming festivals by performer's art forms + location |

**Recommendation item response:** `performerId, displayName, type, groupSize, experienceYears, district, latitude, longitude, artForms[], distanceKm (1 decimal), matchPercent`.

---

## 5. Recommendation Engine (core feature)

**Input:** `artFormId` (required), `lat`, `lng` (required), `radiusKm` (default 50, max 300), `minGroupSize`, `maxGroupSize` (optional), `minExperience` (optional), `page`, `size` (max 50).

**Algorithm:**
1. Hard filter by art form (via `performer_art_forms`) and `active = true`.
2. Bounding-box prefilter in SQL from lat/lng/radius (1° lat ≈ 111.32 km; lng scaled by cos(lat)).
3. Exact great-circle distance with the **Haversine** formula in a pure, unit-testable `GeoUtils`. Discard anything with distance > radiusKm.
4. Apply optional filters (group size, minimum experience).
5. Score each candidate (all components in [0,1]):
   - `distanceScore = 1 - distance / radiusKm`
   - `experienceScore = min(experienceYears / 10, 1)`
   - `groupFitScore = 1` if no group-size range given or size within range; else `0.5`
6. `score = wDistance*distanceScore + wExperience*experienceScore + wGroup*groupFitScore` (default weights 0.5 / 0.3 / 0.2). Return `matchPercent = round(score*100)`.
7. Sort by score desc, tie-break by distance asc, then id asc. Paginate after sorting.

**Reverse direction:** `GET /api/recommendations/festivals` — performer's art forms + location → upcoming festivals (`end_date >= today`) within radius that list at least one of those art forms, sorted by `start_date` then distance.

---

## 6. Non-functional Requirements

- Search response < 500 ms for 10k performers locally.
- All endpoints documented in Swagger at `/swagger-ui.html`.
- `./mvnw verify` must pass before every commit; CI runs it on every push.
- JaCoCo: ≥ 80% line coverage overall, ≥ 90% on `recommendation` and `security` packages.
