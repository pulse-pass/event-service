---
description: UnitOfWork, repositories, locking, LAZY
paths:
  - "**/application/**"
  - "**/domain/**"
  - "**/infrastructure/jpa/**"
---

# Persistence

## Transactions

- **EVT-155** Explicit transaction control through the `UnitOfWork` (request-scoped `JpaUnitOfWork`), never `@Transactional`.
- **EVT-156** Reads go before `unitOfWork.begin()`, validations first (e.g. duplicate checks) and only then the lookups the writes need (e.g. the PENDING status); `begin()`/`commit()` wraps only the writes.
- **EVT-157** No manual rollback in services: the `JpaUnitOfWork` `cleanup()` rolls back at the end of the request.
- **EVT-158** Updating an existing record: the lookup of the item is `findForUpdateBy<Key>`, with the same name in the domain repository, the `*RepositoryImpl` and the `Jpa*Repository`.
- **EVT-159** In the `Jpa*Repository` it is a derived query with `@Lock(LockModeType.PESSIMISTIC_WRITE)` and no `@Query`; `ForUpdate` goes before `By` because Spring Data reads everything after `By` as criteria.
- **EVT-160** The lookup with the lock is the first call after `unitOfWork.begin()`.
- **EVT-161** The validations that depend on the item come right after it, inside the transaction (the `cleanup()` rolls back).
- **EVT-162** Lookups of domain tables still go before `begin()`.

## Repositories

- **EVT-163** Repositories use only derived queries (no `@Query`/JPQL, no `@EntityGraph`).
- **EVT-164** Each repository returns the entity of its own table with `toDomain()` already assembling the relationships; the service uses what the domain loaded, without fetching the same entity again.
- **EVT-165** Always take the simplest path: plain derived lookups in sequence (e.g. the event by key, then the city by key), no custom queries, extra abstractions or redundant calls when a direct one solves it.
- **EVT-166** `*RepositoryImpl` calls the plain `jpaRepository.save` (no `saveAndFlush`). With `AUTO_INCREMENT` the INSERT runs on `save`, inside the transaction.
- **EVT-167** When updating a loaded object, call `repository.save(object)` and keep using the same object: never capture the return in a variable such as `saved` or `failed`.
- **EVT-168** The return of `save` is used only when creating, to get the generated data.
- **EVT-169** Existence checks use `findBy...().isPresent()`, never `existsBy...` methods.

## Lazy loading

- **EVT-170** Relationships are `FetchType.LAZY`; `spring.jpa.open-in-view` stays at the Spring Boot default (enabled), so `toDomain()` can load them during the HTTP request even outside `begin()`/`commit()`.
- **EVT-171** Non-HTTP entry points (jobs) must read lazy relationships inside a transaction.
- **EVT-172** List routes keep `FetchType.LAZY` too: the page comes in a single query and each relationship loads lazily in `toDomain()`; the persistence context fetches each distinct related row once (type tables have few rows), so no `@EntityGraph`/`JOIN FETCH` for them.
- **EVT-173** Revisit only when a relationship points to data that differs per item (e.g. each event's organization).
