---
description: List routes, filters, Specification and pagination
paths:
  - "**/api/**"
  - "**/application/**"
  - "**/infrastructure/jpa/**"
---

# List routes

- **EVT-038** List routes: each filter is a loose `@RequestParam` (no query schema), plus `page` (default 1, `@Min(1)`) and `page_size` (default 30, `@Min(1)` `@Max(100)`) validated on the `@RequestParam` itself with native method validation.
- **EVT-039** The service `list<X>s(filters..., page, pageSize)` returns a `List` from `xRepository.findAll(filters..., page, pageSize)`.
- **EVT-040** The `*RepositoryImpl` builds `<X>Specification.withFilters(...)` (in `infrastructure/jpa/specifications`), starting from `criteriaBuilder.conjunction()` and adding one predicate per filter given: one filter per parameter.
- **EVT-041** Use `equal` for exact values (documents, keys, enumerators) and a prefix `like` with escape only for free text (the name), with the `like` overload with the escape character `\`, escaping `\`, `%` and `_` in the value.
- **EVT-042** Never a generic search parameter that looks in several columns, and never `like '%x%'` (a contains search does not use an index).
- **EVT-043** The `*RepositoryImpl` calls `jpaRepository.findAll(spec, PageRequest.of(page - 1, pageSize, Sort.by(...)))`, so the `Jpa*Repository` also extends `JpaSpecificationExecutor`.
- **EVT-044** Every list declares its order in the `PageRequest` (e.g. `Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))`), with `id` as the last tie-breaker.
- **EVT-045** One `findAll` serves every list of the resource, and a list that does not use a filter passes `null`.
- **EVT-046** The response is the generic `PaginatedResponse<XResponse>(data, PaginationResponse(page, page_size))`, both in `api/responses/pagination/`.
- **EVT-047** The item is the route's `List<X>sResponse` in `api/responses/` (e.g. `PaginatedResponse<ListStatesResponse>`); objects nested inside it go to `definitions/`.
- **EVT-048** A list filter with fixed values (the enumerator of a domain table) is received as the domain enum in the `@RequestParam` (e.g. `EventStatusEnum eventStatus`).
- **EVT-049** The service, repository and Specification compare the `enumerator` with `eventStatus.name()`.
- **EVT-050** A domain table list is a list route without filters, in its own controller and service named after the table, paginated like the other lists.
- **EVT-051** A domain table list is ordered by `id` (`Sort.by(Sort.Order.asc("id"))`) and the item exposes the `enumerator` under the table name and the `<table>_description`.
- **EVT-052** Reference data (states and cities, loaded from the IBGE by `database.sql`) is read through public list routes without authentication headers (`GET /event/states`, `GET /event/states/{state_key}/cities`); the cities of a state come under its key, and an unknown state key answers 404.
- **EVT-053** A list route resolved by the token reads `selected-agent-key` and always filters by it.
- **EVT-054** An item fetched by its own key returns the object or 404; with `selected-agent-key`, a key different from the token's also answers 404 (same `<X>NotFoundException`, never revealing the existence).
