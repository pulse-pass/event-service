---
description: Unit and integration testing strategy and conventions
paths:
  - "src/test/**"
---

# Tests

## Unit tests

- **EVT-211** Unit tests (JUnit 5 + Mockito + AssertJ) in `src/test/java/.../unit/`, mirroring the main packages: one test class per production class, never grouping several classes in one test.
- **EVT-212** Test names `method_scenario_expectedResult`.
- **EVT-213** External HTTP gateways (`infrastructure/gateways`) are unit-tested against `StubHttpServer`, a local HTTP server in the test package that records what it receives.
- **EVT-214** Unit tests may keep constants, `@BeforeEach` setup and private helpers.

## Integration tests

- **EVT-215** Black-box integration tests with REST Assured against the service running in Docker Compose (no Testcontainers), in `src/test/java/.../integration/`: `BaseIntegrationTest` (URL, port and token from environment variables) and one class per route.
- **EVT-216** Classes are `Test<Method><Action>` for routes that change something (e.g. `TestPostCreateEvent`) and `Test<Method><Resource>` for GET routes, with no `Read` (e.g. `TestGetStates`).
- **EVT-217** They run with `./mvnw test -Pintegration`; `./mvnw test` runs only the unit tests.
- **EVT-218** REST Assured must be 6.x: Spring Boot 4 brings Groovy 5 and Jackson 3, which REST Assured 5.x cannot use.
- **EVT-219** Integration tests are always run against the real compose (`./infrastructure/service-start.sh test` + `./mvnw test -Pintegration`) before a task is closed; unit tests with mocks do not catch persistence problems (lazy loading, constraints, schema validation).
- **EVT-220** Integration tests only go through the HTTP API: never open a database connection (JDBC, `DriverManager`, SQL strings) or touch the schema to set up state.
- **EVT-221** A state that no route can produce yet is covered by unit tests, and its integration test comes with the route that produces it.
- **EVT-222** Integration test classes have no constants other than the URLs of the routes the class calls directly: the tested route and any other route used to check the result (e.g. `private static final String GET_STATES = "/event/states";`).
- **EVT-223** A prerequisite created through another route (e.g. publishing an event before listing it) goes through `SetupTools`, which keeps that route URL and no helper methods of any visibility.
- **EVT-224** Each test declares its own data (names, documents, tokens), builds its own payload, makes its own call (REST Assured) and writes its own assertions inline, even when that repeats code across tests.
- **EVT-225** Stateless tools (`JsonMapper`) are fine as instance fields, and `BaseIntegrationTest` keeps its shared constants and fields (URL, port, tokens).
- **EVT-226** Request payloads in integration tests are declared in a single expression with `Map.of` and `List.of`, nested objects and lists included, never with `new HashMap<>()` plus `put`, `new ArrayList<>(List.of(...))` or JSON concatenated in a string.
- **EVT-227** Above 10 entries use `Map.ofEntries(Map.entry(...), ...)`. `HashMap` is only for a test that needs an explicit `null` value or a mutable map.
- **EVT-228** Each test generates its own data (UUIDs, random valid CPF and CNPJ); no teardown.
- **EVT-229** Random prefixes used to isolate a filter start with a fixed letter (`"x" + hex`), so they never match the digits of another test's CNPJ.
- **EVT-230** A filter test only counts if the data contains something the filter excludes (e.g. a `status=PENDING` filter never fails when every record is PENDING); assert the exact count (`hasSize`) of what the filter keeps.
- **EVT-231** Every route has success and error tests; a 409 on duplicates proves the write when there is no GET route yet.
- **EVT-232** Integration tests assert that a date field ends with `Z`.
- **EVT-233** No comments in test code (`//`, `/* */`, Javadoc).

## Shared helpers

- **EVT-234** Shared test helpers (`SetupTools`, `MockTools`, generators) live in `src/test/java/.../common/` and are the only reusable test code, plus the expectation templates in `src/test/resources/expectations/`.
- **EVT-235** The no-constants rule applies to them too, except for URLs and paths in `SetupTools`; stateless tools (`JsonMapper`) are fine as fields.
- **EVT-236** `SetupTools` only creates prerequisites for other scopes (e.g. creating an event to test the GET route); it does not hold payload builders.
- **EVT-237** A `SetupTools` method is named after the action of the route it calls, never after the state it leaves behind, and a variant of the same route keeps that name plus the outcome: `publishEvent` and `publishEventWithError` both call the PATCH with `PUBLISHED`.
- **EVT-238** `SetupTools` methods (e.g. `createEvent(organizationKey)`) receive the data the test needs to control, make the call and have a single assertion, on the response status, so a broken prerequisite fails at the setup line instead of later in the test.
- **EVT-239** A test that needs a record that already exists creates it through `SetupTools`, never by relying on seed data from `database.sql` (the seeds are development fixtures, not test cases), except the IBGE load of states and cities, which the routes only read.
- **EVT-240** Documents are generated by one class per document in `common/` (`CnpjGenerator.generateCnpj()`).
- **EVT-241** Test helpers are not named `<Subject>Handlers`, which belongs to the production `common/` and would clash with it (same package).
