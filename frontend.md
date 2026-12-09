# FolkBridge — Frontend Specification

> **Project:** FolkBridge — MVP connecting traditional folk/street performers (Tamil Nadu) with festival organizers.
> **Scope:** Location- and category-based performer recommendation only.

---

## 1. Tech Stack (fixed — do not substitute)

| Layer | Technology |
|-------|------------|
| Framework | React 18 |
| Build tool | Vite |
| Language | TypeScript (strict mode) |
| Styling | Tailwind CSS |
| Routing | React Router |
| HTTP client | Axios (with auth interceptor) |
| Server state | TanStack Query (React Query) |
| Maps | Leaflet + OpenStreetMap (react-leaflet) |
| Testing | Vitest + React Testing Library + MSW |

---

## 2. Repository Layout

```
folkbridge/
├── frontend/
│   ├── src/
│   │   ├── api/             (Axios modules — all API calls go here)
│   │   ├── components/      (shared UI components)
│   │   ├── pages/           (route-level page components)
│   │   ├── hooks/           (custom React hooks)
│   │   ├── store/           (authStorage helper — memory + localStorage fallback)
│   │   ├── types/           (TypeScript types / DTO mirrors)
│   │   ├── utils/           (pure helpers)
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── index.html
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts
│   └── tailwind.config.js
├── frontend.md
├── backend.md
├── database.md
├── workflow.md
├── README.md
└── docker-compose.yml
```

---

## 3. Frontend Conventions

- **TypeScript strict mode.** Functional components and hooks only.
- **API calls only through `src/api/` modules**; server state via TanStack Query.
- **Store the JWT in memory plus `localStorage` fallback** behind one `authStorage` helper.
- **Every page handles loading, empty, and error states.**
- **Mobile-first layout** (users are often on phones).
- **Protected routes by role** (`PERFORMER`, `ORGANIZER`, `ADMIN`).

---

## 4. Frontend Screens

| # | Screen | Description |
|---|--------|-------------|
| 1 | Login / Register | Role chooser (`PERFORMER` / `ORGANIZER`) |
| 2 | Performer profile form | Art-form multiselect, map pin picker, "use my location" |
| 3 | Organizer: festival create/list | Create and list own festivals |
| 4 | Organizer: Find performers | Art form, radius slider, map pin, filters → result cards + map markers |
| 5 | Performer: Nearby festivals | Upcoming festivals matching the performer's art forms |
| 6 | Public performer detail page | Browse art forms; view public performer profiles (phone hidden unless logged in as organizer) |

---

## 5. Testing

- **Vitest + React Testing Library + MSW** (mock the API).
- Cover: login/register validation, protected-route redirects, profile form submit, search form → results render with match %, empty state, error state, role-based nav.
- Optional (Phase 5): Playwright smoke test — register organizer, search, see results.
