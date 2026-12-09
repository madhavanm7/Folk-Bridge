# FolkBridge — Workflow & Process

> **Project:** FolkBridge — MVP connecting traditional folk/street performers (Tamil Nadu) with festival organizers.
> **Source of truth:** `AGENTS.md`, `SPEC.md`, `TASKS.md`, `TESTING.md`, `KICKOFF_PROMPT.md`.

---

## 1. Ground Rules

1. **Stay in scope.** Do NOT build payments, scheduling, reviews, notifications, archive, WhatsApp, or AI recommendations. If something seems missing, add a note to `docs/TASKS.md` under "Parking lot" instead of building it.
2. **Work in small steps.** Pick the next unchecked task in `docs/TASKS.md`, implement it, write its tests, run the full test suite, tick the checkbox, then commit. One task = one commit.
3. **Tests are part of "done".** A task is not complete until its tests exist and `./mvnw verify` (backend) / `npm test` (frontend) pass. Follow `docs/TESTING.md`.
4. **Never invent requirements.** If the spec is ambiguous, choose the simplest option, record the decision in `docs/DECISIONS.md` (create it), and continue.
5. **Do not touch** secrets, `.env` files, or commit credentials. Use `application-example.yml`.

---

## 2. Tech Stack Summary

- **Backend:** Java 17, Spring Boot 3.x, Maven wrapper, Spring Web, Spring Data JPA (Hibernate), Spring Security + JWT (jjwt), Bean Validation, Flyway, springdoc-openapi, Lombok (optional), MapStruct (optional).
- **Database:** MySQL 8 (dev/prod). Tests use Testcontainers MySQL; H2 only for pure slice tests if needed.
- **Frontend:** React 18 + Vite + TypeScript, Tailwind CSS, React Router, Axios, TanStack Query, Leaflet + OpenStreetMap (react-leaflet).
- **Testing:** JUnit 5, Mockito, AssertJ, Spring Boot Test, MockMvc, Testcontainers, JaCoCo; Vitest + React Testing Library + MSW on the frontend.
- **Tooling:** Docker + docker-compose, GitHub Actions CI.

---

## 3. Development Phases

### Phase 0 — Setup
- [ ] Create monorepo layout, `.gitignore`, `README.md`
- [ ] Spring Boot project (Maven wrapper), profiles `dev`/`test`, `application-example.yml`
- [ ] `docker-compose.yml` with MySQL 8
- [ ] Flyway baseline `V1__init_schema.sql` (all tables, indexes, FKs)
- [ ] `V2__seed_art_forms.sql`
- [ ] Global exception handler + error DTO + test
- [ ] GitHub Actions: backend `verify` + frontend `test`

### Phase 1 — Auth
- [ ] User entity/repository, BCrypt, register endpoint (creates empty Performer/Organizer profile)
- [ ] Login + JWT service (generate/validate/expiry)
- [ ] Security config, JWT filter, role-based access, CORS
- [ ] Tests: unit (JwtService, AuthService), MockMvc (register/login/401/403)

### Phase 2 — Core CRUD
- [ ] ArtForm read endpoints (+ admin create/update)
- [ ] Performer profile get/update with art-form assignment and validation
- [ ] Organizer profile get/update
- [ ] Festival CRUD with ownership checks and art-form assignment
- [ ] Public performer detail (hide phone for non-organizers)
- [ ] Tests: service unit tests, repository tests (Testcontainers), controller tests

### Phase 3 — Recommendation engine
- [ ] `GeoUtils` (haversine, bounding box) + exhaustive unit tests
- [ ] `RecommendationProperties` (weights, defaults, limits)
- [ ] `ScoringService` pure unit tests
- [ ] Repository query: art form + active + bounding box
- [ ] `RecommendationService.findPerformers` (filter, score, sort, paginate)
- [ ] `RecommendationService.findFestivals`
- [ ] Controllers + parameter validation
- [ ] Integration test with seeded fixtures (known distances, known ranks)
- [ ] Dev-profile demo data seeder (~60 performers)

### Phase 4 — Frontend
- [ ] Vite + TS + Tailwind + Router + Query + Axios client with auth interceptor
- [ ] Auth pages + protected routes by role
- [ ] Performer profile form with map pin picker
- [ ] Organizer festival pages
- [ ] Find-performers page (filters, results list, map markers)
- [ ] Nearby-festivals page
- [ ] Public performer detail page
- [ ] Component tests (Vitest/RTL/MSW) for forms and search page

### Phase 5 — Hardening and delivery
- [ ] Rate limiting on auth endpoints (simple in-memory bucket)
- [ ] Performance check: 10k seeded performers, document timings
- [ ] Dockerfiles (backend, frontend) + full compose
- [ ] README: setup, env vars, how to run tests, screenshots
- [ ] Coverage report review (target in `docs/TESTING.md`)

### Parking lot (ideas NOT in scope)

---

## 4. Definition of Done (every task)

- [ ] Code compiles with no warnings you introduced
- [ ] Unit + integration tests written and passing
- [ ] No new failing tests elsewhere
- [ ] `docs/TASKS.md` checkbox ticked
- [ ] Commit message: `feat|fix|test|chore(scope): short description`

---

## 5. Testing Strategy

### Principles
- Write tests **with** each feature, not after. Red → green → refactor where practical.
- Tests must be deterministic: no real clock, no network, no random without a seed. Inject `Clock`.
- Use AssertJ assertions. Use descriptive names: `shouldReturnOnlyPerformersWithinRadius`.
- Each bug fix starts with a failing regression test.

### Backend test pyramid

| Level | Tools | What to cover |
|-------|-------|---------------|
| Unit | JUnit 5, Mockito | `GeoUtils`, `ScoringService`, `JwtService`, services with mocked repos |
| Repository | `@DataJpaTest` + Testcontainers MySQL | Bounding-box query, art-form join, unique constraints, Flyway migrations apply cleanly |
| Web slice | `@WebMvcTest` + MockMvc | Validation errors, status codes, JSON shape, role access (401/403) |
| Integration | `@SpringBootTest` + Testcontainers | Register → login → create profile → search end to end |

### Must-have unit cases

**GeoUtils:** same point = 0 km; Trichy↔Thanjavur ≈ 50–55 km (tolerance ±2 km); Trichy↔Madurai ≈ 125–135 km; symmetry `d(a,b)=d(b,a)`; bounding box fully contains a circle of the given radius; poles/invalid input rejected.

**ScoringService:** distance 0 → distanceScore 1; at radius → 0; experience cap at 10 years; weights sum check; changing weights changes ranking; tie-breaking order (score, distance, id); `matchPercent` rounding.

**RecommendationService:** no performers → empty page; art-form mismatch excluded; inactive excluded; outside radius excluded; exactly-on-radius boundary behavior defined and tested; min-experience and group filters; pagination stable across pages; radius > max → validation error.

**Auth/security:** duplicate email → 409; weak password → 400; wrong password → 401; expired/tampered JWT → 401; PERFORMER calling organizer endpoint → 403; user editing another user's profile → 403; organizer editing another organizer's festival → 403.

**Festivals reverse search:** past festivals excluded; art-form overlap required; sorted by date then distance.

### Frontend tests

- Vitest + React Testing Library + MSW (mock the API).
- Cover: login/register validation, protected-route redirects, profile form submit, search form → results render with match %, empty state, error state, role-based nav.
- Optional (Phase 5): Playwright smoke test — register organizer, search, see results.

### Quality gates

- `./mvnw verify` must pass before every commit; CI runs it on every push.
- JaCoCo: **≥ 80% line coverage overall, ≥ 90% on `recommendation` and `security` packages.**
- No test may be disabled or deleted to make the build pass. If a test is wrong, fix it and note why in the commit.

### Manual verification checklist (run at end of each phase)

- [ ] Swagger UI loads; every endpoint tried with and without a token
- [ ] Register performer → fill profile → appears in organizer search at the right distance
- [ ] Radius slider 10/50/100 km changes result count sensibly
- [ ] Mobile viewport (375px) renders all pages without horizontal scroll

---

## 6. Kickoff Process

1. Place `AGENTS.md` and `docs/` in the project root.
2. Read `AGENTS.md`, `docs/SPEC.md`, `docs/TASKS.md` and `docs/TESTING.md` fully before writing any code.
3. Start with **Phase 0** in `docs/TASKS.md`. For each task: implement it, write its tests, run the test suite, tick the checkbox, and commit.
4. At the end of Phase 0, print a summary (what was built, test results, decisions made) and **stop for confirmation** before starting Phase 1.
5. If anything in the spec is unclear, pick the simplest option, log it in `docs/DECISIONS.md`, and continue — do not ask unless blocked.

### Follow-up prompts (one per phase)
- "Phase 0 approved. Proceed with Phase 1."
- "Phase 1 approved. Proceed with Phase 2."
- "Phase 2 approved. Proceed with Phase 3. Be especially thorough with the tests in docs/TESTING.md for GeoUtils and ScoringService."
- "Phase 3 approved. Proceed with Phase 4 (frontend)."
- "Phase 4 approved. Proceed with Phase 5."
