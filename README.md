# FolkBridge

FolkBridge connects traditional folk/street performers (Tamil Nadu) with festival organizers.

> **MVP scope:** Location- and category-based performer recommendation only.

## Project Structure

```
folkbridge/
├── backend.md          # Backend specification
├── frontend.md         # Frontend specification
├── database.md         # Database schema & migrations
├── workflow.md         # Workflow, phases, testing strategy
├── README.md           # This file
├── backend/            # Spring Boot app (Java 17)
├── frontend/           # React 18 + Vite + TypeScript
├── database/           # SQL migrations / seed scripts
└── docs/               # SPEC.md, TASKS.md, TESTING.md, DECISIONS.md
```

## Getting Started

This repository currently contains the specification and planning documents only. No implementation code has been added yet.

1. Review `workflow.md` for the phased development process.
2. Review `backend.md`, `frontend.md`, and `database.md` for the tech stack and conventions.
3. Follow `docs/TASKS.md` starting with Phase 0.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.x, MySQL 8, Flyway, JWT
- **Frontend:** React 18, Vite, TypeScript, Tailwind CSS
- **Database:** MySQL 8 (dev/prod), Testcontainers for tests
