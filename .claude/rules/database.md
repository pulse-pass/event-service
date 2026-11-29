---
description: MySQL modeling conventions
paths:
  - "infrastructure/database.sql"
  - "src/main/java/**/infrastructure/jpa/**"
---

# Database

- **EVT-001** One schema per service, named after the service without a `_db` suffix (`organization`, `onboarding`, `event`, `purchase_order`, `webhook`, `notification`); the local database has the same name.
- **EVT-002** Tables and columns in snake_case and singular; compound names when a single word is too generic.
- **EVT-003** `id BIGINT AUTO_INCREMENT` as the internal PK (keep the `AUTO_INCREMENT`) and a unique `<table>_key VARCHAR(36)` (UUID) used by the API and between services.
- **EVT-004** Column order: id, public key, references, type, own data, amounts, dates, JSON, status, `created_at`/`updated_at` (`TIMESTAMP(3)`); business dates follow EVT-242.
- **EVT-005** Types, statuses and predefined options are domain tables `<x>_type`, `<x>_status` and `<x>_<option>` with an `enumerator` (plus `description` when displayed), seeded with `INSERT IGNORE` and referenced by FK; never free text.
- **EVT-006** `<x>_status` tables only have `created_at`.
- **EVT-007** Every entity with a status has `<x>_history` (`<x>_history_key`, `<x>_id`, `old_status_id` null on creation, `new_status_id`, `history_data` JSON, only `created_at`).
- **EVT-008** Monetary values are `DECIMAL(19,2)` named `amount` (or `<x>_amount`).
- **EVT-009** External keys are `external_*_key VARCHAR(36)`.
- **EVT-010** Named constraints: `pk_<table>`, `<table>_<column>_unique`, `fkN_<table>`, `<table>_<column>_index`.
- **EVT-011** A column used as a list filter gets an index (`INDEX <table>_<column>_index (<column>)`) unless a `UNIQUE` or FK already covers it.
- **EVT-012** No relationships across schemas: reference by `<x>_key`; when a service must filter or search by another service's data, it keeps a copy (e.g. the organization name on `event`).
- **EVT-013** No migrations: `database.sql` is idempotent (`CREATE SCHEMA/TABLE IF NOT EXISTS`, `INSERT IGNORE` on tables with a unique enumerator) and has no credentials.
- **EVT-242** Business dates and times (e.g. `starts_at`, `sales_open_at`) are `DATETIME(3)` in UTC, because `TIMESTAMP` stops at 2038-01-19; `created_at`/`updated_at` stay `TIMESTAMP(3)`.
