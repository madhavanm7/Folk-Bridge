# FolkBridge — Database Specification

> **Project:** FolkBridge — MVP connecting traditional folk/street performers (Tamil Nadu) with festival organizers.
> **Database:** MySQL 8 (dev/prod). Tests use Testcontainers MySQL.
> **Migrations:** All schema changes via Flyway (`V1__...sql`, `V2__...sql`, ...). Never use `ddl-auto=update`.

---

## 1. Data Model

### users
| Column | Type | Constraints |
|--------|------|-------------|
| id | PK | |
| email | unique | |
| password_hash | | BCrypt |
| role | | `PERFORMER` \| `ORGANIZER` \| `ADMIN` |
| enabled | | |
| created_at | | |

### performers
| Column | Type | Constraints |
|--------|------|-------------|
| id | PK | |
| user_id | unique FK → users(id) | |
| display_name | | |
| type | | `INDIVIDUAL` \| `GROUP` |
| group_size | | >= 1 |
| experience_years | | >= 0 |
| district | | |
| latitude | | [-90, 90] |
| longitude | | [-180, 180] |
| bio | | |
| phone | | |
| profile_image_url | | |
| active | | |
| created_at | | |
| updated_at | | |

### art_forms
| Column | Type | Constraints |
|--------|------|-------------|
| id | PK | |
| name | unique | |
| description | | |

### performer_art_forms (junction)
| Column | Constraints |
|--------|-------------|
| performer_id | FK → performers(id) |
| art_form_id | FK → art_forms(id) |
| composite PK | (performer_id, art_form_id) |

### organizers
| Column | Type | Constraints |
|--------|------|-------------|
| id | PK | |
| user_id | unique FK → users(id) | |
| organization_name | | |
| district | | |
| phone | | |

### festivals
| Column | Type | Constraints |
|--------|------|-------------|
| id | PK | |
| organizer_id | FK → organizers(id) | |
| name | | |
| description | | |
| district | | |
| latitude | | [-90, 90] |
| longitude | | [-180, 180] |
| start_date | | |
| end_date | | |
| created_at | | |

### festival_art_forms (junction)
| Column | Constraints |
|--------|-------------|
| festival_id | FK → festivals(id) |
| art_form_id | FK → art_forms(id) |
| composite PK | (festival_id, art_form_id) |

---

## 2. Indexes

- `performer_art_forms(art_form_id)`
- `performers(latitude, longitude)`
- `festivals(start_date)`

---

## 3. Seed Data

Seed art forms via migration `V2__seed_art_forms.sql`:

1. Therukoothu
2. Karagattam
3. Oyilattam
4. Silambam
5. Parai Attam
6. Kaliyal / Poikkal Kudirai Attam
7. Mayilattam
8. Villu Paattu
9. Kummi
10. Thappattam

Dev-profile demo data seeder produces ~60 demo performers around Trichy, Thanjavur, Madurai, Pudukkottai, Salem (profile `dev` only).

---

## 4. Validation Rules

- Latitude in [-90, 90]; longitude in [-180, 180].
- MVP restricted to coordinates inside India's bounding box.
- `group_size >= 1`, `experience_years >= 0`.
- Unique constraints: `users.email`, `performers.user_id`, `organizers.user_id`, `art_forms.name`.

---

## 5. Flyway Migrations (suggested order)

- `V1__init_schema.sql` — all tables, indexes, foreign keys.
- `V2__seed_art_forms.sql` — seed the 10 Tamil Nadu art forms.
- `V3__...sql` — future additive changes only (no destructive edits).
