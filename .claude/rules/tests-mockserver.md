---
description: MockServer expectations and MockTools
paths:
  - "src/test/**"
---

# Tests with MockServer

- **EVT-200** External services are played by the MockServer of the compose, driven by `MockTools` in `src/test/java/.../common/`.
- **EVT-201** `MockTools` offers `clearMocker()`, `addExpectation(mockCode)`, `addExpectation(mockCode, pathParameters)`, `addExpectation(mockCode, pathParameters, expectationChanges)` and `retrieveRequests(method, path)`.
- **EVT-202** Each external route has a default expectation in `src/test/resources/expectations/<api>/<method>-<name>.json`, in the MockServer format: `httpRequest` with `{param}` placeholders in the path and `httpResponse` with a realistic default body.
- **EVT-203** Other responses of the same route are variants in their own file (`<method>-<name>_<variant>.json`, e.g. `organization-service/get-organizations_server_error.json`).
- **EVT-204** `addExpectation` loads the template, sets `pathParameters` on the request and applies `expectationChanges` to the response: `payload` overrides keys of the body, `status_code` the status and `headers` the headers.
- **EVT-205** Every integration test starts with `MockTools.clearMocker()` and registers only the expectations it needs, with the values (ids, keys, tokens) declared in the test itself.
- **EVT-206** No expectations in `@BeforeAll`, none shared between tests, and no `priority` or body matching to tell tests apart.
- **EVT-207** Integration tests run sequentially because they share the MockServer.
- **EVT-208** `SetupTools` methods register on the MockServer the expectations of the route they call, and clear the MockServer before registering their own expectations.
- **EVT-209** A test that uses `SetupTools` calls it first and only then its own `MockTools.clearMocker()`, followed by its expectations (`SetupTools...`, `MockTools.clearMocker()`, `MockTools.addExpectation(...)`), so the setup expectations never answer the calls of the test.
- **EVT-210** `MockTools` has no route-specific methods and no constants other than its configurable address: paths live in the templates, and tests write the external paths inline in `retrieveRequests`.
