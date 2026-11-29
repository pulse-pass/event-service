---
description: External gateways: structure, RestClient, DTOs, failures
paths:
  - "**/domain/gateways/**"
  - "**/infrastructure/gateways/**"
  - "**/application/**"
  - "**/domain/exceptions/**"
  - "src/main/resources/application*.properties"
---

# Gateways

## Structure and naming

- **EVT-125** Nothing outside `infrastructure/` carries the name of an external provider, and domain exceptions and message keys describe the capability (`OrganizationRetrievalException`), never who implements it.
- **EVT-126** One gateway per external system, not per resource: all calls to a system go through the same class.
- **EVT-127** The domain interface is named after the role or the internal service (`OrganizationGateway`).
- **EVT-128** Each gateway has its own folder in `domain/gateways/<gateway>/` (named after the gateway, not the provider), holding the interface and a `dtos/` folder (e.g. `organization/OrganizationGateway`, `organization/dtos/GetOrganizationInputDTO`).
- **EVT-129** The interface receives and returns those DTOs, named after the operation, never loose parameters.
- **EVT-130** The implementation lives in `infrastructure/gateways/<provider>/`, is named after the domain interface with the `Impl` suffix, like the `*RepositoryImpl` (e.g. `organizationservice/OrganizationGatewayImpl`), so the system appears only in the folder; one class per system, using `RestClient`.
- **EVT-131** Request and response bodies are typed records in `infrastructure/gateways/<provider>/dtos` (`<Provider><Operation>Request` / `Response`) with `@JsonProperty` on every field; no `Map` bodies.

## Configuration

- **EVT-132** A service that calls another through a gateway has the `spring-boot-starter-restclient` dependency (Spring Boot 4 does not auto-configure `RestClient.Builder` without it).
- **EVT-133** Timeouts come from `spring.http.clients.connect-timeout` and `spring.http.clients.read-timeout` in `application.properties`, which Spring Boot applies to the auto-configured `RestClient.Builder`.
- **EVT-134** Gateways receive the builder injected and never build a request factory by hand.

## Calls and failures

- **EVT-135** Each public operation of a gateway makes its own main HTTP call inline (request, `try`, status and body checks, mapping of the response), even when that duplicates code across operations.
- **EVT-136** Private methods are only for auxiliary steps that are not the operation itself (a token or role lookup, small predicates such as `isInvalidGrant`).
- **EVT-137** The checks of a response body shared by several operations may be a private `validate*` method that only validates and returns nothing; the mapping to the output DTO stays inline in each operation. This keeps the new-code duplication below the 3% of the SonarQube quality gate.
- **EVT-138** A gateway checks the transport failure, the response status and an empty body, and nothing else: it never validates the fields of a response one by one (`body.id() == null`), and it trusts the contract of the system it calls.
- **EVT-139** A transport failure or unexpected status in the operation itself is logged in the gateway and becomes a domain exception for the operation, mapped to 422 (`HttpStatus.UNPROCESSABLE_CONTENT`, not the deprecated `UNPROCESSABLE_ENTITY`) in the `STATUS_MAP`, never to a 5xx.
- **EVT-140** Each `try` wraps only the HTTP call (one `try` per call); status and body checks come after it.
- **EVT-141** Every gateway call in a service is inside a `try` with a `catch (Exception ex)`: any failure of the call is logged and becomes the domain exception of the operation, so it never leaves as a 500.
- **EVT-142** A domain exception with a different meaning for the client gets its own `catch` before it and is rethrown.
- **EVT-143** A flow that calls a gateway inside the transaction (`begin()`/`commit()`) calls it after the lock and the validations.
- **EVT-144** When only the call to the provider failed and the failure must be persisted (e.g. status `ERROR`), the service catches `Exception` around that call, saves the status and its history, commits and throws the domain exception of the operation.
- **EVT-145** When nothing was written before the failure, the exception just propagates and the `cleanup()` rolls back.
