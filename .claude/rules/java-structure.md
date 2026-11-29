---
description: Stack, packages, shared code, entities and common/
paths:
  - "src/main/java/**/*.java"
---

# Java structure

- **EVT-174** Java 21, Spring Boot 4.x, Maven (no Gradle, no Lombok).
- **EVT-175** Package `com.pulsepass.<service>`.
- **EVT-176** Packages: `api` (controllers, schemas, responses, exceptions, validators), `application` (services, dtos/input), `domain` (entities, repositories, exceptions, `UnitOfWork`), `infrastructure/jpa` (JPA entities, `Jpa*Repository`, `*RepositoryImpl`, `JpaUnitOfWork`) and `common`.
- **EVT-177** Code shared by every service is identical in all of them except for the package, tests included.
- **EVT-178** The shared code is `InternalRequestValidator` (`hasAdminRole`, `validateInternalTokenOrAdmin`, `validateSelectedAgentKey`) and its test, `DomainException`, the generic exceptions (`UnauthorizedInternalRequestException`, `MissingSelectedAgentKeyException`), `ErrorResponse`, `ExtraFieldErrorResponse`, `PaginatedResponse`/`PaginationResponse`, `UnitOfWork`/`JpaUnitOfWork` and `JsonHandlers`.
- **EVT-179** A change to one of them (a rename, a new case, a new method) is applied to every repository that has it in the same task; before closing a task, diff these files across the repositories.
- **EVT-180** Pure domain entity + JPA `*Entity` with `fromDomain`/`toDomain`; repository interface in the domain, implementation in `infrastructure/jpa`.
- **EVT-181** JPA `*Entity` classes have only fields, constructors and `fromDomain`/`toDomain` — no getters/setters (Hibernate uses field access); this also keeps them from being flagged as duplicates of the domain entities.
- **EVT-182** Inside entities (domain and JPA), always reference the object's own fields with `this.` (getters, `toDomain`, `toHistoryData`).
- **EVT-183** Never read another entity's fields directly (e.g. `history.event.name`); go through a method such as `toDomain()`, because lazy proxies only load on method calls and their fields stay empty.
- **EVT-184** Logic that builds data from the entity itself (e.g. the history snapshot, `toHistoryData()`) belongs to the domain, not to the service.
- **EVT-185** `common/` holds only general-purpose language helpers (string, JSON, date, document math), named `<Subject>Handlers` (`JsonHandlers`, `DocumentHandlers`, `DateHandlers`) and placed directly in `common/`, without a `utils` subfolder.
- **EVT-186** Framework concerns (HTTP clients, timeouts, Spring beans) never go to `common/`: prefer the Spring Boot configuration (properties and auto-configured beans such as `RestClient.Builder`); what is left stays in the class that uses it.
