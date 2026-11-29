---
description: Routes, JSON, schemas, responses and internal routes
paths:
  - "**/api/**"
  - "**/application/dtos/**"
---

# API

- **EVT-060** Dates and times in responses are `Instant`, serialized as ISO 8601 in UTC with `Z` (`"created_at": "2026-11-03T22:50:27.442Z"`), never `LocalDateTime`, which goes out without a zone and is read as local time by the clients.
- **EVT-061** Entities keep `LocalDateTime` in UTC (the containers and MySQL run in UTC), and the response converts it in `from*` with `toInstant(ZoneOffset.UTC)`.
- **EVT-062** UUID fields are validated with `@UUID(allowNil = false, letterCase = UUID.LetterCase.INSENSITIVE)`.
- **EVT-063** No nested records in schemas, DTOs or responses: each nested object is its own file.
- **EVT-064** Nested input objects live in `definitions/` (`api/schemas/definitions`, `application/dtos/input/definitions`) with generic names, without the operation (e.g. `PersonPhoneNumberSchema`, `PersonPhoneNumberDTO`); create a specific variant only when the validations diverge.
- **EVT-065** Schemas validate only the shape of the request (required fields, size, digits-only format, list size).
- **EVT-066** Business rules (date ordering, allowed values such as the target event status) live in the service and throw domain exceptions; no custom Bean Validation annotations.
- **EVT-067** Route paths start with the service name (`/event/organizations`), in snake_case with underscores, never hyphens.
- **EVT-068** Service-to-service routes live under `/<service>/internal/**` (e.g. `/event/internal/events`).
- **EVT-069** The gateways expose routes without the service prefix and add it when forwarding.
- **EVT-070** The `backoffice-gateway` also exposes some internal routes, without the service prefix as `/internal/**` (e.g. `/internal/organizations`), only to the admin role; no other gateway exposes them.
- **EVT-071** JSON in snake_case.
- **EVT-072** Accepted values that are a subset of a domain enum use an enum of their own in the schema layer (`<Action><Resource><Field>Schema` in `api/schemas/definitions`), never `@Pattern`; `toDTO()` converts it with `name()`.
- **EVT-073** JSON fields (request, query and response) and parameters follow the name of the database column or table, never abbreviated (`event_status`, never `status`).
- **EVT-074** In Java, the same full name in camelCase (`eventStatus`).
- **EVT-075** Internal route (`/<service>/internal/**`): the controller takes `@RequestHeader(value = "internal-token", required = false)` and `@RequestHeader(value = "selected-user-roles", required = false)`.
- **EVT-076** It calls `internalRequestValidator.validateInternalTokenOrAdmin(internalToken, selectedUserRoles)` on its first line (no filter).
- **EVT-077** The call is valid when the token equals the configured one (shared by every application, `INTERNAL_TOKEN`, compared with `equals`) or when `selected-user-roles` (comma-separated, each item trimmed) contains `admin`; otherwise `UnauthorizedInternalRequestException` (401 `GEN00401`).
- **EVT-078** There is no token-only validator.
- **EVT-079** Service-to-service calls use the token; the admin reaches the route through the `backoffice-gateway`, which sends `selected-user-roles`.
- **EVT-080** The `selected-agent-key` of a list route resolved by the token is read with `required = false` and validated by `InternalRequestValidator` (`validateSelectedAgentKey`; absent or blank → 401 `GEN00401`, `MissingSelectedAgentKeyException`), never with Bean Validation or a required header.
- **EVT-081** A create endpoint returns only the created resource (no child lists).
- **EVT-082** Top-level responses in `api/responses/` are named `<Action><Resource>Response` (`ListStatesResponse`); nested objects in `definitions/` take only the resource name.
- **EVT-083** Responses of internal routes are named `<Action>Internal<Resource>Response` (`CreateInternalEventResponse`, `ListInternalEventsResponse`) and their output DTOs `<Action>Internal<Resource>DTO`.
- **EVT-084** Reusable nested responses live in `api/responses/definitions/` as `<Entity>Response` with `fromEntity`.
- **EVT-085** Pagination lives in `api/responses/pagination/`.
- **EVT-086** Input DTOs (`application/dtos/input`) exist only for fields that come from the request body through a schema; header, path and query values are passed to the service as plain parameters (e.g. `getSession(String personKey, String legalPersonKey, String roles)`).
- **EVT-087** The `OutputDTO` suffix (and `from*Output` in responses) is only for what an external gateway returns.
- **EVT-088** Service outputs that do not come from a gateway are `<Action><Resource>DTO` in `application/dtos/output`, named after the response they build with the suffix swapped, and the response uses `fromDTO`.
- **EVT-089** A response root carries the fields of the route's entity; fields of another entity go in a nested object named after it, and no column repeats a key to flatten a response.
